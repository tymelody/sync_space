package com.syncspace.controller;

import com.syncspace.dto.DanmakuVO;
import com.syncspace.dto.Result;
import com.syncspace.service.DanmakuService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/danmaku")
public class DanmakuController {

    private final DanmakuService danmakuService;

    public DanmakuController(DanmakuService danmakuService) {
        this.danmakuService = danmakuService;
    }

    @GetMapping("/room/{roomId}")
    public Result<List<DanmakuVO>> listByRoom(@PathVariable Long roomId,
                                              @RequestParam(defaultValue = "100") int limit) {
        return Result.ok(danmakuService.listForRoom(roomId, limit));
    }
}
