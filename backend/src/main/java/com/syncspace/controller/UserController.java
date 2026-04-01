package com.syncspace.controller;

import com.syncspace.dto.ApiResponse;
import com.syncspace.entity.User;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.AuthService;
import com.syncspace.service.FollowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;
    private final FollowService followService;

    public UserController(AuthService authService, FollowService followService) {
        this.authService = authService;
        this.followService = followService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long userId) {
        User user = authService.getUserById(userId);
        if (user != null) {
            user.setPassword(null);
            return ResponseEntity.ok(ApiResponse.success(user));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error("用户不存在"));
    }

    @PostMapping("/{userId}/follow")
    public ResponseEntity<ApiResponse<Void>> follow(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long userId) {
        try {
            followService.follow(user.getUserId(), userId);
            return ResponseEntity.ok(ApiResponse.success());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<ApiResponse<List<User>>> getFollowers(@PathVariable Long userId) {
        List<User> followers = followService.getFollowers(userId);
        followers.forEach(u -> u.setPassword(null));
        return ResponseEntity.ok(ApiResponse.success(followers));
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<ApiResponse<List<User>>> getFollowing(@PathVariable Long userId) {
        List<User> following = followService.getFollowees(userId);
        following.forEach(u -> u.setPassword(null));
        return ResponseEntity.ok(ApiResponse.success(following));
    }

    @GetMapping("/{userId}/followers/count")
    public ResponseEntity<ApiResponse<Integer>> getFollowerCount(@PathVariable Long userId) {
        int count = followService.getFollowerCount(userId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @GetMapping("/{userId}/following/count")
    public ResponseEntity<ApiResponse<Integer>> getFollowingCount(@PathVariable Long userId) {
        int count = followService.getFolloweeCount(userId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @GetMapping("/{userId}/isfollowing")
    public ResponseEntity<ApiResponse<Boolean>> isFollowing(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long userId) {
        boolean result = followService.isFollowing(user.getUserId(), userId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
