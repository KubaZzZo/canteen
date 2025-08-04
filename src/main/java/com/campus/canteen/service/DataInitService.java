package com.campus.canteen.service;

/**
 * 数据初始化服务接口
 */
public interface DataInitService {

    /**
     * 初始化测试数据
     */
    void initTestData();

    /**
     * 初始化管理员账户
     */
    void initAdminUser();

    /**
     * 初始化店铺数据
     */
    void initStoreData();

    /**
     * 初始化示例帖子
     */
    void initSamplePosts();

    /**
     * 清理测试数据
     */
    void clearTestData();
} 