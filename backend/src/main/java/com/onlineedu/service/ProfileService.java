package com.onlineedu.service;

import com.onlineedu.dto.UpdateProfileRequest;
import com.onlineedu.dto.UserProfileVO;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {

    /** 查询当前登录用户的资料 */
    UserProfileVO getProfile(Long userId);

    /** 修改当前登录用户的资料（只改传了值的字段） */
    void updateProfile(Long userId, UpdateProfileRequest request);

    /** 上传头像，返回新的头像访问路径 */
    String uploadAvatar(Long userId, MultipartFile file);
}