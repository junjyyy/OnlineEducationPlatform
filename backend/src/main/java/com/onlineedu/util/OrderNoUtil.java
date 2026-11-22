package com.onlineedu.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单号生成工具
 * 格式：yyyyMMddHHmmss(14位) + 用户id后4位(4位) + 随机数(4位) = 22 位
 * 例：2026112216473212345678
 */
public final class OrderNoUtil {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoUtil() {
        // 工具类不允许被 new
    }

    /**
     * 生成订单号
     *
     * @param userId 下单用户编号，用来让不同用户的订单号有区分度
     */
    public static String generate(Long userId) {
        String time = FORMATTER.format(LocalDateTime.now());

        // userId 可能是 null（理论上不会，但保险）；取后 4 位
        long uid = userId == null ? 0L : userId;
        String userPart = String.format("%04d", uid % 10000);

        // 4 位随机数，防止同一秒内同一用户重复下单撞号
        int randomPart = ThreadLocalRandom.current().nextInt(1000, 10000);

        return time + userPart + randomPart;
    }
}