-- SyncSpace Database Schema
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS syncspace DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE syncspace;

-- User Table
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Username',
    `password` VARCHAR(100) NOT NULL COMMENT 'Password (BCrypt encrypted)',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT 'Avatar URL',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT 'Interest tags (JSON string)',
    `bio` VARCHAR(255) DEFAULT NULL COMMENT 'User bio',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Registration time',
    `deleted` TINYINT DEFAULT 0 COMMENT 'Soft delete flag',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User table';

-- Note Table
CREATE TABLE IF NOT EXISTS `note` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id` BIGINT NOT NULL COMMENT 'Author ID',
    `title` VARCHAR(100) NOT NULL COMMENT 'Title',
    `content` TEXT COMMENT 'Content (supports Markdown or HTML)',
    `media_urls` TEXT COMMENT 'Media URLs (JSON array)',
    `type` TINYINT DEFAULT 1 COMMENT 'Type: 1=image/text, 2=video',
    `like_count` INT DEFAULT 0 COMMENT 'Like count (redundant field)',
    `collect_count` INT DEFAULT 0 COMMENT 'Collect count (redundant field)',
    `comment_count` INT DEFAULT 0 COMMENT 'Comment count (redundant field)',
    `tags` VARCHAR(255) DEFAULT NULL COMMENT 'Tags',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `deleted` TINYINT DEFAULT 0 COMMENT 'Soft delete flag',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_tags` (`tags`),
    FULLTEXT KEY `ft_search` (`title`,`content`,`tags`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Note table';

-- Note Like Table
CREATE TABLE IF NOT EXISTS `note_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id` BIGINT NOT NULL COMMENT 'User ID',
    `note_id` BIGINT NOT NULL COMMENT 'Note ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_note` (`user_id`, `note_id`),
    KEY `idx_note_id` (`note_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Note like table';

-- Note Collect Table
CREATE TABLE IF NOT EXISTS `note_collect` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id` BIGINT NOT NULL COMMENT 'User ID',
    `note_id` BIGINT NOT NULL COMMENT 'Note ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_note` (`user_id`, `note_id`),
    KEY `idx_note_id` (`note_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Note collect table';

-- Note Comment Table
CREATE TABLE IF NOT EXISTS `note_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `note_id` BIGINT NOT NULL COMMENT 'Note ID',
    `user_id` BIGINT NOT NULL COMMENT 'User ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT 'Parent comment ID (for replies)',
    `content` VARCHAR(500) NOT NULL COMMENT 'Content',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    PRIMARY KEY (`id`),
    KEY `idx_note_id` (`note_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Note comment table';

-- Room Table
CREATE TABLE IF NOT EXISTS `room` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `room_code` VARCHAR(20) NOT NULL UNIQUE COMMENT 'Room code (short code for sharing)',
    `host_id` BIGINT NOT NULL COMMENT 'Host user ID',
    `title` VARCHAR(100) NOT NULL COMMENT 'Room title',
    `media_url` VARCHAR(255) DEFAULT NULL COMMENT 'Current media resource URL',
    `status` TINYINT DEFAULT 1 COMMENT 'Status: 1=in progress, 0=ended',
    `current_time` DOUBLE DEFAULT 0 COMMENT 'Current progress (seconds)',
    `is_playing` BOOLEAN DEFAULT FALSE COMMENT 'Is playing',
    `password` VARCHAR(50) DEFAULT NULL COMMENT 'Room password (NULL means public)',
    `max_members` INT DEFAULT 20 COMMENT 'Max members',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `deleted` TINYINT DEFAULT 0 COMMENT 'Soft delete flag',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_code` (`room_code`),
    KEY `idx_host_id` (`host_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Sync room table';

-- Room Member Table
CREATE TABLE IF NOT EXISTS `room_member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `room_id` BIGINT NOT NULL COMMENT 'Room ID',
    `user_id` BIGINT NOT NULL COMMENT 'User ID',
    `role` TINYINT DEFAULT 0 COMMENT 'Role: 1=host, 0=viewer',
    `join_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Join time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_user` (`room_id`, `user_id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Room member table';

-- Danmaku Table
CREATE TABLE IF NOT EXISTS `danmaku` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `room_id` BIGINT NOT NULL COMMENT 'Room ID',
    `user_id` BIGINT NOT NULL COMMENT 'User ID',
    `content` VARCHAR(500) NOT NULL COMMENT 'Content',
    `color` VARCHAR(20) DEFAULT '#FFFFFF' COMMENT 'Text color',
    `position` FLOAT DEFAULT 0 COMMENT 'Position (0-1 ratio)',
    `send_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Send time',
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Danmaku table';

-- Follow Table
CREATE TABLE IF NOT EXISTS `follow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `follower_id` BIGINT NOT NULL COMMENT 'Follower user ID',
    `followee_id` BIGINT NOT NULL COMMENT 'Followee user ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_followee` (`follower_id`, `followee_id`),
    KEY `idx_follower_id` (`follower_id`),
    KEY `idx_followee_id` (`followee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Follow table';

-- Notification Table
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id` BIGINT NOT NULL COMMENT 'Receiver user ID',
    `from_user_id` BIGINT NOT NULL COMMENT 'Sender user ID',
    `type` VARCHAR(20) NOT NULL COMMENT 'Notification type: LIKE, COLLECT, COMMENT, FOLLOW',
    `target_id` BIGINT DEFAULT NULL COMMENT 'Target ID (note_id, comment_id, etc.)',
    `target_type` VARCHAR(20) DEFAULT NULL COMMENT 'Target type: note, comment, user',
    `content` VARCHAR(255) DEFAULT NULL COMMENT 'Notification content',
    `is_read` BOOLEAN DEFAULT FALSE COMMENT 'Is read',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_from_user_id` (`from_user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Notification table';

-- Insert sample data
INSERT INTO `user` (`id`, `username`, `password`, `avatar`, `tags`, `bio`, `create_time`) VALUES
(1, 'demo', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'https://api.dicebear.com/7.x/avataaars/svg?seed=demo', '["电影", "音乐", "学习"]', '欢迎来到同频！', NOW()),
(2, 'alice', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'https://api.dicebear.com/7.x/avataaars/svg?seed=alice', '["电影", "摄影"]', '摄影爱好者', NOW()),
(3, 'bob', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'https://api.dicebear.com/7.x/avataaars/svg?seed=bob', '["音乐", "游戏"]', '游戏达人', NOW());

INSERT INTO `note` (`id`, `user_id`, `title`, `content`, `media_urls`, `type`, `like_count`, `collect_count`, `comment_count`, `tags`, `create_time`) VALUES
(1, 1, '第一次使用同频', '这是一个测试笔记，欢迎大家来体验！多人同步观影太棒了！', '[]', 1, 10, 5, 2, '["测试", "欢迎", "同步观影"]', NOW()),
(2, 2, '校园美景', '今天的校园真的太美了，随手一拍就是大片！阳光下的图书馆格外温馨。', '["https://picsum.photos/400/300?random=1", "https://picsum.photos/400/300?random=2"]', 1, 25, 12, 5, '["摄影", "校园", "风景"]', NOW()),
(3, 3, '周末一起看电影', '有人想一起同步看《盗梦空间》吗？评论区见！我们可以一边看一边聊。', '[]', 1, 18, 8, 10, '["电影", "同步观影", "盗梦空间"]', NOW()),
(4, 1, '学习打卡Day1', '今天开始学习Java并发编程，加油！','["https://picsum.photos/400/300?random=3"]', 1, 42, 15, 8, '["学习", "Java", "打卡"]', NOW()),
(5, 2, '美食探店', '发现一家超赞的咖啡店，强烈推荐他们的拿铁！环境也很适合拍照。', '["https://picsum.photos/400/300?random=4", "https://picsum.photos/400/300?random=5"]', 1, 56, 23, 12, '["美食", "探店", "咖啡"]', NOW());

INSERT INTO `room` (`id`, `room_code`, `host_id`, `title`, `media_url`, `status`, `current_time`, `is_playing`, `create_time`) VALUES
(1, '123456', 1, '周末电影之夜', 'https://www.w3schools.com/html/mov_bbb.mp4', 1, 0, false, NOW()),
(2, '654321', 2, '音乐分享会', 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3', 1, 0, false, NOW());
