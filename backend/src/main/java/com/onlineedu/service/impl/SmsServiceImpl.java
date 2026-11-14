package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 短信服务实现类
 * <p>
 * 说明：真实项目应接入阿里云/腾讯云短信平台；
 * 本项目为演示与成本考虑采用"模拟发送"——验证码打印到控制台，同时存入 Redis
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    /** 验证码 key 前缀，完整 key 形如 sms:code:13800000001 */
    private static final String CODE_KEY_PREFIX = "sms:code:";

    /** 发送频率限制 key 前缀 */
    private static final String LIMIT_KEY_PREFIX = "sms:limit:";

    private final StringRedisTemplate redisTemplate;

    public SmsServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void sendCode(String phone) {
        // ① 防刷限制：同一个手机号 60 秒内只能发一次
        //    setIfAbsent = "key 不存在才设置"，返回 true 表示设置成功（可以发）
        Boolean canSend = redisTemplate.opsForValue()
                .setIfAbsent(LIMIT_KEY_PREFIX + phone, "1", Duration.ofSeconds(60));
        if (Boolean.FALSE.equals(canSend)) {
            throw new BusinessException("验证码发送太频繁，请 60 秒后再试");
        }

        // ② 生成 6 位随机验证码（100000 ~ 999999）
        String code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        // ③ 存入 Redis，5 分钟后自动过期
        redisTemplate.opsForValue().set(CODE_KEY_PREFIX + phone, code, Duration.ofMinutes(5));

        // ④ 模拟发送短信：打印到控制台（真实项目在这里调用短信平台接口）
        log.info("【模拟短信】给手机号 {} 发送验证码：{}（5 分钟内有效）", phone, code);
    }

    @Override
    public void verifyCode(String phone, String code) {
        String key = CODE_KEY_PREFIX + phone;
        String savedCode = redisTemplate.opsForValue().get(key);

        if (savedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!savedCode.equals(code)) {
            throw new BusinessException("验证码不正确");
        }

        // 校验通过后立即删除，防止同一个验证码被重复使用
        redisTemplate.delete(key);
    }
}