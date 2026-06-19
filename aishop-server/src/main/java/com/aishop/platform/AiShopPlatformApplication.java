package com.aishop.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 商品中台 SaaS 系统启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.aishop.platform")
@MapperScan(basePackages = {
        "com.aishop.platform.system.mapper",
        "com.aishop.platform.product.mapper",
        "com.aishop.platform.inventory.mapper",
        "com.aishop.platform.order.mapper",
        "com.aishop.platform.shop.mapper"
})
@EnableScheduling
public class AiShopPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiShopPlatformApplication.class, args);
        System.out.println("============================================");
        System.out.println("   ai-shop-platform 启动成功！");
        System.out.println("   文档地址: http://localhost:8080/doc.html");
        System.out.println("============================================");
    }
}
