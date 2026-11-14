package com.onlineedu;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 临时工具类：把明文密码"123456"生成 BCrypt 密文
 * <p>
 * 放在 src/test/java 下，不参与正式打包，只用来准备演示数据。
 * 用完可以留着（以后加测试账号还要用），也可以删掉。
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        System.out.println("===== 为 123456 生成 3 个密文（每次都不一样，因为盐随机）=====");
        for (int i = 1; i <= 3; i++) {
            String hash = encoder.encode("123456");
            System.out.printf("第 %d 个：%s  （长度 %d）%n", i, hash, hash.length());
        }

        System.out.println("\n===== 验证 matches() 是否能比对成功 =====");
        String sample = encoder.encode("123456");
        System.out.println("密文：" + sample);
        System.out.println("matches(\"123456\", 密文) = " + encoder.matches("123456", sample));
        System.out.println("matches(\"654321\", 密文) = " + encoder.matches("654321", sample));
    }
}