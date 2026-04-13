package com.syncspace.util;

import java.time.Duration;

public final class RedisKeys {

    /**
     * 有成员心跳 / 房主操作时刷新；到期后 Redis 状态失效，配合定时任务收敛 DB。
     */
    public static final Duration ROOM_ACTIVITY_TTL = Duration.ofMinutes(45);

    private RedisKeys() {
    }

    public static String roomState(long roomId) {
        return "room:" + roomId + ":state";
    }

    public static String roomMembers(long roomId) {
        return "room:" + roomId + ":members";
    }

    public static String roomVersion(long roomId) {
        return "room:" + roomId + ":version";
    }
}
