package com.hong.learning;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateUserRequest {
    @NotBlank(message = "昵称不能为空或全为空白")
    @Size(max = 30, message = "昵称不能超过30个字符")
    private String nickname;

    public UpdateUserRequest() {
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
