package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.dto.RoomMediaCommand;
import com.syncspace.dto.RoomMediaSnapshot;
import com.syncspace.dto.RoomRequest;
import com.syncspace.dto.RoomVO;
import com.syncspace.entity.Room;
import com.syncspace.entity.RoomMember;
import com.syncspace.entity.User;
import com.syncspace.mapper.RoomMapper;
import com.syncspace.mapper.RoomMemberMapper;
import com.syncspace.mapper.UserMapper;
import com.syncspace.util.RedisKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomService.class);

    /** 观众心跳与本地播放头偏差超过该值（秒）时，服务端下发强制对齐快照 */
    public static final double SERVER_DRIFT_FORCE_SYNC_SEC = 3.0;

    private final RoomMapper roomMapper;
    private final RoomMemberMapper roomMemberMapper;
    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;

    public RoomService(RoomMapper roomMapper, RoomMemberMapper roomMemberMapper,
                       UserMapper userMapper, StringRedisTemplate stringRedisTemplate) {
        this.roomMapper = roomMapper;
        this.roomMemberMapper = roomMemberMapper;
        this.userMapper = userMapper;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public boolean isHost(long roomId, Long userId) {
        if (userId == null) {
            return false;
        }
        Room room = roomMapper.selectById(roomId);
        return room != null && userId.equals(room.getHostId());
    }

    public RoomVO createRoom(Long hostId, RoomRequest req) {
        Room room = new Room();
        room.setRoomCode(generateRoomCode());
        room.setTitle(req.getTitle());
        room.setHostId(hostId);
        room.setMediaUrl(req.getMediaUrl());
        room.setMediaTitle(req.getMediaTitle());
        room.setCoverUrl(req.getCoverUrl());
        room.setStatus(1);
        room.setCurrentTime(0.0);
        room.setIsPlaying(false);
        room.setPlaybackRate(1.0);
        room.setPassword(req.getPassword());
        room.setMaxMembers(req.getMaxMembers());
        room.setMemberCount(1);
        roomMapper.insert(room);

        RoomMember member = new RoomMember();
        member.setRoomId(room.getId());
        member.setUserId(hostId);
        member.setRole(1);
        roomMemberMapper.insert(member);

        initRoomState(room);
        redisRun(() -> {
            String membersKey = RedisKeys.roomMembers(room.getId());
            stringRedisTemplate.opsForSet().add(membersKey, hostId.toString());
            refreshActivityTtl(room.getId());
        });

        return toVO(room, userMapper.selectById(hostId));
    }

    public Page<RoomVO> listRooms(int page, int size, Integer status) {
        Page<Room> roomPage = new Page<>(page, size);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Room::getStatus, status);
        }
        wrapper.orderByDesc(Room::getCreateTime);
        roomMapper.selectPage(roomPage, wrapper);

        Map<Long, User> hostsById = loadHosts(roomPage.getRecords().stream()
                .map(Room::getHostId)
                .collect(Collectors.toSet()));

        Page<RoomVO> voPage = new Page<>(roomPage.getCurrent(), roomPage.getSize(), roomPage.getTotal());
        voPage.setRecords(roomPage.getRecords().stream()
                .map(r -> toVO(r, hostsById.get(r.getHostId())))
                .collect(Collectors.toList()));
        return voPage;
    }

    public RoomVO getRoom(Long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) throw new RuntimeException("房间不存在");
        return toVO(room, userMapper.selectById(room.getHostId()));
    }

    public RoomVO getRoomByCode(String code) {
        Room room = roomMapper.selectOne(
                new LambdaQueryWrapper<Room>().eq(Room::getRoomCode, code));
        if (room == null) throw new RuntimeException("房间不存在");
        return toVO(room, userMapper.selectById(room.getHostId()));
    }

    public RoomVO joinRoom(Long roomId, Long userId, String password) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) throw new RuntimeException("房间不存在");
        if (room.getStatus() == 0) throw new RuntimeException("房间已关闭");

        if (room.getPassword() != null && !room.getPassword().isEmpty()) {
            if (password == null || !password.equals(room.getPassword())) {
                throw new RuntimeException("密码错误");
            }
        }

        RoomMember existing = roomMemberMapper.selectOne(
                new LambdaQueryWrapper<RoomMember>()
                        .eq(RoomMember::getRoomId, roomId)
                        .eq(RoomMember::getUserId, userId));

        if (existing == null) {
            if (room.getMemberCount() >= room.getMaxMembers()) {
                throw new RuntimeException("房间已满");
            }

            RoomMember member = new RoomMember();
            member.setRoomId(roomId);
            member.setUserId(userId);
            member.setRole(0);
            roomMemberMapper.insert(member);

            room.setMemberCount(room.getMemberCount() + 1);
            roomMapper.updateById(room);
        }

        redisRun(() -> {
            stringRedisTemplate.opsForSet().add(RedisKeys.roomMembers(roomId), userId.toString());
            refreshActivityTtl(roomId);
        });

        return toVO(room, userMapper.selectById(room.getHostId()));
    }

    public void leaveRoom(Long roomId, Long userId) {
        roomMemberMapper.delete(
                new LambdaQueryWrapper<RoomMember>()
                        .eq(RoomMember::getRoomId, roomId)
                        .eq(RoomMember::getUserId, userId));

        Room room = roomMapper.selectById(roomId);
        if (room != null) {
            room.setMemberCount(Math.max(0, room.getMemberCount() - 1));
            roomMapper.updateById(room);
        }

        redisRun(() -> stringRedisTemplate.opsForSet().remove(RedisKeys.roomMembers(roomId), userId.toString()));
    }

    public void closeRoom(Long roomId, Long userId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) throw new RuntimeException("房间不存在");
        if (!room.getHostId().equals(userId)) throw new RuntimeException("无权限关闭房间");

        room.setStatus(0);
        roomMapper.updateById(room);

        redisRun(() -> {
            stringRedisTemplate.delete(RedisKeys.roomState(roomId));
            stringRedisTemplate.delete(RedisKeys.roomMembers(roomId));
            stringRedisTemplate.delete(RedisKeys.roomVersion(roomId));
        });
    }

    /**
     * WebSocket 在线成员（Redis Set），与 DB 成员表解耦：掉线只移除此处。
     */
    public void addOnlineMember(long roomId, long userId) {
        redisRun(() -> {
            stringRedisTemplate.opsForSet().add(RedisKeys.roomMembers(roomId), Long.toString(userId));
            touchRoomActivity(roomId);
        });
    }

    public void removeOnlineMember(long roomId, long userId) {
        redisRun(() -> {
            stringRedisTemplate.opsForSet().remove(RedisKeys.roomMembers(roomId), Long.toString(userId));
            refreshActivityTtl(roomId);
        });
    }

    public long getOnlineMemberCount(long roomId) {
        try {
            Long n = stringRedisTemplate.opsForSet().size(RedisKeys.roomMembers(roomId));
            return n != null ? n : 0;
        } catch (Exception e) {
            log.warn("Redis getOnlineMemberCount: {}", e.toString());
            return 0;
        }
    }

    public void touchRoomActivity(long roomId) {
        redisRun(() -> {
            String key = RedisKeys.roomState(roomId);
            if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(key))) {
                Room room = roomMapper.selectById(roomId);
                if (room != null) {
                    initRoomState(room);
                }
            } else {
                stringRedisTemplate.opsForHash().put(key, "lastActivityMs", Long.toString(System.currentTimeMillis()));
            }
            refreshActivityTtl(roomId);
        });
    }

    /**
     * 观众心跳：刷新闲置 TTL；若与权威进度偏差过大则返回应对齐的快照。
     */
    public Optional<RoomMediaSnapshot> onViewerHeartbeat(long roomId, long userId, Double clientMediaTime) {
        touchRoomActivity(roomId);
        Room room = roomMapper.selectById(roomId);
        if (room == null || room.getStatus() == 0) {
            return Optional.empty();
        }
        if (userId == room.getHostId()) {
            return Optional.empty();
        }
        if (clientMediaTime == null) {
            return Optional.empty();
        }
        StateFields f = readStateFields(roomId, room);
        long now = System.currentTimeMillis();
        double auth = extrapolateMediaTime(f.baseTime(), f.playing(), f.playbackRate(), f.lastEventAtMs(), now);
        if (Math.abs(auth - clientMediaTime) >= SERVER_DRIFT_FORCE_SYNC_SEC) {
            long ver = currentVersion(roomId);
            return Optional.of(composeSnapshot(roomId, room.getHostId(), f.baseTime(), f.playing(), f.playbackRate(),
                    f.lastEventAtMs(), now, ver));
        }
        return Optional.empty();
    }

    public RoomMediaSnapshot getSnapshotForClient(long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null || room.getStatus() == 0) {
            throw new RuntimeException("房间不存在或已关闭");
        }
        ensureRedisFromDb(room);
        StateFields f = readStateFields(roomId, room);
        long now = System.currentTimeMillis();
        long ver = currentVersion(roomId);
        return composeSnapshot(roomId, room.getHostId(), f.baseTime(), f.playing(), f.playbackRate(), f.lastEventAtMs(), now, ver);
    }

    /**
     * 房主媒体控制：写入 DB + Redis Hash，并返回应对外广播的快照。
     */
    public RoomMediaSnapshot applyHostCommand(long roomId, long userId, RoomMediaCommand cmd,
                                              Double mediaTime, Double newPlaybackRate) {
        Room room = roomMapper.selectById(roomId);
        if (room == null || room.getStatus() == 0) {
            throw new RuntimeException("房间不存在或已关闭");
        }
        if (!Objects.equals(room.getHostId(), userId)) {
            throw new RuntimeException("仅限房主控制播放、进度与倍速");
        }

        ensureRedisFromDb(room);
        StateFields f = readStateFields(roomId, room);
        long now = System.currentTimeMillis();

        double base = f.baseTime();
        boolean playing = f.playing();
        double rate = f.playbackRate();
        long lastEv = f.lastEventAtMs();

        switch (cmd) {
            case PLAY -> {
                double atNow = extrapolateMediaTime(base, playing, rate, lastEv, now);
                base = mediaTime != null ? mediaTime : atNow;
                playing = true;
                lastEv = now;
            }
            case PAUSE -> {
                double atNow = extrapolateMediaTime(base, playing, rate, lastEv, now);
                base = mediaTime != null ? mediaTime : atNow;
                playing = false;
                lastEv = now;
            }
            case SEEK -> {
                if (mediaTime == null) {
                    throw new RuntimeException("SEEK 需要指定进度");
                }
                base = mediaTime;
                lastEv = now;
            }
            case RATE -> {
                double atNow = extrapolateMediaTime(base, playing, rate, lastEv, now);
                base = atNow;
                if (newPlaybackRate != null && newPlaybackRate > 0) {
                    rate = clampRate(newPlaybackRate);
                }
                lastEv = now;
            }
            default -> throw new IllegalStateException("Unknown command");
        }

        Long verObj = stringRedisTemplate.opsForValue().increment(RedisKeys.roomVersion(roomId));
        long ver = verObj != null ? verObj : 1L;

        room.setCurrentTime(base);
        room.setIsPlaying(playing);
        room.setPlaybackRate(rate);
        roomMapper.updateById(room);

        writeStateHash(roomId, room, base, playing, rate, lastEv, now);
        refreshActivityTtl(roomId);

        return composeSnapshot(roomId, room.getHostId(), base, playing, rate, lastEv, now, ver);
    }

    /**
     * 闲置清理：Redis 状态已过期且 DB 仍为开启超过阈值的房间，自动关闭。
     */
    public int closeStaleRoomsWithoutRedisState(int maxScan) {
        LambdaQueryWrapper<Room> w = new LambdaQueryWrapper<>();
        w.eq(Room::getStatus, 1).orderByAsc(Room::getUpdateTime).last("LIMIT " + maxScan);
        List<Room> list = roomMapper.selectList(w);
        int closed = 0;
        LocalDateTime grace = LocalDateTime.now().minusMinutes(30);
        for (Room r : list) {
            try {
                if (r.getCreateTime() != null && r.getCreateTime().isAfter(grace)) {
                    continue;
                }
                boolean hasState = Boolean.TRUE.equals(stringRedisTemplate.hasKey(RedisKeys.roomState(r.getId())));
                if (!hasState) {
                    r.setStatus(0);
                    roomMapper.updateById(r);
                    closed++;
                }
            } catch (Exception e) {
                log.warn("closeStaleRooms scan id={}: {}", r.getId(), e.toString());
            }
        }
        return closed;
    }

    private double clampRate(double r) {
        return Math.min(3.0, Math.max(0.25, r));
    }

    private void refreshActivityTtl(long roomId) {
        try {
            var ttl = RedisKeys.ROOM_ACTIVITY_TTL;
            stringRedisTemplate.expire(RedisKeys.roomState(roomId), ttl);
            stringRedisTemplate.expire(RedisKeys.roomMembers(roomId), ttl);
            stringRedisTemplate.expire(RedisKeys.roomVersion(roomId), ttl);
        } catch (Exception e) {
            log.warn("refreshActivityTtl: {}", e.toString());
        }
    }

    private long currentVersion(long roomId) {
        try {
            String v = stringRedisTemplate.opsForValue().get(RedisKeys.roomVersion(roomId));
            if (v == null) {
                return 0L;
            }
            return Long.parseLong(v);
        } catch (Exception e) {
            return 0L;
        }
    }

    private void ensureRedisFromDb(Room room) {
        redisRun(() -> {
            String key = RedisKeys.roomState(room.getId());
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(key))) {
                return;
            }
            initRoomState(room);
        });
    }

    private void initRoomState(Room room) {
        redisRun(() -> {
            long now = System.currentTimeMillis();
            double rate = room.getPlaybackRate() != null ? room.getPlaybackRate() : 1.0;
            double base = room.getCurrentTime() != null ? room.getCurrentTime() : 0.0;
            boolean playing = Boolean.TRUE.equals(room.getIsPlaying());
            writeStateHash(room.getId(), room, base, playing, rate, now, now);
            refreshActivityTtl(room.getId());
        });
    }

    private void writeStateHash(long roomId, Room room, double base, boolean playing, double rate,
                                long lastEventMs, long lastActivityMs) {
        Map<String, String> map = new HashMap<>(8);
        map.put("currentTime", Double.toString(base));
        map.put("isPlaying", Boolean.toString(playing));
        map.put("playbackRate", Double.toString(rate));
        map.put("lastEventAtMs", Long.toString(lastEventMs));
        map.put("lastActivityMs", Long.toString(lastActivityMs));
        map.put("mediaUrl", room.getMediaUrl() != null ? room.getMediaUrl() : "");
        stringRedisTemplate.opsForHash().putAll(RedisKeys.roomState(roomId), map);
    }

    private StateFields readStateFields(long roomId, Room room) {
        try {
            Map<Object, Object> raw = stringRedisTemplate.opsForHash().entries(RedisKeys.roomState(roomId));
            if (raw == null || raw.isEmpty()) {
                return fromEntity(room);
            }
            return new StateFields(
                    parseDouble(raw.get("currentTime"), room.getCurrentTime() != null ? room.getCurrentTime() : 0),
                    parseBool(raw.get("isPlaying"), Boolean.TRUE.equals(room.getIsPlaying())),
                    parseDouble(raw.get("playbackRate"), room.getPlaybackRate() != null ? room.getPlaybackRate() : 1.0),
                    parseLong(raw.get("lastEventAtMs"), System.currentTimeMillis())
            );
        } catch (Exception e) {
            log.warn("readStateFields fallback DB: {}", e.toString());
            return fromEntity(room);
        }
    }

    private StateFields fromEntity(Room room) {
        long now = System.currentTimeMillis();
        return new StateFields(
                room.getCurrentTime() != null ? room.getCurrentTime() : 0,
                Boolean.TRUE.equals(room.getIsPlaying()),
                room.getPlaybackRate() != null ? room.getPlaybackRate() : 1.0,
                now
        );
    }

    private static double extrapolateMediaTime(double base, boolean playing, double rate, long lastEventAtMs, long nowMs) {
        if (!playing || rate <= 0) {
            return base;
        }
        return base + (nowMs - lastEventAtMs) / 1000.0 * rate;
    }

    private RoomMediaSnapshot composeSnapshot(long roomId, long hostId, double base, boolean playing, double rate,
                                              long lastEventAtMs, long serverNowMs, long stateVersion) {
        double auth = extrapolateMediaTime(base, playing, rate, lastEventAtMs, serverNowMs);
        return RoomMediaSnapshot.builder()
                .roomId(roomId)
                .hostId(hostId)
                .baseTime(base)
                .playing(playing)
                .playbackRate(rate)
                .lastEventAtMs(lastEventAtMs)
                .serverNowMs(serverNowMs)
                .stateVersion(stateVersion)
                .authoritativeTime(auth)
                .build();
    }

    private static double parseDouble(Object o, double dft) {
        if (o == null) return dft;
        try {
            return Double.parseDouble(o.toString());
        } catch (NumberFormatException e) {
            return dft;
        }
    }

    private static long parseLong(Object o, long dft) {
        if (o == null) return dft;
        try {
            return Long.parseLong(o.toString());
        } catch (NumberFormatException e) {
            return dft;
        }
    }

    private static boolean parseBool(Object o, boolean dft) {
        if (o == null) return dft;
        return Boolean.parseBoolean(o.toString());
    }

    private record StateFields(double baseTime, boolean playing, double playbackRate, long lastEventAtMs) {
    }

    private void redisRun(Runnable op) {
        try {
            op.run();
        } catch (Exception e) {
            log.warn("Redis operation skipped: {}", e.toString());
        }
    }

    private String generateRoomCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private Map<Long, User> loadHosts(Set<Long> hostIds) {
        if (hostIds == null || hostIds.isEmpty()) {
            return Map.of();
        }
        Set<Long> ids = hostIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        List<User> users = userMapper.selectBatchIds(ids);
        return users.stream().collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));
    }

    private RoomVO toVO(Room room, User host) {
        RoomVO vo = new RoomVO();
        vo.setId(room.getId());
        vo.setRoomCode(room.getRoomCode());
        vo.setTitle(room.getTitle());
        vo.setHostId(room.getHostId());
        vo.setMediaUrl(room.getMediaUrl());
        vo.setMediaTitle(room.getMediaTitle());
        vo.setCoverUrl(room.getCoverUrl());
        vo.setStatus(room.getStatus());
        vo.setCurrentTime(room.getCurrentTime());
        vo.setIsPlaying(room.getIsPlaying());
        vo.setPlaybackRate(room.getPlaybackRate() != null ? room.getPlaybackRate() : 1.0);
        vo.setHasPassword(room.getPassword() != null && !room.getPassword().isEmpty());
        vo.setMaxMembers(room.getMaxMembers());
        vo.setMemberCount(room.getMemberCount());
        vo.setCreateTime(room.getCreateTime());

        if (host != null) {
            vo.setHostNickname(host.getNickname());
            vo.setHostAvatar(host.getAvatar());
        }

        return vo;
    }
}
