package com.syncspace.service;

import com.syncspace.entity.Danmaku;
import com.syncspace.entity.User;
import com.syncspace.mapper.DanmakuMapper;
import com.syncspace.mapper.UserMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DanmakuService {

    private final DanmakuMapper danmakuMapper;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String[] SENSITIVE_WORDS = {"fuck", "shit", "damn", "垃圾", "智障", "废物"};

    public DanmakuService(DanmakuMapper danmakuMapper, UserMapper userMapper,
                         RedisTemplate<String, Object> redisTemplate) {
        this.danmakuMapper = danmakuMapper;
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
    }

    public Danmaku saveDanmaku(Long roomId, Long userId, String content, String color, Float position) {
        String filteredContent = filterSensitiveWords(content);

        Danmaku danmaku = new Danmaku();
        danmaku.setRoomId(roomId);
        danmaku.setUserId(userId);
        danmaku.setContent(filteredContent);
        danmaku.setColor(color != null ? color : "#FFFFFF");
        danmaku.setPosition(position != null ? position : 0f);
        danmaku.setSendTime(LocalDateTime.now());
        danmakuMapper.insert(danmaku);

        User user = userMapper.selectById(userId);
        danmaku.setUsername(user.getUsername());
        danmaku.setAvatar(user.getAvatar());

        redisTemplate.convertAndSend("danmaku:" + roomId, danmaku);

        return danmaku;
    }

    public List<Danmaku> getRecentDanmaku(Long roomId, Integer limit) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Danmaku> wrapper =
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Danmaku::getRoomId, roomId)
               .orderByDesc(Danmaku::getSendTime)
               .last("LIMIT " + (limit != null ? limit : 100));
        List<Danmaku> danmakus = danmakuMapper.selectList(wrapper);

        for (Danmaku danmaku : danmakus) {
            User user = userMapper.selectById(danmaku.getUserId());
            danmaku.setUsername(user.getUsername());
            danmaku.setAvatar(user.getAvatar());
        }

        return danmakus;
    }

    private String filterSensitiveWords(String content) {
        if (content == null) return "";
        String result = content;
        for (String word : SENSITIVE_WORDS) {
            result = result.replaceAll("(?i)" + java.util.regex.Pattern.quote(word), "***");
        }
        return result;
    }
}
