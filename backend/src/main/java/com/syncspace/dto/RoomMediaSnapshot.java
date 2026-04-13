package com.syncspace.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 房间媒体权威状态（与 Redis Hash / 广播一致）。
 */
@Data
@Builder
public class RoomMediaSnapshot {
    private long roomId;
    private long hostId;
    /** 最近一次房主事件时刻的媒体时间轴位置（秒） */
    private double baseTime;
    private boolean playing;
    private double playbackRate;
    /** 与 baseTime 对应的服务器事件时间（epoch ms） */
    private long lastEventAtMs;
    /** 生成该快照时的服务器时间（epoch ms），供客户端本地外推 */
    private long serverNowMs;
    private long stateVersion;
    /** 已外推到 serverNowMs 的绝对播放头（秒），客户端可直接 seek */
    private double authoritativeTime;
}
