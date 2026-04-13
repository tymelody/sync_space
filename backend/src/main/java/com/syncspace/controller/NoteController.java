package com.syncspace.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.dto.*;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping
    public Result<NoteVO> create(@AuthenticationPrincipal UserPrincipal user,
                                 @Valid @RequestBody NoteRequest req) {
        return Result.ok(noteService.createNote(user.getId(), req));
    }

    @GetMapping("/feed")
    public Result<Page<NoteVO>> feed(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String tag,
            @AuthenticationPrincipal UserPrincipal user) {
        Long userId = user != null ? user.getId() : null;
        return Result.ok(noteService.getFeed(page, size, tag, userId));
    }

    @GetMapping("/{id}")
    public Result<NoteVO> detail(@PathVariable Long id,
                                 @AuthenticationPrincipal UserPrincipal user) {
        Long userId = user != null ? user.getId() : null;
        return Result.ok(noteService.getDetail(id, userId));
    }

    @PostMapping("/{id}/like")
    public Result<Boolean> like(@PathVariable Long id,
                                @AuthenticationPrincipal UserPrincipal user) {
        return Result.ok(noteService.toggleLike(id, user.getId()));
    }

    @PostMapping("/{id}/collect")
    public Result<Boolean> collect(@PathVariable Long id,
                                   @AuthenticationPrincipal UserPrincipal user) {
        return Result.ok(noteService.toggleCollect(id, user.getId()));
    }

    @PostMapping("/{id}/comments")
    public Result<CommentVO> comment(@PathVariable Long id,
                                     @AuthenticationPrincipal UserPrincipal user,
                                     @Valid @RequestBody CommentRequest req) {
        return Result.ok(noteService.addComment(id, user.getId(), req));
    }

    @GetMapping("/{id}/comments")
    public Result<List<CommentVO>> comments(@PathVariable Long id) {
        return Result.ok(noteService.getComments(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id,
                               @AuthenticationPrincipal UserPrincipal user) {
        noteService.deleteNote(id, user.getId());
        return Result.ok();
    }
}
