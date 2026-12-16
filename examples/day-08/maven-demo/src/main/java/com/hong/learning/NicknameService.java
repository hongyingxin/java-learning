package com.hong.learning;

import org.apache.commons.lang3.StringUtils;

public class NicknameService {
    public String displayName(String nickname) {
        if (StringUtils.isBlank(nickname)) {
            return "游客";
        }
        return nickname.strip();
    }
}
