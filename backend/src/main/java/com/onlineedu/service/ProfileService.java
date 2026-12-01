package com.onlineedu.service;

import com.onlineedu.dto.UpdateProfileRequest;
import com.onlineedu.dto.UserProfileVO;

public interface ProfileService {

    /** 查询当前登录用户的资料 */
    UserProfileVO getProfile(Long userId);

    /** 修改当前登录用户的资料（只改传了值的字段） */
    void updateProfile(Long userId, UpdateProfileRequest request);
}