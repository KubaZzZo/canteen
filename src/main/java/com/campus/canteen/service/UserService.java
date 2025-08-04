package com.campus.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.PostComment;
import com.campus.canteen.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 微信登录
     */
    String wechatLogin(String code);

    /**
     * 绑定学号
     */
    boolean bindStudentNumber(Long userId, String studentNumber);

    /**
     * 根据openid查找用户
     */
    User findByOpenid(String openid);

    /**
     * 创建或更新用户
     */
    Long createOrUpdateUser(User user);

    /**
     * 检查学号是否已存在
     */
    boolean isStudentNumberExists(String studentNumber);

    /**
     * 更新用户信息
     */
    boolean updateUserInfo(Long userId, String name, String avatar);

    /**
     * 获取用户发布的帖子
     */
    IPage<Post> getUserPosts(Long userId, int page, int size);

    /**
     * 获取用户发布的评论
     */
    IPage<PostComment> getUserComments(Long userId, int page, int size);

    /**
     * 获取用户点赞的帖子
     */
    IPage<Post> getUserLikedPosts(Long userId, int page, int size);

    /**
     * 获取用户收藏的帖子
     */
    IPage<Post> getUserCollectedPosts(Long userId, int page, int size);
}
