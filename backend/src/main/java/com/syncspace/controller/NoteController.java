package com.syncspace.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.CreateNoteRequest;
import com.syncspace.entity.Note;
import com.syncspace.entity.NoteComment;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.CommentService;
import com.syncspace.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;
    private final CommentService commentService;

    public NoteController(NoteService noteService, CommentService commentService) {
        this.noteService = noteService;
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Note>> createNote(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody CreateNoteRequest request) {
        try {
            Note note = noteService.createNote(user.getUserId(), request);
            return ResponseEntity.ok(ApiResponse.success(note));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/feed")
    public ResponseEntity<ApiResponse<Page<Note>>> getFeed(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String tag) {
        Page<Note> notes = noteService.getFeed(user != null ? user.getUserId() : null, page, size, tag);
        return ResponseEntity.ok(ApiResponse.success(notes));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Note>> getNote(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        try {
            Note note = noteService.getNoteById(id, user != null ? user.getUserId() : null);
            return ResponseEntity.ok(ApiResponse.success(note));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Page<Note>>> getUserNotes(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Note> notes = noteService.getUserNotes(
            user != null ? user.getUserId() : null, userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(notes));
    }

    @GetMapping("/collections/{userId}")
    public ResponseEntity<ApiResponse<Page<Note>>> getUserCollections(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Note> notes = noteService.getUserCollections(
            user != null ? user.getUserId() : null, userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(notes));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse<Void>> likeNote(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        try {
            noteService.likeNote(user.getUserId(), id);
            return ResponseEntity.ok(ApiResponse.success());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/collect")
    public ResponseEntity<ApiResponse<Void>> collectNote(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        try {
            noteService.collectNote(user.getUserId(), id);
            return ResponseEntity.ok(ApiResponse.success());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<List<NoteComment>>> getComments(@PathVariable Long id) {
        List<NoteComment> comments = commentService.getCommentsByNoteId(id);
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<NoteComment>> addComment(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Long parentId = request.get("parentId") != null ?
                Long.parseLong(request.get("parentId").toString()) : null;
            String content = request.get("content").toString();
            NoteComment comment = commentService.addComment(user.getUserId(), id, parentId, content);
            return ResponseEntity.ok(ApiResponse.success(comment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
