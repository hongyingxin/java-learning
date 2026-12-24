package com.hong.learning;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class WelcomeService {
    private final UserService userService;

    public WelcomeService(@Qualifier("guestUserService") UserService userService) {
        this.userService = userService;
    }

    public String welcome() {
        return "欢迎，" + userService.getNickname();
    }
}
