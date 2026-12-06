package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.config.FileConfig;
import com.onlineedu.dto.UpdateProfileRequest;
import com.onlineedu.dto.UserProfileVO;
import com.onlineedu.entity.User;
import com.onlineedu.mapper.UserMapper;
import com.onlineedu.service.ProfileService;
import com.onlineedu.util.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserMapper userMapper;
    private final FileConfig fileConfig;

    @Override
    public UserProfileVO getProfile(Long userId) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserProfileVO vo = new UserProfileVO();
        vo.setId(user.getId());
        vo.setPhone(maskPhone(user.getPhone()));
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileRequest request) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // ★ 只把"传了值"的字段放进 patch，没传的字段不动
        User patch = new User();
        patch.setId(userId);

        boolean changed = false;

        if (StringUtils.hasText(request.getNickname())) {
            String nickname = request.getNickname().trim();
            if (nickname.isEmpty()) {
                throw new BusinessException("昵称不能为空");
            }
            patch.setNickname(nickname);
            changed = true;
        }

        if (StringUtils.hasText(request.getAvatar())) {
            patch.setAvatar(request.getAvatar().trim());
            changed = true;
        }

        if (!changed) {
            throw new BusinessException("没有需要修改的内容");
        }

        // 时间字段表里没有默认值，必须自己 set
        patch.setUpdateTime(LocalDateTime.now());

        userMapper.updateById(patch);
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        // ① 存文件，拿到相对路径
        String avatarUrl = FileUtil.saveImage(
                file, "avatar", fileConfig.getUploadDir(), fileConfig.getAccessPrefix());

        // ② 更新数据库（只改 avatar 这一个字段）
        User patch = new User();
        patch.setId(userId);
        patch.setAvatar(avatarUrl);
        patch.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(patch);

        return avatarUrl;
    }

    /**
     * 手机号脱敏：13800000001 → 138****0001
     * 少于 7 位就原样返回，避免 substring 越界
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3)
                + "****"
                + phone.substring(phone.length() - 4);
    }
}