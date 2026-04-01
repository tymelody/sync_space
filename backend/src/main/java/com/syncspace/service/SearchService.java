package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.entity.Note;
import com.syncspace.entity.User;
import com.syncspace.mapper.NoteMapper;
import com.syncspace.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SearchService {

    private final NoteMapper noteMapper;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public SearchService(NoteMapper noteMapper, UserMapper userMapper,
                        RedisTemplate<String, Object> redisTemplate) {
        this.noteMapper = noteMapper;
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
    }

    public Page<Note> searchNotes(String keyword, Long userId, Integer page, Integer size) {
        Page<Note> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Note::getTitle, keyword)
                   .or()
                   .like(Note::getContent, keyword)
                   .or()
                   .like(Note::getTags, keyword);
        }

        wrapper.orderByDesc(Note::getLikeCount, Note::getCreateTime);
        Page<Note> notePage = noteMapper.selectPage(pageParam, wrapper);

        for (Note note : notePage.getRecords()) {
            User author = userMapper.selectById(note.getUserId());
            note.setAuthor(author);
        }

        return notePage;
    }

    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(User::getUsername, keyword)
               .or()
               .like(User::getBio, keyword)
               .or()
               .like(User::getTags, keyword)
               .orderByDesc(User::getCreateTime)
               .last("LIMIT 20");

        List<User> users = userMapper.selectList(wrapper);
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    public Page<Note> searchByTag(String tag, Integer page, Integer size) {
        Page<Note> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Note::getTags, tag)
               .orderByDesc(Note::getLikeCount, Note::getCreateTime);
        Page<Note> notePage = noteMapper.selectPage(pageParam, wrapper);

        for (Note note : notePage.getRecords()) {
            User author = userMapper.selectById(note.getUserId());
            note.setAuthor(author);
        }

        return notePage;
    }
}
