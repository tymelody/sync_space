package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.entity.Note;
import com.syncspace.entity.NoteLike;
import com.syncspace.entity.NoteCollect;
import com.syncspace.entity.User;
import com.syncspace.mapper.NoteMapper;
import com.syncspace.mapper.NoteLikeMapper;
import com.syncspace.mapper.NoteCollectMapper;
import com.syncspace.mapper.UserMapper;
import com.syncspace.dto.CreateNoteRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NoteService {

    private final NoteMapper noteMapper;
    private final NoteLikeMapper noteLikeMapper;
    private final NoteCollectMapper noteCollectMapper;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final NotificationService notificationService;

    public NoteService(NoteMapper noteMapper, NoteLikeMapper noteLikeMapper,
                       NoteCollectMapper noteCollectMapper, UserMapper userMapper,
                       RedisTemplate<String, Object> redisTemplate,
                       NotificationService notificationService) {
        this.noteMapper = noteMapper;
        this.noteLikeMapper = noteLikeMapper;
        this.noteCollectMapper = noteCollectMapper;
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
        this.notificationService = notificationService;
    }

    @Transactional
    public Note createNote(Long userId, CreateNoteRequest request) {
        Note note = new Note();
        note.setUserId(userId);
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setMediaUrls(request.getMediaUrls());
        note.setType(request.getType() != null ? request.getType() : 1);
        note.setTags(request.getTags());
        note.setLikeCount(0);
        note.setCollectCount(0);
        note.setCommentCount(0);
        note.setCreateTime(LocalDateTime.now());
        noteMapper.insert(note);

        redisTemplate.opsForZSet().add("hot_notes", note.getId().toString(), 0);

        return note;
    }

    public Page<Note> getFeed(Long userId, Integer page, Integer size, String tag) {
        Page<Note> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(tag != null && !tag.isEmpty(), Note::getTags, tag)
               .orderByDesc(Note::getCreateTime);
        Page<Note> notePage = noteMapper.selectPage(pageParam, wrapper);

        for (Note note : notePage.getRecords()) {
            User author = userMapper.selectById(note.getUserId());
            note.setAuthor(author);

            if (userId != null) {
                note.setIsLiked(isLiked(userId, note.getId()));
                note.setIsCollected(isCollected(userId, note.getId()));
            }

            Double score = redisTemplate.opsForZSet().score("hot_notes", note.getId().toString());
            if (score != null) {
                note.setLikeCount(score.intValue());
            }
        }

        return notePage;
    }

    public Note getNoteById(Long noteId, Long userId) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) {
            throw new RuntimeException("笔记不存在");
        }

        User author = userMapper.selectById(note.getUserId());
        note.setAuthor(author);

        if (userId != null) {
            note.setIsLiked(isLiked(userId, note.getId()));
            note.setIsCollected(isCollected(userId, note.getId()));
        }

        return note;
    }

    public Page<Note> getUserNotes(Long userId, Long targetUserId, Integer page, Integer size) {
        Page<Note> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Note::getUserId, targetUserId)
               .orderByDesc(Note::getCreateTime);
        Page<Note> notePage = noteMapper.selectPage(pageParam, wrapper);

        for (Note note : notePage.getRecords()) {
            User author = userMapper.selectById(note.getUserId());
            note.setAuthor(author);
            if (userId != null) {
                note.setIsLiked(isLiked(userId, note.getId()));
                note.setIsCollected(isCollected(userId, note.getId()));
            }
        }

        return notePage;
    }

    public Page<Note> getUserCollections(Long userId, Long targetUserId, Integer page, Integer size) {
        Page<NoteCollect> collectPage = new Page<>(page, size);
        LambdaQueryWrapper<NoteCollect> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(NoteCollect::getUserId, targetUserId)
                      .orderByDesc(NoteCollect::getCreateTime);
        List<NoteCollect> collects = noteCollectMapper.selectPage(collectPage, collectWrapper).getRecords();

        Page<Note> notePage = new Page<>(page, size);
        List<Note> notes = new ArrayList<>();
        for (NoteCollect collect : collects) {
            Note note = noteMapper.selectById(collect.getNoteId());
            if (note != null) {
                User author = userMapper.selectById(note.getUserId());
                note.setAuthor(author);
                note.setIsCollected(true);
                notes.add(note);
            }
        }
        notePage.setRecords(notes);
        notePage.setTotal(collects.size());

        return notePage;
    }

    @Transactional
    public void likeNote(Long userId, Long noteId) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) return;

        LambdaQueryWrapper<NoteLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteLike::getUserId, userId).eq(NoteLike::getNoteId, noteId);

        if (noteLikeMapper.selectCount(wrapper).intValue() > 0) {
            noteLikeMapper.delete(wrapper);
            noteMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Note>()
                    .eq(Note::getId, noteId)
                    .setSql("like_count = like_count - 1"));
            redisTemplate.opsForZSet().incrementScore("hot_notes", noteId.toString(), -1);
        } else {
            NoteLike like = new NoteLike();
            like.setUserId(userId);
            like.setNoteId(noteId);
            like.setCreateTime(LocalDateTime.now());
            noteLikeMapper.insert(like);
            noteMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Note>()
                    .eq(Note::getId, noteId)
                    .setSql("like_count = like_count + 1"));
            redisTemplate.opsForZSet().incrementScore("hot_notes", noteId.toString(), 1);

            if (!note.getUserId().equals(userId)) {
                notificationService.createNotification(
                    note.getUserId(), userId, "LIKE",
                    noteId, "note", "赞了你的笔记"
                );
            }
        }
    }

    @Transactional
    public void collectNote(Long userId, Long noteId) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) return;

        LambdaQueryWrapper<NoteCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteCollect::getUserId, userId).eq(NoteCollect::getNoteId, noteId);

        if (noteCollectMapper.selectCount(wrapper).intValue() > 0) {
            noteCollectMapper.delete(wrapper);
            noteMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Note>()
                    .eq(Note::getId, noteId)
                    .setSql("collect_count = collect_count - 1"));
        } else {
            NoteCollect collect = new NoteCollect();
            collect.setUserId(userId);
            collect.setNoteId(noteId);
            collect.setCreateTime(LocalDateTime.now());
            noteCollectMapper.insert(collect);
            noteMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Note>()
                    .eq(Note::getId, noteId)
                    .setSql("collect_count = collect_count + 1"));

            if (!note.getUserId().equals(userId)) {
                notificationService.createNotification(
                    note.getUserId(), userId, "COLLECT",
                    noteId, "note", "收藏了你的笔记"
                );
            }
        }
    }

    public boolean isLiked(Long userId, Long noteId) {
        LambdaQueryWrapper<NoteLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteLike::getUserId, userId).eq(NoteLike::getNoteId, noteId);
        return noteLikeMapper.selectCount(wrapper).intValue() > 0;
    }

    public boolean isCollected(Long userId, Long noteId) {
        LambdaQueryWrapper<NoteCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteCollect::getUserId, userId).eq(NoteCollect::getNoteId, noteId);
        return noteCollectMapper.selectCount(wrapper).intValue() > 0;
    }
}
