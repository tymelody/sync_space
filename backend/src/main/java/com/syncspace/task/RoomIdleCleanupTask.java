package com.syncspace.task;

import com.syncspace.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Redis 房间状态键带 TTL；若长期无心跳会过期。本任务将「仍标记开启但已无 Redis 状态」的房间在 DB 中关闭，避免脏数据。
 */
@Component
public class RoomIdleCleanupTask {

    private static final Logger log = LoggerFactory.getLogger(RoomIdleCleanupTask.class);

    private final RoomService roomService;

    public RoomIdleCleanupTask(RoomService roomService) {
        this.roomService = roomService;
    }

    @Scheduled(fixedDelayString = "${app.room.idle-cleanup-ms:300000}")
    public void cleanup() {
        int n = roomService.closeStaleRoomsWithoutRedisState(200);
        if (n > 0) {
            log.info("Room idle cleanup: closed {} stale rooms (no Redis state)", n);
        }
    }
}
