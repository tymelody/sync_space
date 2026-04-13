CREATE DATABASE IF NOT EXISTS sync_space DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sync_space;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT(20) NOT NULL,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(100) NOT NULL,
    `nickname` VARCHAR(50) DEFAULT NULL,
    `avatar` VARCHAR(255) DEFAULT '/files/default-avatar.png',
    `bio` VARCHAR(200) DEFAULT NULL,
    `tags` VARCHAR(500) DEFAULT NULL,
    `gender` TINYINT(1) DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT(1) DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `note` (
    `id` BIGINT(20) NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `content` TEXT,
    `media_urls` TEXT,
    `cover_url` VARCHAR(255) DEFAULT NULL,
    `type` TINYINT(1) DEFAULT 1 COMMENT '1:image-text 2:video',
    `tags` VARCHAR(500) DEFAULT NULL,
    `like_count` INT DEFAULT 0,
    `collect_count` INT DEFAULT 0,
    `comment_count` INT DEFAULT 0,
    `view_count` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT(1) DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `note_like` (
    `id` BIGINT(20) NOT NULL,
    `note_id` BIGINT(20) NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_note_user` (`note_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `note_collect` (
    `id` BIGINT(20) NOT NULL,
    `note_id` BIGINT(20) NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_note_user` (`note_id`, `user_id`),
    KEY `idx_user_create_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `note_comment` (
    `id` BIGINT(20) NOT NULL,
    `note_id` BIGINT(20) NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    `parent_id` BIGINT(20) DEFAULT NULL,
    `content` VARCHAR(500) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT(1) DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_note_id` (`note_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `room` (
    `id` BIGINT(20) NOT NULL,
    `room_code` VARCHAR(20) NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `host_id` BIGINT(20) NOT NULL,
    `media_url` VARCHAR(500) DEFAULT NULL,
    `media_title` VARCHAR(200) DEFAULT NULL,
    `cover_url` VARCHAR(255) DEFAULT NULL,
    `status` TINYINT(1) DEFAULT 1 COMMENT '1:active 0:closed',
    `current_time` DOUBLE DEFAULT 0,
    `is_playing` TINYINT(1) DEFAULT 0,
    `playback_rate` DOUBLE DEFAULT 1,
    `password` VARCHAR(50) DEFAULT NULL,
    `max_members` INT DEFAULT 20,
    `member_count` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_code` (`room_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `room_member` (
    `id` BIGINT(20) NOT NULL,
    `room_id` BIGINT(20) NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    `role` TINYINT(1) DEFAULT 0 COMMENT '1:host 0:viewer',
    `join_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_user` (`room_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `danmaku` (
    `id` BIGINT(20) NOT NULL,
    `room_id` BIGINT(20) NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    `content` VARCHAR(500) NOT NULL,
    `video_time` DOUBLE DEFAULT 0,
    `send_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `follow` (
    `id` BIGINT(20) NOT NULL,
    `follower_id` BIGINT(20) NOT NULL,
    `following_id` BIGINT(20) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_following` (`follower_id`, `following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Demo user (password: 123456, BCrypt encoded)
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `avatar`, `bio`, `tags`)
VALUES (1, 'demo', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '同频体验官', '/files/default-avatar.png', '欢迎来到同频！', '["电影","音乐","学习"]');

INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `avatar`, `bio`, `tags`)
VALUES (2, 'alice', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '爱丽丝', '/files/default-avatar.png', '热爱生活的人', '["美食","旅行","摄影"]');

-- Sample notes
INSERT IGNORE INTO `note` (`id`, `user_id`, `title`, `content`, `type`, `tags`, `like_count`, `collect_count`, `comment_count`, `view_count`)
VALUES
(1, 1, '今日份电影推荐', '最近看了一部超棒的电影，画面和音乐都非常震撼！强烈推荐大家去看。故事讲述了一个关于勇气和友谊的冒险旅程，看完之后感触很深。', 1, '["电影","推荐"]', 12, 5, 3, 88),
(2, 1, '校园秋景打卡', '秋天的校园真的好美，银杏叶铺满了整条林荫道。趁着好天气出来走走，拍了一组照片和大家分享。', 1, '["校园","摄影","秋天"]', 25, 8, 6, 156),
(3, 2, '期末复习攻略', '分享一下我的期末复习方法论：番茄工作法 + 思维导图 + 错题本。亲测有效，上学期靠这个方法GPA 3.8！', 1, '["学习","考试","经验"]', 45, 22, 15, 320),
(4, 2, '周末美食探店', '发现了学校后街一家超隐蔽的小店，他家的酸菜鱼简直绝了！量大价优，人均不到20元，学生党狂喜。', 1, '["美食","探店","推荐"]', 33, 15, 9, 210),
(5, 1, '一起来看流星雨', '今晚有英仙座流星雨！准备组个同步观影房间，大家可以一起看NASA的直播。房间号稍后发布～', 1, '["天文","直播","活动"]', 18, 7, 4, 120);

-- 收藏列表按用户分页：避免全表扫描 note_collect
ALTER TABLE note_collect ADD INDEX idx_user_create_time (user_id, create_time);

ALTER TABLE room ADD COLUMN playback_rate DOUBLE DEFAULT 1;
