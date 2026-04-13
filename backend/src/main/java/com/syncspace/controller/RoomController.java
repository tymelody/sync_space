package com.syncspace.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.dto.Result;
import com.syncspace.dto.RoomRequest;
import com.syncspace.dto.RoomVO;
import com.syncspace.security.UserPrincipal;
import com.syncspace.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public Result<RoomVO> create(@AuthenticationPrincipal UserPrincipal user,
                                 @Valid @RequestBody RoomRequest req) {
        return Result.ok(roomService.createRoom(user.getId(), req));
    }

    @GetMapping
    public Result<Page<RoomVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.ok(roomService.listRooms(page, size, status));
    }

    @GetMapping("/{id}")
    public Result<RoomVO> detail(@PathVariable Long id) {
        return Result.ok(roomService.getRoom(id));
    }

    @GetMapping("/code/{code}")
    public Result<RoomVO> findByCode(@PathVariable String code) {
        return Result.ok(roomService.getRoomByCode(code));
    }

    @PostMapping("/{id}/join")
    public Result<RoomVO> join(@PathVariable Long id,
                               @AuthenticationPrincipal UserPrincipal user,
                               @RequestParam(required = false) String password) {
        return Result.ok(roomService.joinRoom(id, user.getId(), password));
    }

    @PostMapping("/{id}/leave")
    public Result<Void> leave(@PathVariable Long id,
                              @AuthenticationPrincipal UserPrincipal user) {
        roomService.leaveRoom(id, user.getId());
        return Result.ok();
    }

    @PostMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id,
                              @AuthenticationPrincipal UserPrincipal user) {
        roomService.closeRoom(id, user.getId());
        return Result.ok();
    }
}
