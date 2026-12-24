package com.hong.learning;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AppConfig {
    @Bean
    @Primary
    public UserService userService() {
        return new UserService("hong");
    }

    @Bean
    public UserService guestUserService() {
        return new UserService("游客");
    }
}
