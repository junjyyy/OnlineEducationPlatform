package com.onlineedu.common;

/**
 * 业务异常：表示"用户操作不符合规则"的情况
 * 例如：手机号已注册、课程不存在、余额不足
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}