package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.syncspace.dto.*;
import com.syncspace.entity.*;
import com.syncspace.mapper.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NoteService {

    private final NoteMapper noteMapper;
    private final UserMapper userMapper;
    private final NoteLikeMapper noteLikeMapper;
    private final NoteCollectMapper noteCollectMapper;
    private final NoteCommentMapper noteCommentMapper;
    private final ObjectMapper objectMapper;

    public NoteService(NoteMapper noteMapper, UserMapper userMapper,
                       NoteLikeMapper noteLikeMapper, NoteCollectMapper noteCollectMapper,
                       NoteCommentMapper noteCommentMapper,
                       ObjectMapper objectMapper) {
        this.noteMapper = noteMapper;
        this.userMapper = userMapper;
        this.noteLikeMapper = noteLikeMapper;
        this.noteCollectMapper = noteCollectMapper;
        this.noteCommentMapper = noteCommentMapper;
        this.objectMapper = objectMapper;
    }

    public NoteVO createNote(Long userId, NoteRequest req) {
        Note note = new Note();
        note.setUserId(userId);
        note.setTitle(req.getTitle());
        note.setContent(req.getContent());
        note.setType(req.getType());
        note.setCoverUrl(req.getCoverUrl());
        note.setLikeCount(0);
        note.setCollectCount(0);
        note.setCommentCount(0);
        note.setViewCount(0);

        try {
            if (req.getMediaUrls() != null) {
                note.setMediaUrls(objectMapper.writeValueAsString(req.getMediaUrls()));
            }
            if (req.getTags() != null) {
                note.setTags(objectMapper.writeValueAsString(req.getTags()));
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("数据序列化失败");
        }

        noteMapper.insert(note);
        User author = userMapper.selectById(userId);
        return toVO(note, author, false, false);
    }

    public Page<NoteVO> getFeed(int page, int size, String tag, Long currentUserId) {
        Page<Note> notePage = new Page<>(page, size);
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();

        if (tag != null && !tag.isEmpty()) {
            wrapper.like(Note::getTags, tag);
        }
        wrapper.orderByDesc(Note::getCreateTime);

        noteMapper.selectPage(notePage, wrapper);

        Page<NoteVO> voPage = new Page<>(notePage.getCurrent(), notePage.getSize(), notePage.getTotal());
        voPage.setRecords(buildNoteVOs(notePage.getRecords(), currentUserId));
        return voPage;
    }

    public NoteVO getDetail(Long noteId, Long currentUserId) {
        noteMapper.incrementViewCount(noteId);
        Note note = noteMapper.selectById(noteId);
        if (note == null) {
            throw new RuntimeException("笔记不存在");
        }

        return buildSingleNoteVO(note, currentUserId);
    }

    public boolean toggleLike(Long noteId, Long userId) {
        NoteLike existing = noteLikeMapper.selectOne(
                new LambdaQueryWrapper<NoteLike>()
                        .eq(NoteLike::getNoteId, noteId)
                        .eq(NoteLike::getUserId, userId));

        Note note = noteMapper.selectById(noteId);
        if (note == null) throw new RuntimeException("笔记不存在");

        if (existing != null) {
            noteLikeMapper.deleteById(existing.getId());
            note.setLikeCount(Math.max(0, note.getLikeCount() - 1));
            noteMapper.updateById(note);
            return false;
        } else {
            NoteLike like = new NoteLike();
            like.setNoteId(noteId);
            like.setUserId(userId);
            noteLikeMapper.insert(like);
            note.setLikeCount(note.getLikeCount() + 1);
            noteMapper.updateById(note);
            return true;
        }
    }

    public boolean toggleCollect(Long noteId, Long userId) {
        NoteCollect existing = noteCollectMapper.selectOne(
                new LambdaQueryWrapper<NoteCollect>()
                        .eq(NoteCollect::getNoteId, noteId)
                        .eq(NoteCollect::getUserId, userId));

        Note note = noteMapper.selectById(noteId);
        if (note == null) throw new RuntimeException("笔记不存在");

        if (existing != null) {
            noteCollectMapper.deleteById(existing.getId());
            note.setCollectCount(Math.max(0, note.getCollectCount() - 1));
            noteMapper.updateById(note);
            return false;
        } else {
            NoteCollect collect = new NoteCollect();
            collect.setNoteId(noteId);
            collect.setUserId(userId);
            noteCollectMapper.insert(collect);
            note.setCollectCount(note.getCollectCount() + 1);
            noteMapper.updateById(note);
            return true;
        }
    }

    public CommentVO addComment(Long noteId, Long userId, CommentRequest req) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) throw new RuntimeException("笔记不存在");

        NoteComment comment = new NoteComment();
        comment.setNoteId(noteId);
        comment.setUserId(userId);
        comment.setContent(req.getContent());
        comment.setParentId(req.getParentId());
        noteCommentMapper.insert(comment);

        note.setCommentCount(note.getCommentCount() + 1);
        noteMapper.updateById(note);

        User user = userMapper.selectById(userId);
        return toCommentVO(comment, user);
    }

    public List<CommentVO> getComments(Long noteId) {
        List<NoteComment> comments = noteCommentMapper.selectList(
                new LambdaQueryWrapper<NoteComment>()
                        .eq(NoteComment::getNoteId, noteId)
                        .orderByAsc(NoteComment::getCreateTime));

        if (comments.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = comments.stream().map(NoteComment::getUserId).collect(Collectors.toSet());
        Map<Long, User> users = loadUsersByIds(userIds);
        return comments.stream()
                .map(c -> toCommentVO(c, users.get(c.getUserId())))
                .collect(Collectors.toList());
    }

    public Page<NoteVO> getUserNotes(Long userId, int page, int size, Long currentUserId) {
        Page<Note> notePage = new Page<>(page, size);
        noteMapper.selectPage(notePage,
                new LambdaQueryWrapper<Note>()
                        .eq(Note::getUserId, userId)
                        .orderByDesc(Note::getCreateTime));

        Page<NoteVO> voPage = new Page<>(notePage.getCurrent(), notePage.getSize(), notePage.getTotal());
        voPage.setRecords(buildNoteVOs(notePage.getRecords(), currentUserId));
        return voPage;
    }

    public Page<NoteVO> getUserCollections(Long userId, int page, int size) {
        Page<NoteCollect> collectPage = new Page<>(page, size);
        noteCollectMapper.selectPage(collectPage,
                new LambdaQueryWrapper<NoteCollect>()
                        .eq(NoteCollect::getUserId, userId)
                        .orderByDesc(NoteCollect::getCreateTime));

        if (collectPage.getRecords().isEmpty()) {
            return new Page<>(page, size, collectPage.getTotal());
        }

        List<Long> noteIdsInOrder = collectPage.getRecords().stream()
                .map(NoteCollect::getNoteId)
                .collect(Collectors.toList());
        List<Note> notesRaw = noteMapper.selectBatchIds(noteIdsInOrder);
        Map<Long, Note> byId = notesRaw.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Note::getId, Function.identity(), (a, b) -> a));

        List<Note> ordered = noteIdsInOrder.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Page<NoteVO> voPage = new Page<>(collectPage.getCurrent(), collectPage.getSize(), collectPage.getTotal());
        voPage.setRecords(buildNoteVOs(ordered, userId));
        return voPage;
    }

    public void deleteNote(Long noteId, Long userId) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) throw new RuntimeException("笔记不存在");
        if (!note.getUserId().equals(userId)) throw new RuntimeException("无权限删除");
        noteMapper.deleteById(noteId);
    }

    private NoteVO buildSingleNoteVO(Note note, Long currentUserId) {
        Set<Long> liked = Collections.emptySet();
        Set<Long> collected = Collections.emptySet();
        if (currentUserId != null) {
            liked = loadLikedNoteIds(List.of(note.getId()), currentUserId);
            collected = loadCollectedNoteIds(List.of(note.getId()), currentUserId);
        }
        Map<Long, User> authors = loadUsersByIds(Set.of(note.getUserId()));
        return toVO(note, authors.get(note.getUserId()),
                liked.contains(note.getId()), collected.contains(note.getId()));
    }

    private List<NoteVO> buildNoteVOs(List<Note> notes, Long currentUserId) {
        if (notes == null || notes.isEmpty()) {
            return List.of();
        }
        Set<Long> authorIds = notes.stream().map(Note::getUserId).collect(Collectors.toSet());
        Map<Long, User> authors = loadUsersByIds(authorIds);

        Set<Long> liked = currentUserId == null ? Set.of()
                : loadLikedNoteIds(notes.stream().map(Note::getId).collect(Collectors.toList()), currentUserId);
        Set<Long> collected = currentUserId == null ? Set.of()
                : loadCollectedNoteIds(notes.stream().map(Note::getId).collect(Collectors.toList()), currentUserId);

        return notes.stream()
                .map(n -> toVO(n, authors.get(n.getUserId()),
                        liked.contains(n.getId()), collected.contains(n.getId())))
                .collect(Collectors.toList());
    }

    private Map<Long, User> loadUsersByIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        List<User> list = userMapper.selectBatchIds(ids);
        return list.stream().collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));
    }

    private Set<Long> loadLikedNoteIds(List<Long> noteIds, Long userId) {
        if (noteIds.isEmpty()) {
            return Set.of();
        }
        List<NoteLike> rows = noteLikeMapper.selectList(
                new LambdaQueryWrapper<NoteLike>()
                        .in(NoteLike::getNoteId, noteIds)
                        .eq(NoteLike::getUserId, userId));
        return rows.stream().map(NoteLike::getNoteId).collect(Collectors.toSet());
    }

    private Set<Long> loadCollectedNoteIds(List<Long> noteIds, Long userId) {
        if (noteIds.isEmpty()) {
            return Set.of();
        }
        List<NoteCollect> rows = noteCollectMapper.selectList(
                new LambdaQueryWrapper<NoteCollect>()
                        .in(NoteCollect::getNoteId, noteIds)
                        .eq(NoteCollect::getUserId, userId));
        return rows.stream().map(NoteCollect::getNoteId).collect(Collectors.toSet());
    }

    private NoteVO toVO(Note note, User author, boolean liked, boolean collected) {
        NoteVO vo = new NoteVO();
        vo.setId(note.getId());
        vo.setUserId(note.getUserId());
        vo.setTitle(note.getTitle());
        vo.setContent(note.getContent());
        vo.setMediaUrls(note.getMediaUrls());
        vo.setCoverUrl(note.getCoverUrl());
        vo.setType(note.getType());
        vo.setTags(note.getTags());
        vo.setLikeCount(note.getLikeCount());
        vo.setCollectCount(note.getCollectCount());
        vo.setCommentCount(note.getCommentCount());
        vo.setViewCount(note.getViewCount());
        vo.setCreateTime(note.getCreateTime());

        if (author != null) {
            vo.setUsername(author.getUsername());
            vo.setNickname(author.getNickname());
            vo.setUserAvatar(author.getAvatar());
        }

        vo.setIsLiked(liked);
        vo.setIsCollected(collected);

        return vo;
    }

    private CommentVO toCommentVO(NoteComment comment, User user) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setNoteId(comment.getNoteId());
        vo.setUserId(comment.getUserId());
        vo.setParentId(comment.getParentId());
        vo.setContent(comment.getContent());
        vo.setCreateTime(comment.getCreateTime());

        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
        }

        return vo;
    }
}
