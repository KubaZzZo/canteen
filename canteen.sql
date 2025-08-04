/*
 Navicat Premium Dump SQL

 Source Server         : 23ruanjian11
 Source Server Type    : MySQL
 Source Server Version : 80041 (8.0.41)
 Source Host           : localhost:3306
 Source Schema         : canteen

 Target Server Type    : MySQL
 Target Server Version : 80041 (8.0.41)
 File Encoding         : 65001

 Date: 04/08/2025 14:25:09
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for comment_like
-- ----------------------------
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `comment_id` bigint NOT NULL COMMENT '评论ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_comment_user`(`comment_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_comment_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `post_comment` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment_like
-- ----------------------------

-- ----------------------------
-- Table structure for post
-- ----------------------------
DROP TABLE IF EXISTS `post`;
CREATE TABLE `post`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '帖子标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '帖子内容',
  `images` json NULL COMMENT '帖子图片（JSON格式）',
  `tags` json NULL COMMENT '帖子标签（JSON格式）',
  `likes` int NULL DEFAULT 0 COMMENT '点赞数',
  `collect` int NULL DEFAULT 0 COMMENT '收藏数',
  `comments` int NULL DEFAULT 0 COMMENT '评论数',
  `pinned` int NULL DEFAULT 0 COMMENT '是否置顶：0=否，1=是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_pinned`(`pinned` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_likes`(`likes` ASC) USING BTREE,
  INDEX `idx_title`(`title` ASC) USING BTREE,
  CONSTRAINT `fk_post_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post
-- ----------------------------
INSERT INTO `post` VALUES (1, 3, '第一食堂新菜品推荐', '今天在第一食堂发现了新的菜品，味道很不错，推荐给大家！特别是那个红烧肉，肥而不腻，入口即化。', NULL, '[\"美食推荐\", \"第一食堂\", \"红烧肉\"]', 15, 8, 5, 0, '2025-08-02 18:43:32', '2025-08-02 18:43:32', 0);
INSERT INTO `post` VALUES (2, 4, '食堂排队攻略', '分享一些避开食堂高峰期的小技巧，让大家吃饭更方便。建议错峰就餐，11:30-12:00和17:30-18:00是高峰期。', NULL, '[\"攻略\", \"生活技巧\", \"排队\"]', 23, 12, 8, 0, '2025-08-02 18:43:32', '2025-08-02 18:43:32', 0);
INSERT INTO `post` VALUES (3, 3, '清真食堂拉面测评', '今天去清真食堂尝试了他们的拉面，汤底浓郁，面条劲道，配料丰富，值得推荐！', NULL, '[\"美食测评\", \"清真食堂\", \"拉面\"]', 18, 6, 3, 0, '2025-08-02 18:43:32', '2025-08-02 18:43:32', 0);

-- ----------------------------
-- Table structure for post_collect
-- ----------------------------
DROP TABLE IF EXISTS `post_collect`;
CREATE TABLE `post_collect`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_user`(`post_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_post_collect_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_post_collect_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post_collect
-- ----------------------------

-- ----------------------------
-- Table structure for post_comment
-- ----------------------------
DROP TABLE IF EXISTS `post_comment`;
CREATE TABLE `post_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `likes` int NULL DEFAULT 0 COMMENT '点赞数',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父评论ID（回复评论时使用）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_post_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `post_comment` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_post_comment_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_post_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post_comment
-- ----------------------------
INSERT INTO `post_comment` VALUES (1, 1, 4, '我也去尝过了，确实很好吃！', 3, NULL, '2025-08-02 18:43:37', '2025-08-02 18:43:37', 0);
INSERT INTO `post_comment` VALUES (2, 1, 3, '下次一起去吃吧', 1, NULL, '2025-08-02 18:43:37', '2025-08-02 18:43:37', 0);
INSERT INTO `post_comment` VALUES (3, 2, 3, '这个攻略很实用，谢谢分享', 5, NULL, '2025-08-02 18:43:37', '2025-08-02 18:43:37', 0);
INSERT INTO `post_comment` VALUES (4, 2, 4, '我一般都是12:30去，人少很多', 2, NULL, '2025-08-02 18:43:37', '2025-08-02 18:43:37', 0);

-- ----------------------------
-- Table structure for post_like
-- ----------------------------
DROP TABLE IF EXISTS `post_like`;
CREATE TABLE `post_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_user`(`post_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_post_like_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_post_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post_like
-- ----------------------------

-- ----------------------------
-- Table structure for post_report
-- ----------------------------
DROP TABLE IF EXISTS `post_report`;
CREATE TABLE `post_report`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '举报用户ID',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '举报原因',
  `status` int NULL DEFAULT 0 COMMENT '举报状态：0=待处理，1=已处理，2=已忽略',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_post_report_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_post_report_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子举报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post_report
-- ----------------------------

-- ----------------------------
-- Table structure for store
-- ----------------------------
DROP TABLE IF EXISTS `store`;
CREATE TABLE `store`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '店铺名称',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '店铺位置',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '店铺logo',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '店铺描述',
  `tags` json NULL COMMENT '店铺标签（JSON格式）',
  `score` decimal(3, 2) NULL DEFAULT 0.00 COMMENT '店铺评分',
  `score_count` int NULL DEFAULT 0 COMMENT '评分人数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_score`(`score` ASC) USING BTREE,
  INDEX `idx_name`(`name` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '店铺表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of store
-- ----------------------------
INSERT INTO `store` VALUES (1, '第一食堂', '校园东区', 'https://example.com/logo/store1.jpg', '提供各种美味的中式菜品，价格实惠，口味正宗', '[\"中餐\", \"实惠\", \"快餐\"]', 4.50, 120, '2025-08-02 18:43:27', '2025-08-02 18:43:27', 0);
INSERT INTO `store` VALUES (2, '第二食堂', '校园西区', 'https://example.com/logo/store2.jpg', '西式快餐和饮品，环境优雅，适合聚餐', '[\"西餐\", \"汉堡\", \"饮品\"]', 4.20, 89, '2025-08-02 18:43:27', '2025-08-02 18:43:27', 0);
INSERT INTO `store` VALUES (3, '清真食堂', '校园南区', 'https://example.com/logo/store3.jpg', '清真菜品，口味正宗，牛羊肉新鲜', '[\"清真\", \"面食\", \"牛羊肉\"]', 4.70, 156, '2025-08-02 18:43:27', '2025-08-02 18:43:27', 0);
INSERT INTO `store` VALUES (4, '教工食堂', '校园北区', 'https://example.com/logo/store4.jpg', '教工专用食堂，菜品精致，环境安静', '[\"教工\", \"精致\", \"安静\"]', 4.30, 67, '2025-08-02 18:43:27', '2025-08-02 18:43:27', 0);

-- ----------------------------
-- Table structure for store_comment
-- ----------------------------
DROP TABLE IF EXISTS `store_comment`;
CREATE TABLE `store_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_id` bigint NOT NULL COMMENT '店铺ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `likes` int NULL DEFAULT 0 COMMENT '点赞数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_store_id`(`store_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_store_comment_store` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_store_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '店铺评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of store_comment
-- ----------------------------
INSERT INTO `store_comment` VALUES (1, 1, 3, '第一食堂的菜品很丰富，价格也合理', 4, '2025-08-02 18:43:41', '2025-08-02 18:43:41', 0);
INSERT INTO `store_comment` VALUES (2, 1, 4, '环境不错，就是高峰期人太多', 2, '2025-08-02 18:43:41', '2025-08-02 18:43:41', 0);
INSERT INTO `store_comment` VALUES (3, 2, 3, '西式快餐味道不错，就是价格稍贵', 3, '2025-08-02 18:43:41', '2025-08-02 18:43:41', 0);
INSERT INTO `store_comment` VALUES (4, 3, 4, '清真食堂的拉面真的很好吃！', 6, '2025-08-02 18:43:41', '2025-08-02 18:43:41', 0);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户头像',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '密码',
  `openid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '微信openid',
  `session_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '微信session_key',
  `student_number` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学号',
  `role` int NULL DEFAULT 0 COMMENT '用户角色：0=普通用户，1=管理员，2=超级管理员',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NULL DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_openid`(`openid` ASC) USING BTREE,
  UNIQUE INDEX `uk_student_number`(`student_number` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, '系统管理员', 'https://example.com/avatar/admin.jpg', NULL, NULL, 'admin_openid_123', NULL, NULL, 2, '2025-08-02 18:43:22', '2025-08-02 18:43:22', 0);
INSERT INTO `user` VALUES (2, '普通管理员', 'https://example.com/avatar/manager.jpg', NULL, NULL, 'manager_openid_456', NULL, NULL, 1, '2025-08-02 18:43:22', '2025-08-02 18:43:22', 0);
INSERT INTO `user` VALUES (3, '测试用户1', 'https://example.com/avatar/user1.jpg', NULL, NULL, 'user_openid_789', NULL, NULL, 0, '2025-08-02 18:43:22', '2025-08-02 18:43:22', 0);
INSERT INTO `user` VALUES (4, '测试用户2', 'https://example.com/avatar/user2.jpg', NULL, NULL, 'user_openid_101', NULL, NULL, 0, '2025-08-02 18:43:22', '2025-08-02 18:43:22', 0);
INSERT INTO `user` VALUES (5, '测试用户', 'https://example.com/avatar.jpg', NULL, NULL, 'test_openid_1754137875263', NULL, 'TEST001', 0, '2025-08-02 20:31:15', '2025-08-02 20:31:15', 0);
INSERT INTO `user` VALUES (7, '测试用户', 'https://example.com/avatar.jpg', NULL, NULL, 'test_openid_1754138422858', NULL, 'TEST1754138422858', 0, '2025-08-02 20:40:23', '2025-08-02 20:40:23', 0);
INSERT INTO `user` VALUES (8, '测试用户', 'https://example.com/avatar.jpg', NULL, NULL, 'test_openid_1754138471713', NULL, 'TEST1754138471713', 0, '2025-08-02 20:41:12', '2025-08-02 20:41:12', 0);

-- ----------------------------
-- View structure for v_hot_posts
-- ----------------------------
DROP VIEW IF EXISTS `v_hot_posts`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_hot_posts` AS select `p`.`id` AS `id`,`p`.`title` AS `title`,`p`.`content` AS `content`,`p`.`likes` AS `likes`,`p`.`collect` AS `collect`,`p`.`comments` AS `comments`,`p`.`create_time` AS `create_time`,`u`.`name` AS `author_name`,`u`.`avatar` AS `author_avatar` from (`post` `p` join `user` `u` on((`p`.`user_id` = `u`.`id`))) where (`p`.`deleted` = 0) order by `p`.`likes` desc,`p`.`comments` desc,`p`.`create_time` desc;

-- ----------------------------
-- View structure for v_hot_stores
-- ----------------------------
DROP VIEW IF EXISTS `v_hot_stores`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_hot_stores` AS select `s`.`id` AS `id`,`s`.`name` AS `name`,`s`.`location` AS `location`,`s`.`logo` AS `logo`,`s`.`score` AS `score`,`s`.`score_count` AS `score_count`,count(`sc`.`id`) AS `comment_count` from (`store` `s` left join `store_comment` `sc` on(((`s`.`id` = `sc`.`store_id`) and (`sc`.`deleted` = 0)))) where (`s`.`deleted` = 0) group by `s`.`id` order by `s`.`score` desc,`comment_count` desc;

-- ----------------------------
-- Procedure structure for UpdatePostStats
-- ----------------------------
DROP PROCEDURE IF EXISTS `UpdatePostStats`;
delimiter ;;
CREATE PROCEDURE `UpdatePostStats`(IN post_id BIGINT)
BEGIN
    DECLARE like_count INT DEFAULT 0;
    DECLARE collect_count INT DEFAULT 0;
    DECLARE comment_count INT DEFAULT 0;
    
    -- 统计点赞数
    SELECT COUNT(*) INTO like_count FROM `post_like` WHERE post_id = post_id AND deleted = 0;
    
    -- 统计收藏数
    SELECT COUNT(*) INTO collect_count FROM `post_collect` WHERE post_id = post_id AND deleted = 0;
    
    -- 统计评论数
    SELECT COUNT(*) INTO comment_count FROM `post_comment` WHERE post_id = post_id AND deleted = 0;
    
    -- 更新帖子表
    UPDATE `post` SET 
        likes = like_count,
        collect = collect_count,
        comments = comment_count,
        update_time = NOW()
    WHERE id = post_id;
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table post
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_post_insert_file_check`;
delimiter ;;
CREATE TRIGGER `tr_post_insert_file_check` AFTER INSERT ON `post` FOR EACH ROW BEGIN
    -- 这里可以添加文件目录检查逻辑
    -- 由于MySQL无法直接操作文件系统，这里只是示例
    -- 实际的文件目录创建应该在应用层处理
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table post_collect
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_post_collect_insert`;
delimiter ;;
CREATE TRIGGER `tr_post_collect_insert` AFTER INSERT ON `post_collect` FOR EACH ROW BEGIN
    CALL UpdatePostStats(NEW.post_id);
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table post_collect
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_post_collect_delete`;
delimiter ;;
CREATE TRIGGER `tr_post_collect_delete` AFTER UPDATE ON `post_collect` FOR EACH ROW BEGIN
    IF NEW.deleted = 1 AND OLD.deleted = 0 THEN
        CALL UpdatePostStats(NEW.post_id);
    END IF;
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table post_comment
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_post_comment_insert`;
delimiter ;;
CREATE TRIGGER `tr_post_comment_insert` AFTER INSERT ON `post_comment` FOR EACH ROW BEGIN
    CALL UpdatePostStats(NEW.post_id);
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table post_comment
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_post_comment_delete`;
delimiter ;;
CREATE TRIGGER `tr_post_comment_delete` AFTER UPDATE ON `post_comment` FOR EACH ROW BEGIN
    IF NEW.deleted = 1 AND OLD.deleted = 0 THEN
        CALL UpdatePostStats(NEW.post_id);
    END IF;
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table post_like
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_post_like_insert`;
delimiter ;;
CREATE TRIGGER `tr_post_like_insert` AFTER INSERT ON `post_like` FOR EACH ROW BEGIN
    CALL UpdatePostStats(NEW.post_id);
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table post_like
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_post_like_delete`;
delimiter ;;
CREATE TRIGGER `tr_post_like_delete` AFTER UPDATE ON `post_like` FOR EACH ROW BEGIN
    IF NEW.deleted = 1 AND OLD.deleted = 0 THEN
        CALL UpdatePostStats(NEW.post_id);
    END IF;
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;
