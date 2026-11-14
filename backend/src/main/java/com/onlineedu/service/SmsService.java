package com.onlineedu.service;

/**
 * 短信服务接口
 */
public interface SmsService {

    /**
     * 发送短信验证码
     * @param phone 手机号
     */
    void sendCode(String phone);

    /**
     * 校验验证码是否正确，校验通过后立即删除
     * @param phone 手机号
     * @param code  用户输入的验证码
     */
    void verifyCode(String phone, String code);
}