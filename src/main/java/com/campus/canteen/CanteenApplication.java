package com.campus.canteen;

import com.campus.canteen.service.CacheService;
import com.campus.canteen.service.DataInitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 校园食堂微信小程序后端应用启动类
 */
@SpringBootApplication
@EnableTransactionManagement
public class CanteenApplication implements CommandLineRunner {

    @Autowired
    private CacheService cacheService;

    @Autowired
    private DataInitService dataInitService;

    public static void main(String[] args) {
        SpringApplication.run(CanteenApplication.class, args);
        System.out.println("校园食堂微信小程序后端服务启动成功！");
        System.out.println("接口文档地址：http://localhost:8080/api/doc.html");
        System.out.println("监控端点：http://localhost:8080/api/actuator");
    }

    @Override
    public void run(String... args) throws Exception {
        // 启动后预热缓存
        cacheService.warmUpCache();
        
        // 开发环境下自动初始化测试数据
        dataInitService.initTestData();
    }
}
