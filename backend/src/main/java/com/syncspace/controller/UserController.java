package com.syncspace.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.dto.NoteVO;
import com.syncspace.dto.Result;
import com.syncspace.dto.UserVO;
import com.syncspace.entity.User;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.NoteService;
import com.syncspace.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final NoteService noteService;

    public UserController(UserService userService, NoteService noteService) {
        this.userService = userService;
        this.noteService = noteService;
    }

    @GetMapping("/me")
    public Result<UserVO> me(@AuthenticationPrincipal UserPrincipal user) {
        return Result.ok(userService.getProfile(user.getId(), user.getId()));
    }

    @GetMapping("/{id}/profile")
    public Result<UserVO> profile(@PathVariable Long id,
                                  @AuthenticationPrincipal UserPrincipal user) {
        Long currentUserId = user != null ? user.getId() : null;
        return Result.ok(userService.getProfile(id, currentUserId));
    }

    @PutMapping("/me")
    public Result<UserVO> update(@AuthenticationPrincipal UserPrincipal user,
                                 @RequestBody User updates) {
        return Result.ok(userService.updateProfile(user.getId(), updates));
    }

    @PostMapping("/{id}/follow")
    public Result<Boolean> follow(@PathVariable Long id,
                                  @AuthenticationPrincipal UserPrincipal user) {
        return Result.ok(userService.toggleFollow(user.getId(), id));
    }

    @GetMapping("/{id}/notes")
    public Result<Page<NoteVO>> userNotes(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal user) {
        Long currentUserId = user != null ? user.getId() : null;
        return Result.ok(noteService.getUserNotes(id, page, size, currentUserId));
    }

    @GetMapping("/me/collections")
    public Result<Page<NoteVO>> myCollections(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(noteService.getUserCollections(user.getId(), page, size));
    }
}
