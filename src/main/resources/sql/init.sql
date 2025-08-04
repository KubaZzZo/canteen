-- 校园食堂微信小程序数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `canteen` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `canteen`;

-- 用户表
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) DEFAULT NULL COMMENT '用户昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '用户头像',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `password` varchar(100) DEFAULT NULL COMMENT '密码',
  `openid` varchar(100) DEFAULT NULL COMMENT '微信openid',
  `session_key` varchar(100) DEFAULT NULL COMMENT '微信session_key',
  `student_number` varchar(30) DEFAULT NULL COMMENT '学号',
  `role` int(11) DEFAULT 0 COMMENT '用户角色：0=普通用户，1=管理员，2=超级管理员',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`),
  UNIQUE KEY `uk_student_number` (`student_number`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 店铺表
CREATE TABLE `store` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '店铺名称',
  `location` varchar(200) DEFAULT NULL COMMENT '店铺位置',
  `logo` varchar(255) DEFAULT NULL COMMENT '店铺logo',
  `description` text COMMENT '店铺描述',
  `tags` json DEFAULT NULL COMMENT '店铺标签（JSON格式）',
  `score` decimal(3,2) DEFAULT 0.00 COMMENT '店铺评分',
  `score_count` int(11) DEFAULT 0 COMMENT '评分人数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  KEY `idx_score` (`score`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺表';

-- 店铺评论表
CREATE TABLE `store_comment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_id` bigint(20) NOT NULL COMMENT '店铺ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `content` text NOT NULL COMMENT '评论内容',
  `likes` int(11) DEFAULT 0 COMMENT '点赞数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  KEY `idx_store_id` (`store_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺评论表';

-- 帖子表
CREATE TABLE `post` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `title` varchar(200) NOT NULL COMMENT '帖子标题',
  `content` text NOT NULL COMMENT '帖子内容',
  `images` json DEFAULT NULL COMMENT '帖子图片（JSON格式）',
  `tags` json DEFAULT NULL COMMENT '帖子标签（JSON格式）',
  `likes` int(11) DEFAULT 0 COMMENT '点赞数',
  `collect` int(11) DEFAULT 0 COMMENT '收藏数',
  `comments` int(11) DEFAULT 0 COMMENT '评论数',
  `pinned` int(11) DEFAULT 0 COMMENT '是否置顶：0=否，1=是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_pinned` (`pinned`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_likes` (`likes`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- 帖子评论表
CREATE TABLE `post_comment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint(20) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `content` text NOT NULL COMMENT '评论内容',
  `likes` int(11) DEFAULT 0 COMMENT '点赞数',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父评论ID（回复评论时使用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子评论表';

-- 帖子点赞表
CREATE TABLE `post_like` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint(20) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

-- 帖子收藏表
CREATE TABLE `post_collect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint(20) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子收藏表';

-- 帖子举报表
CREATE TABLE `post_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint(20) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(20) NOT NULL COMMENT '举报用户ID',
  `reason` varchar(500) NOT NULL COMMENT '举报原因',
  `status` int(11) DEFAULT 0 COMMENT '举报状态：0=待处理，1=已处理，2=已忽略',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子举报表';

-- 插入测试数据

-- 插入管理员用户
INSERT INTO `user` (`name`, `avatar`, `openid`, `role`) VALUES 
('系统管理员', 'https://example.com/avatar/admin.jpg', 'admin_openid_123', 2),
('普通管理员', 'https://example.com/avatar/manager.jpg', 'manager_openid_456', 1);

-- 插入店铺数据
INSERT INTO `store` (`name`, `location`, `logo`, `description`, `tags`, `score`, `score_count`) VALUES 
('第一食堂', '校园东区', 'https://example.com/logo/store1.jpg', '提供各种美味的中式菜品', '["中餐", "实惠", "快餐"]', 4.5, 120),
('第二食堂', '校园西区', 'https://example.com/logo/store2.jpg', '西式快餐和饮品', '["西餐", "汉堡", "饮品"]', 4.2, 89),
('清真食堂', '校园南区', 'https://example.com/logo/store3.jpg', '清真菜品，口味正宗', '["清真", "面食", "牛羊肉"]', 4.7, 156);

-- 插入示例帖子
INSERT INTO `post` (`user_id`, `title`, `content`, `tags`, `likes`, `collect`, `comments`) VALUES 
(1, '第一食堂新菜品推荐', '今天在第一食堂发现了新的菜品，味道很不错，推荐给大家！', '["美食推荐", "第一食堂"]', 15, 8, 5),
(2, '食堂排队攻略', '分享一些避开食堂高峰期的小技巧，让大家吃饭更方便。', '["攻略", "生活技巧"]', 23, 12, 8);
