-- 校园食堂微信小程序数据库更新脚本
-- 添加评论点赞表

USE `canteen`;

-- 评论点赞表
CREATE TABLE `comment_like` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `comment_id` bigint(20) NOT NULL COMMENT '评论ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除标志：0=未删除，1=已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_comment_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `post_comment` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

-- 创建文件上传目录的触发器（可选）
-- 这个触发器会在插入帖子时自动创建对应的文件目录
DELIMITER //
CREATE TRIGGER `tr_post_insert_file_check` 
AFTER INSERT ON `post`
FOR EACH ROW
BEGIN
    -- 这里可以添加文件目录检查逻辑
    -- 由于MySQL无法直接操作文件系统，这里只是示例
    -- 实际的文件目录创建应该在应用层处理
END //
DELIMITER ;

-- 更新完成提示
SELECT '数据库更新完成！' as message;
SELECT '新增内容：' as info;
SELECT '- 评论点赞表 (comment_like)' as new_table;
SELECT '- 外键约束' as constraints; 