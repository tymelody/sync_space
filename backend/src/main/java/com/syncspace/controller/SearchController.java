package com.syncspace.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.dto.ApiResponse;
import com.syncspace.entity.Note;
import com.syncspace.entity.User;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/notes")
    public ResponseEntity<ApiResponse<Page<Note>>> searchNotes(
            @RequestParam String keyword,
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<Note> notes = searchService.searchNotes(keyword, user != null ? user.getUserId() : null, page, size);
        return ResponseEntity.ok(ApiResponse.success(notes));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> searchUsers(@RequestParam String keyword) {
        List<User> users = searchService.searchUsers(keyword);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/tags")
    public ResponseEntity<ApiResponse<Page<Note>>> searchByTag(
            @RequestParam String tag,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<Note> notes = searchService.searchByTag(tag, page, size);
        return ResponseEntity.ok(ApiResponse.success(notes));
    }
}
