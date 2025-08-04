package com.campus.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.canteen.entity.*;
import com.campus.canteen.mapper.*;
import com.campus.canteen.service.UserService;
import com.campus.canteen.utils.JwtUtils;
import com.campus.canteen.utils.CacheUtils;
import com.campus.canteen.utils.WeChatUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private WeChatUtils weChatUtils;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private CacheUtils cacheUtils;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostCommentMapper postCommentMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostCollectMapper postCollectMapper;

    @Override
    @Transactional
    public String wechatLogin(String code) {
        // 调用微信API获取openid和session_key
        WeChatUtils.WeChatLoginResult loginResult = weChatUtils.login(code);
        if (loginResult == null) {
            return null;
        }

        String openid = loginResult.getOpenid();
        String sessionKey = loginResult.getSessionKey();

        // 查找用户
        User user = findByOpenid(openid);
        if (user == null) {
            // 创建新用户
            user = new User();
            user.setOpenid(openid);
            user.setSessionKey(sessionKey);
            user.setRole(0); // 默认普通用户
            save(user);
        } else {
            // 更新session_key
            user.setSessionKey(sessionKey);
            updateById(user);
        }

        // 生成JWT Token
        String token = jwtUtils.generateToken(user.getId(), user.getName());

        // 将用户信息缓存到Redis
        String userKey = "user:token:" + token;
        cacheUtils.set(userKey, user, 7, TimeUnit.DAYS);

        return token;
    }

    @Override
    public boolean bindStudentNumber(Long userId, String studentNumber) {
        // 检查学号是否已存在
        if (isStudentNumberExists(studentNumber)) {
            return false;
        }

        User user = getById(userId);
        if (user != null) {
            user.setStudentNumber(studentNumber);
            return updateById(user);
        }
        return false;
    }

    @Override
    public User findByOpenid(String openid) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        return getOne(wrapper);
    }

    @Override
    @Transactional
    public Long createOrUpdateUser(User user) {
        // 如果用户有ID，说明是更新操作
        if (user.getId() != null) {
            updateById(user);
            return user.getId();
        }
        
        // 根据openid查找是否已存在用户
        User existingUser = findByOpenid(user.getOpenid());
        if (existingUser != null) {
            // 更新现有用户信息
            existingUser.setName(user.getName());
            existingUser.setAvatar(user.getAvatar());
            existingUser.setStudentNumber(user.getStudentNumber());
            existingUser.setRole(user.getRole());
            updateById(existingUser);
            return existingUser.getId();
        } else {
            // 创建新用户，如果学号重复则生成新的学号
            try {
                save(user);
                return user.getId();
            } catch (Exception e) {
                // 如果学号重复，生成新的学号重试
                if (e.getMessage().contains("Duplicate entry") && e.getMessage().contains("uk_student_number")) {
                    user.setStudentNumber("TEST" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000));
                    save(user);
                    return user.getId();
                }
                throw e;
            }
        }
    }

    @Override
    public boolean isStudentNumberExists(String studentNumber) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentNumber, studentNumber);
        return count(wrapper) > 0;
    }

    @Override
    public boolean updateUserInfo(Long userId, String name, String avatar) {
        User user = getById(userId);
        if (user != null) {
            user.setName(name);
            user.setAvatar(avatar);
            return updateById(user);
        }
        return false;
    }

    @Override
    public IPage<Post> getUserPosts(Long userId, int page, int size) {
        Page<Post> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getUserId, userId)
                .orderByDesc(Post::getCreateTime);
        return postMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public IPage<PostComment> getUserComments(Long userId, int page, int size) {
        Page<PostComment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PostComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostComment::getUserId, userId)
                .orderByDesc(PostComment::getCreateTime);
        return postCommentMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public IPage<Post> getUserLikedPosts(Long userId, int page, int size) {
        // 先查询用户点赞的帖子ID列表
        LambdaQueryWrapper<PostLike> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(PostLike::getUserId, userId);
        List<PostLike> likes = postLikeMapper.selectList(likeWrapper);
        
        if (likes.isEmpty()) {
            return new Page<>(page, size);
        }

        List<Long> postIds = likes.stream()
                .map(PostLike::getPostId)
                .collect(Collectors.toList());

        // 分页查询帖子
        Page<Post> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Post::getId, postIds)
                .orderByDesc(Post::getCreateTime);
        return postMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public IPage<Post> getUserCollectedPosts(Long userId, int page, int size) {
        // 先查询用户收藏的帖子ID列表
        LambdaQueryWrapper<PostCollect> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(PostCollect::getUserId, userId);
        List<PostCollect> collects = postCollectMapper.selectList(collectWrapper);
        
        if (collects.isEmpty()) {
            return new Page<>(page, size);
        }

        List<Long> postIds = collects.stream()
                .map(PostCollect::getPostId)
                .collect(Collectors.toList());

        // 分页查询帖子
        Page<Post> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Post::getId, postIds)
                .orderByDesc(Post::getCreateTime);
        return postMapper.selectPage(pageParam, wrapper);
    }
}
