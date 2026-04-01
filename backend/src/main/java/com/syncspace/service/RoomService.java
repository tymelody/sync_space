package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.entity.Room;
import com.syncspace.entity.RoomMember;
import com.syncspace.entity.User;
import com.syncspace.mapper.RoomMapper;
import com.syncspace.mapper.RoomMemberMapper;
import com.syncspace.mapper.UserMapper;
import com.syncspace.dto.CreateRoomRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class RoomService {

    private final RoomMapper roomMapper;
    private final RoomMemberMapper roomMemberMapper;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public RoomService(RoomMapper roomMapper, RoomMemberMapper roomMemberMapper,
                      UserMapper userMapper, RedisTemplate<String, Object> redisTemplate) {
        this.roomMapper = roomMapper;
        this.roomMemberMapper = roomMemberMapper;
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
    }

    public Room createRoom(Long userId, CreateRoomRequest request) {
        Room room = new Room();
        room.setRoomCode(generateRoomCode());
        room.setHostId(userId);
        room.setTitle(request.getTitle());
        room.setMediaUrl(request.getMediaUrl());
        room.setPassword(request.getPassword());
        room.setMaxMembers(request.getMaxMembers() != null ? request.getMaxMembers() : 20);
        room.setStatus(1);
        room.setCurrentTime(0.0);
        room.setIsPlaying(false);
        room.setCreateTime(LocalDateTime.now());
        roomMapper.insert(room);

        RoomMember member = new RoomMember();
        member.setRoomId(room.getId());
        member.setUserId(userId);
        member.setRole(1);
        member.setJoinTime(LocalDateTime.now());
        roomMemberMapper.insert(member);

        redisTemplate.opsForHash().put("room:" + room.getId() + ":state", "currentTime", 0.0);
        redisTemplate.opsForHash().put("room:" + room.getId() + ":state", "isPlaying", false);
        redisTemplate.opsForHash().put("room:" + room.getId() + ":state", "mediaUrl", request.getMediaUrl());
        redisTemplate.opsForHash().put("room:" + room.getId() + ":state", "hostId", userId);
        redisTemplate.expire("room:" + room.getId() + ":state", 24, TimeUnit.HOURS);

        return room;
    }

    public Page<Room> getRoomList(Integer page, Integer size, Integer status) {
        Page<Room> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Room::getStatus, status);
        }
        wrapper.orderByDesc(Room::getCreateTime);
        Page<Room> roomPage = roomMapper.selectPage(pageParam, wrapper);

        for (Room room : roomPage.getRecords()) {
            User host = userMapper.selectById(room.getHostId());
            room.setHost(host);

            Long memberCount = redisTemplate.opsForSet().size("room:" + room.getId() + ":members");
            room.setMemberCount(memberCount != null ? memberCount.intValue() : 0);
        }

        return roomPage;
    }

    public Room getRoomById(Long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new RuntimeException("房间不存在");
        }

        User host = userMapper.selectById(room.getHostId());
        room.setHost(host);

        Long memberCount = redisTemplate.opsForSet().size("room:" + room.getId() + ":members");
        room.setMemberCount(memberCount != null ? memberCount.intValue() : 0);

        return room;
    }

    public Room getRoomByCode(String roomCode) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getRoomCode, roomCode);
        Room room = roomMapper.selectOne(wrapper);

        if (room != null) {
            User host = userMapper.selectById(room.getHostId());
            room.setHost(host);
        }

        return room;
    }

    public void joinRoom(Long roomId, Long userId, String password) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new RuntimeException("房间不存在");
        }

        if (room.getPassword() != null && !room.getPassword().isEmpty()) {
            if (!room.getPassword().equals(password)) {
                throw new RuntimeException("房间密码错误");
            }
        }

        LambdaQueryWrapper<RoomMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomMember::getRoomId, roomId).eq(RoomMember::getUserId, userId);
        if (roomMemberMapper.selectCount(wrapper).intValue() == 0) {
            RoomMember member = new RoomMember();
            member.setRoomId(roomId);
            member.setUserId(userId);
            member.setRole(room.getHostId().equals(userId) ? 1 : 0);
            member.setJoinTime(LocalDateTime.now());
            roomMemberMapper.insert(member);
        }

        redisTemplate.opsForSet().add("room:" + roomId + ":members", userId.toString());
        redisTemplate.expire("room:" + roomId + ":members", 24, TimeUnit.HOURS);
    }

    public void leaveRoom(Long roomId, Long userId) {
        LambdaQueryWrapper<RoomMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomMember::getRoomId, roomId).eq(RoomMember::getUserId, userId);
        roomMemberMapper.delete(wrapper);

        redisTemplate.opsForSet().remove("room:" + roomId + ":members", userId.toString());
    }

    public void updateRoomState(Long roomId, Double currentTime, Boolean isPlaying, String mediaUrl) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) return;

        if (currentTime != null) {
            room.setCurrentTime(currentTime);
            redisTemplate.opsForHash().put("room:" + roomId + ":state", "currentTime", currentTime);
        }
        if (isPlaying != null) {
            room.setIsPlaying(isPlaying);
            redisTemplate.opsForHash().put("room:" + roomId + ":state", "isPlaying", isPlaying);
        }
        if (mediaUrl != null) {
            room.setMediaUrl(mediaUrl);
            redisTemplate.opsForHash().put("room:" + roomId + ":state", "mediaUrl", mediaUrl);
        }

        roomMapper.updateById(room);
    }

    public Map<String, Object> getRoomState(Long roomId) {
        Map<Object, Object> state = redisTemplate.opsForHash().entries("room:" + roomId + ":state");
        Map<String, Object> result = new HashMap<>();

        if (state.isEmpty()) {
            Room room = roomMapper.selectById(roomId);
            if (room != null) {
                result.put("currentTime", room.getCurrentTime());
                result.put("isPlaying", room.getIsPlaying());
                result.put("mediaUrl", room.getMediaUrl());
                result.put("hostId", room.getHostId());
            }
        } else {
            result.put("currentTime", state.get("currentTime"));
            result.put("isPlaying", state.get("isPlaying"));
            result.put("mediaUrl", state.get("mediaUrl"));
            result.put("hostId", state.get("hostId"));
        }

        Set<Object> members = redisTemplate.opsForSet().members("room:" + roomId + ":members");
        List<Map<String, Object>> memberList = new ArrayList<>();
        if (members != null) {
            for (Object memberId : members) {
                User user = userMapper.selectById(Long.parseLong(memberId.toString()));
                if (user != null) {
                    Map<String, Object> userInfo = new HashMap<>();
                    userInfo.put("userId", user.getId());
                    userInfo.put("username", user.getUsername());
                    userInfo.put("avatar", user.getAvatar());
                    memberList.add(userInfo);
                }
            }
        }
        result.put("members", memberList);

        return result;
    }

    public void closeRoom(Long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room != null) {
            room.setStatus(0);
            roomMapper.updateById(room);
        }

        redisTemplate.delete("room:" + roomId + ":state");
        redisTemplate.delete("room:" + roomId + ":members");
    }

    private String generateRoomCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    public Page<Room> getUserRooms(Long userId, Integer page, Integer size) {
        Page<Room> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getHostId, userId)
               .orderByDesc(Room::getCreateTime);
        return roomMapper.selectPage(pageParam, wrapper);
    }
}
