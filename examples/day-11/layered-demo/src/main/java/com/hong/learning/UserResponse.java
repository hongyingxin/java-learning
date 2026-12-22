package com.hong.learning;

public class UserResponse {
    private final Long id;
    private final String nickname;

    public UserResponse(Long id, String nickname) {
        this.id = id;
        this.nickname = nickname;
    }

    public Long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }
}
