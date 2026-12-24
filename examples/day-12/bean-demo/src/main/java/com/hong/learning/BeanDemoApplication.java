package com.hong.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class BeanDemoApplication {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext context =
                SpringApplication.run(BeanDemoApplication.class, args)) {
            UserService first = context.getBean(UserService.class);
            UserService second = context.getBean(UserService.class);

            System.out.println("昵称：" + first.getNickname());
            System.out.println("两次获取是否为同一对象：" + (first == second));

            WelcomeService welcomeService = context.getBean(WelcomeService.class);
            System.out.println(welcomeService.welcome());
        }
    }
}
