package com.onlineedu.util;

/**
 * 手机号脱敏工具：各接口共用同一套规则
 * 避免"这个接口脱了、那个接口忘了"
 */
public final class PhoneUtil {

    private PhoneUtil() {
    }

    /**
     * 13800000001 → 138****0001
     * 少于 7 位就原样返回，避免 substring 越界
     */
    public static String mask(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3)
                + "****"
                + phone.substring(phone.length() - 4);
    }
}