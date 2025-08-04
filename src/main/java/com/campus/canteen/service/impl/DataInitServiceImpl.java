package com.campus.canteen.service.impl;

import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.Store;
import com.campus.canteen.entity.User;
import com.campus.canteen.mapper.PostMapper;
import com.campus.canteen.mapper.StoreMapper;
import com.campus.canteen.mapper.UserMapper;
import com.campus.canteen.service.DataInitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 数据初始化服务实现类
 */
@Slf4j
@Service
public class DataInitServiceImpl implements DataInitService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StoreMapper storeMapper;

    @Autowired
    private PostMapper postMapper;

    @Override
    @Transactional
    public void initTestData() {
        log.info("开始初始化测试数据...");
        
        initAdminUser();
        initStoreData();
        initSamplePosts();
        
        log.info("测试数据初始化完成！");
    }

    @Override
    @Transactional
    public void initAdminUser() {
        log.info("初始化管理员账户...");
        
        // 检查是否已存在管理员
        User existingAdmin = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getRole, 2)
                .last("LIMIT 1")
        );
        
        if (existingAdmin == null) {
            User admin = new User();
            admin.setName("系统管理员");
            admin.setAvatar("https://example.com/avatar/admin.jpg");
            admin.setOpenid("admin_openid_123");
            admin.setRole(2); // 超级管理员
            admin.setStudentNumber("ADMIN001");
            
            userMapper.insert(admin);
            log.info("创建超级管理员账户成功");
        } else {
            log.info("管理员账户已存在，跳过创建");
        }
    }

    @Override
    @Transactional
    public void initStoreData() {
        log.info("初始化店铺数据...");
        
        // 检查是否已有店铺数据
        long storeCount = storeMapper.selectCount(null);
        if (storeCount > 0) {
            log.info("店铺数据已存在，跳过初始化");
            return;
        }

        List<Store> stores = Arrays.asList(
            createStore("第一食堂", "校园东区", "https://example.com/logo/store1.jpg", 
                "提供各种美味的中式菜品，价格实惠，口味正宗", 
                Arrays.asList("中餐", "实惠", "快餐"), new BigDecimal("4.5"), 120),
            createStore("第二食堂", "校园西区", "https://example.com/logo/store2.jpg", 
                "西式快餐和饮品，环境优雅，适合聚餐", 
                Arrays.asList("西餐", "汉堡", "饮品"), new BigDecimal("4.2"), 89),
            createStore("清真食堂", "校园南区", "https://example.com/logo/store3.jpg", 
                "清真菜品，口味正宗，牛羊肉新鲜", 
                Arrays.asList("清真", "面食", "牛羊肉"), new BigDecimal("4.7"), 156),
            createStore("教工食堂", "校园北区", "https://example.com/logo/store4.jpg", 
                "教工专用食堂，菜品精致，环境安静", 
                Arrays.asList("教工", "精致", "安静"), new BigDecimal("4.3"), 67)
        );

        for (Store store : stores) {
            storeMapper.insert(store);
        }
        
        log.info("店铺数据初始化完成，共创建{}个店铺", stores.size());
    }

    @Override
    @Transactional
    public void initSamplePosts() {
        log.info("初始化示例帖子...");
        
        // 检查是否已有帖子数据
        long postCount = postMapper.selectCount(null);
        if (postCount > 0) {
            log.info("帖子数据已存在，跳过初始化");
            return;
        }

        // 获取管理员用户ID
        User admin = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getRole, 2)
                .last("LIMIT 1")
        );

        if (admin == null) {
            log.warn("未找到管理员账户，无法创建示例帖子");
            return;
        }

        List<Post> posts = Arrays.asList(
            createPost(admin.getId(), "第一食堂新菜品推荐", 
                "今天在第一食堂发现了新的菜品，味道很不错，推荐给大家！特别是那个红烧肉，肥而不腻，入口即化。", 
                Arrays.asList("美食推荐", "第一食堂", "红烧肉"), 15, 8, 5),
            createPost(admin.getId(), "食堂排队攻略", 
                "分享一些避开食堂高峰期的小技巧，让大家吃饭更方便。建议错峰就餐，11:30-12:00和17:30-18:00是高峰期。", 
                Arrays.asList("攻略", "生活技巧", "排队"), 23, 12, 8),
            createPost(admin.getId(), "清真食堂拉面测评", 
                "今天去清真食堂尝试了他们的拉面，汤底浓郁，面条劲道，配料丰富，值得推荐！", 
                Arrays.asList("美食测评", "清真食堂", "拉面"), 18, 6, 3)
        );

        for (Post post : posts) {
            postMapper.insert(post);
        }
        
        log.info("示例帖子初始化完成，共创建{}个帖子", posts.size());
    }

    @Override
    @Transactional
    public void clearTestData() {
        log.info("清理测试数据...");
        
        // 清理帖子数据
        postMapper.delete(null);
        
        // 清理店铺数据
        storeMapper.delete(null);
        
        // 清理普通用户数据（保留管理员）
        userMapper.delete(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getRole, 0)
        );
        
        log.info("测试数据清理完成");
    }

    private Store createStore(String name, String location, String logo, String description, 
                            List<String> tags, BigDecimal score, int scoreCount) {
        Store store = new Store();
        store.setName(name);
        store.setLocation(location);
        store.setLogo(logo);
        store.setDescription(description);
        store.setTags(com.alibaba.fastjson.JSON.toJSONString(tags));
        store.setScore(score);
        store.setScoreCount(scoreCount);
        return store;
    }

    private Post createPost(Long userId, String title, String content, 
                          List<String> tags, int likes, int collect, int comments) {
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(title);
        post.setContent(content);
        post.setTags(com.alibaba.fastjson.JSON.toJSONString(tags));
        post.setLikes(likes);
        post.setCollect(collect);
        post.setComments(comments);
        post.setPinned(0);
        return post;
    }
} 