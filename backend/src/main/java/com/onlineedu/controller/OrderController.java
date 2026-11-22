package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.CreateOrderRequest;
import com.onlineedu.entity.Order;
import com.onlineedu.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 创建订单（必须登录） */
    @PostMapping("/create")
    public Result<Order> create(@RequestBody @Valid CreateOrderRequest request) {
        // 从 token 解析出来的用户 id，绝不从前端参数取
        Long userId = UserContext.getUserId();
        return Result.success(orderService.create(userId, request.getCourseId()));
    }
}