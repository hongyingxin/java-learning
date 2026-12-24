package com.hong.learning;

public class UserService {
    private final String nickname;

    public UserService(String nickname) {
        this.nickname = nickname;
    }

    public String getNickname() {
        return nickname;
    }
}
