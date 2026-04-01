package com.syncspace.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.CreateRoomRequest;
import com.syncspace.entity.Room;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Room>> createRoom(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody CreateRoomRequest request) {
        try {
            Room room = roomService.createRoom(user.getUserId(), request);
            return ResponseEntity.ok(ApiResponse.success(room));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Room>>> getRoomList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Page<Room> rooms = roomService.getRoomList(page, size, status);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Room>> getRoom(@PathVariable Long id) {
        try {
            Room room = roomService.getRoomById(id);
            return ResponseEntity.ok(ApiResponse.success(room));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/code/{roomCode}")
    public ResponseEntity<ApiResponse<Room>> getRoomByCode(@PathVariable String roomCode) {
        Room room = roomService.getRoomByCode(roomCode);
        if (room != null) {
            return ResponseEntity.ok(ApiResponse.success(room));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error("房间不存在"));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<ApiResponse<Void>> joinRoom(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> request) {
        try {
            String password = request != null ? request.get("password") : null;
            roomService.joinRoom(id, user.getUserId(), password);
            return ResponseEntity.ok(ApiResponse.success());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveRoom(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        try {
            roomService.leaveRoom(id, user.getUserId());
            return ResponseEntity.ok(ApiResponse.success());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}/state")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRoomState(@PathVariable Long id) {
        Map<String, Object> state = roomService.getRoomState(id);
        return ResponseEntity.ok(ApiResponse.success(state));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<ApiResponse<Void>> closeRoom(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        try {
            roomService.closeRoom(id);
            return ResponseEntity.ok(ApiResponse.success());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Page<Room>>> getUserRooms(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Room> rooms = roomService.getUserRooms(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
}
