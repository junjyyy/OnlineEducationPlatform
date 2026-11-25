package com.onlineedu.service;

/**
 * 购买校验服务：判断"某用户是否拥有某课程"
 */
public interface PurchaseService {

    /** 买过吗？返回布尔值，调用方自己决定怎么办 */
    boolean hasPurchased(Long userId, Long courseId);

    /** 守卫断言：没买就抛异常，买了就静默返回 */
    void checkPurchased(Long userId, Long courseId);
}