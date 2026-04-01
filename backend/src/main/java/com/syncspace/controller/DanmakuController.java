package com.syncspace.controller;

import com.syncspace.dto.ApiResponse;
import com.syncspace.entity.Danmaku;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.DanmakuService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/danmaku")
public class DanmakuController {

    private final DanmakuService danmakuService;

    public DanmakuController(DanmakuService danmakuService) {
        this.danmakuService = danmakuService;
    }

    @PostMapping("/{roomId}")
    public ResponseEntity<ApiResponse<Danmaku>> sendDanmaku(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long roomId,
            @RequestBody Map<String, Object> request) {
        try {
            String content = request.get("content").toString();
            String color = request.get("color") != null ? request.get("color").toString() : null;
            Float position = request.get("position") != null ?
                Float.parseFloat(request.get("position").toString()) : null;

            Danmaku danmaku = danmakuService.saveDanmaku(roomId, user.getUserId(), content, color, position);
            return ResponseEntity.ok(ApiResponse.success(danmaku));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<ApiResponse<List<Danmaku>>> getRecentDanmaku(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "100") Integer limit) {
        List<Danmaku> danmakus = danmakuService.getRecentDanmaku(roomId, limit);
        return ResponseEntity.ok(ApiResponse.success(danmakus));
    }
}
