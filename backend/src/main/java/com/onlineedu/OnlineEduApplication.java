package com.onlineedu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目启动类：整个后端程序的"总开关"。
 * 运行 main 方法，Spring Boot 就会启动一个内置的网站服务器，
 * 然后我们写的所有接口就都可以被访问了。
 */
@SpringBootApplication
public class OnlineEduApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineEduApplication.class, args);
    }
}
