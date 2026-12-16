package com.hong.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication 注解 让这个类成为 SpringBoot 的启动配置类，开启自动配置和组件扫描
@SpringBootApplication
public class BootDemoApplication {
    // main 程序入口
    public static void main(String[] args) {
      // 启动应用 
        SpringApplication.run(BootDemoApplication.class, args);
    }
}
