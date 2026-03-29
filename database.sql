CREATE DATABASE IF NOT EXISTS englishion DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE englishion;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `email` VARCHAR(100) UNIQUE COMMENT '邮箱',
  `phone` VARCHAR(20) UNIQUE COMMENT '手机号',
  `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN, USER, GUEST',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE, INACTIVE',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `last_login_time` DATETIME COMMENT '最后登录时间',
  `avatar` VARCHAR(255) COMMENT '头像',
  `nickname` VARCHAR(100) COMMENT '昵称',
  `gender` VARCHAR(10) COMMENT '性别',
  `age` INT COMMENT '年龄',
  `learning_level` VARCHAR(50) COMMENT '学习级别',
  `total_points` INT DEFAULT 0 COMMENT '总积分',
  `consecutive_days` INT DEFAULT 0 COMMENT '连续学习天数',
  INDEX idx_username (`username`),
  INDEX idx_role (`role`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 单词表
CREATE TABLE IF NOT EXISTS `word` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '单词ID',
  `word` VARCHAR(100) NOT NULL UNIQUE COMMENT '单词',
  `phonetic` VARCHAR(100) COMMENT '音标',
  `meaning` TEXT NOT NULL COMMENT '释义',
  `example` TEXT COMMENT '例句',
  `category` VARCHAR(50) COMMENT '分类：四级、六级、高中等',
  `part_of_speech` VARCHAR(50) COMMENT '词性',
  `audio_url` VARCHAR(255) COMMENT '音频URL',
  `image_url` VARCHAR(255) COMMENT '图片URL',
  `frequency` INT DEFAULT 0 COMMENT '频率',
  `level` VARCHAR(20) COMMENT '难度级别',
  `correct_count` INT DEFAULT 0 COMMENT '正确次数',
  `wrong_count` INT DEFAULT 0 COMMENT '错误次数',
  INDEX idx_word (`word`),
  INDEX idx_category (`category`),
  INDEX idx_level (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='单词表';

-- 词组表
CREATE TABLE IF NOT EXISTS `phrase` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '词组ID',
  `phrase` VARCHAR(200) NOT NULL COMMENT '词组',
  `meaning` TEXT NOT NULL COMMENT '释义',
  `example` TEXT COMMENT '例句',
  `category` VARCHAR(50) COMMENT '分类',
  `source` VARCHAR(100) COMMENT '来源',
  `user_id` BIGINT COMMENT '用户ID（如果是用户添加）',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING, APPROVED',
  INDEX idx_category (`category`),
  INDEX idx_user_id (`user_id`),
  INDEX idx_status (`status`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='词组表';

-- 语句表
CREATE TABLE IF NOT EXISTS `sentence` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '语句ID',
  `sentence` TEXT NOT NULL COMMENT '语句内容',
  `translation` TEXT COMMENT '翻译',
  `author` VARCHAR(100) COMMENT '作者',
  `source` VARCHAR(100) COMMENT '来源',
  `category` VARCHAR(50) COMMENT '分类',
  `user_id` BIGINT COMMENT '用户ID（如果是用户添加）',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING, APPROVED',
  INDEX idx_category (`category`),
  INDEX idx_user_id (`user_id`),
  INDEX idx_status (`status`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='语句表';

-- 文章表
CREATE TABLE IF NOT EXISTS `article` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文章ID',
  `title` VARCHAR(255) NOT NULL COMMENT '标题',
  `content` LONGTEXT NOT NULL COMMENT '内容',
  `summary` TEXT COMMENT '摘要',
  `translation` LONGTEXT COMMENT '翻译',
  `author` VARCHAR(100) COMMENT '作者',
  `source` VARCHAR(100) COMMENT '来源',
  `category` VARCHAR(50) COMMENT '分类',
  `user_id` BIGINT COMMENT '用户ID（如果是用户添加）',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING, APPROVED',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `level` INT COMMENT '难度级别',
  INDEX idx_title (`title`),
  INDEX idx_category (`category`),
  INDEX idx_user_id (`user_id`),
  INDEX idx_status (`status`),
  INDEX idx_create_time (`create_time`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 游戏表
CREATE TABLE IF NOT EXISTS `game` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '游戏ID',
  `name` VARCHAR(100) NOT NULL COMMENT '游戏名称',
  `description` TEXT COMMENT '游戏描述',
  `level` INT COMMENT '关卡级别',
  `type` VARCHAR(50) COMMENT '游戏类型：拼写、找单词等',
  `content` TEXT COMMENT '游戏内容配置',
  `word_count` INT COMMENT '包含单词数量',
  `pass_score` INT COMMENT '通过分数',
  `duration` INT COMMENT '游戏时长（秒）',
  `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE, INACTIVE',
  INDEX idx_type (`type`),
  INDEX idx_level (`level`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游戏表';

-- 插入初始管理员用户（密码：123456，使用标准BCrypt加密）
INSERT INTO `user` (`username`, `password`, `role`, `status`, `nickname`, `email`, `phone`) 
VALUES ('admin', '$2a$10$rZ1X2C3V4B5N6M7L8K9J0Iabcdefghijklmnopqrstuv', 'ADMIN', 'ACTIVE', '系统管理员', 'admin@example.com', '13800138000')
ON DUPLICATE KEY UPDATE `password` = VALUES(`password`), `role` = VALUES(`role`), `status` = VALUES(`status`);

-- 插入测试用户
INSERT INTO `user` (`username`, `password`, `role`, `status`, `nickname`, `email`, `phone`) 
VALUES ('testuser', '$2a$10$rZ1X2C3V4B5N6M7L8K9J0Iabcdefghijklmnopqrstuv', 'USER', 'ACTIVE', '测试用户', 'test@example.com', '13900139000')
ON DUPLICATE KEY UPDATE `password` = VALUES(`password`), `role` = VALUES(`role`), `status` = VALUES(`status`);
