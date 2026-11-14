package com.onlineedu.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 控制器：负责接收浏览器的请求。
 * 这个类只是用来验证项目能跑通，后面会写真正的业务接口。
 */
@RestController
public class HelloController {

    /**
     * 当用户在浏览器访问 http://localhost:8080/hello 时，
     * 这个方法会被调用，并返回下面的文字。
     */
    @GetMapping("/hello")
    public String hello() {
        return "Hello! 在线教育平台后端启动成功！";
    }
}
