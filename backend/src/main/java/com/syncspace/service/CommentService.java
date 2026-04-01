package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.entity.NoteComment;
import com.syncspace.entity.User;
import com.syncspace.mapper.NoteCommentMapper;
import com.syncspace.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommentService {

    private final NoteCommentMapper commentMapper;
    private final UserMapper userMapper;

    public CommentService(NoteCommentMapper commentMapper, UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.userMapper = userMapper;
    }

    public NoteComment addComment(Long userId, Long noteId, Long parentId, String content) {
        NoteComment comment = new NoteComment();
        comment.setNoteId(noteId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);

        User author = userMapper.selectById(userId);
        comment.setAuthor(author);

        if (parentId != null && parentId > 0) {
            User parentAuthor = userMapper.selectById(commentMapper.selectById(parentId).getUserId());
            comment.setParentAuthorName(parentAuthor.getUsername());
        }

        return comment;
    }

    public List<NoteComment> getCommentsByNoteId(Long noteId) {
        LambdaQueryWrapper<NoteComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteComment::getNoteId, noteId)
               .orderByAsc(NoteComment::getCreateTime);
        List<NoteComment> comments = commentMapper.selectList(wrapper);

        for (NoteComment comment : comments) {
            User author = userMapper.selectById(comment.getUserId());
            comment.setAuthor(author);

            if (comment.getParentId() != null && comment.getParentId() > 0) {
                NoteComment parentComment = commentMapper.selectById(comment.getParentId());
                if (parentComment != null) {
                    User parentAuthor = userMapper.selectById(parentComment.getUserId());
                    comment.setParentAuthorName(parentAuthor.getUsername());
                }
            }
        }

        return comments;
    }

    public void deleteComment(Long commentId, Long userId) {
        NoteComment comment = commentMapper.selectById(commentId);
        if (comment != null && comment.getUserId().equals(userId)) {
            commentMapper.deleteById(commentId);
        }
    }
}
