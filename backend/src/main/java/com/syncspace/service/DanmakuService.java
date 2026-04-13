package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.syncspace.dto.DanmakuVO;
import com.syncspace.entity.Danmaku;
import com.syncspace.entity.User;
import com.syncspace.mapper.DanmakuMapper;
import com.syncspace.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DanmakuService {

    private static final int MAX_CONTENT = 500;

    private final DanmakuMapper danmakuMapper;
    private final UserMapper userMapper;

    public DanmakuService(DanmakuMapper danmakuMapper, UserMapper userMapper) {
        this.danmakuMapper = danmakuMapper;
        this.userMapper = userMapper;
    }

    public void save(long roomId, long userId, String content, Double videoTime) {
        if (content == null || content.isBlank()) {
            return;
        }
        String c = content.trim();
        if (c.length() > MAX_CONTENT) {
            c = c.substring(0, MAX_CONTENT);
        }
        Danmaku d = new Danmaku();
        d.setRoomId(roomId);
        d.setUserId(userId);
        d.setContent(c);
        d.setVideoTime(videoTime != null ? videoTime : 0);
        danmakuMapper.insert(d);
    }

    public List<DanmakuVO> listForRoom(long roomId, int limit) {
        int l = Math.min(Math.max(limit, 1), 200);
        List<Danmaku> rows = danmakuMapper.selectList(
                new LambdaQueryWrapper<Danmaku>()
                        .eq(Danmaku::getRoomId, roomId)
                        .orderByDesc(Danmaku::getSendTime)
                        .last("LIMIT " + l));
        Collections.reverse(rows);

        if (rows.isEmpty()) {
            return List.of();
        }

        Set<Long> userIds = rows.stream().map(Danmaku::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, User> userMap = userIds.isEmpty()
                ? Map.of()
                : userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(User::getId, u -> u));

        List<DanmakuVO> out = new ArrayList<>(rows.size());
        for (Danmaku row : rows) {
            DanmakuVO vo = new DanmakuVO();
            vo.setId(row.getId());
            vo.setContent(row.getContent());
            vo.setVideoTime(row.getVideoTime());
            vo.setSendTime(row.getSendTime());
            User u = row.getUserId() != null ? userMap.get(row.getUserId()) : null;
            if (u != null) {
                vo.setUsername(u.getUsername());
                vo.setNickname(u.getNickname());
            }
            out.add(vo);
        }
        return out;
    }
}
