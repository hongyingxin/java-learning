package com.hong.learning;

import org.apache.commons.lang3.StringUtils;

public class DependencyDemo {
    public static void main(String[] args) {
        String nickname = null;
        System.out.println("null 是空白：" + StringUtils.isBlank(nickname));
        System.out.println("hong 是空白：" + StringUtils.isBlank("hong"));
    }
}
