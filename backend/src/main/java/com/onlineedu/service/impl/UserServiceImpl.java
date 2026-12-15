package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.LoginRequest;
import com.onlineedu.dto.LoginResponse;
import com.onlineedu.dto.RegisterRequest;
import com.onlineedu.entity.TeacherApply;
import com.onlineedu.entity.User;
import com.onlineedu.mapper.TeacherApplyMapper;
import com.onlineedu.mapper.UserMapper;
import com.onlineedu.service.SmsService;
import com.onlineedu.service.UserService;
import com.onlineedu.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    /** 新用户默认角色 */
    private static final String DEFAULT_ROLE = "STUDENT";

    /** 密码加密器：把明文密码变成不可逆的 BCrypt 密文 */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final UserMapper userMapper;
    private final SmsService smsService;
    private final JwtUtil jwtUtil;
    private final TeacherApplyMapper teacherApplyMapper;

    public UserServiceImpl(UserMapper userMapper, SmsService smsService,
                           JwtUtil jwtUtil, TeacherApplyMapper teacherApplyMapper) {
        this.userMapper = userMapper;
        this.smsService = smsService;
        this.jwtUtil = jwtUtil;
        this.teacherApplyMapper = teacherApplyMapper;
    }

    @Override
    public List<User> listAll() {
        // 查询所有用户，按 id 倒序（最新注册的排在最前面）
        return userMapper.selectList(
                new LambdaQueryWrapper<User>().orderByDesc(User::getId)
        );
    }

    @Override
    public void register(RegisterRequest request) {
        // ① 校验验证码：确认"申请人确实是这个手机号的主人"
        //    这一步会顺便把 Redis 里的验证码删掉，防止一条验证码注册两次
        smsService.verifyCode(request.getPhone(), request.getCode());

        // ② 查重：手机号在 user 表里是不是已经存在
        //    数据库虽然有唯一索引兜底，但先查一遍才能给用户一句"人话"提示
        Long samePhoneCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getPhone, request.getPhone())
        );
        if (samePhoneCount > 0) {
            throw new BusinessException("该手机号已注册，请直接登录");
        }

        // ③ 把前端传来的参数组装成一个 User 对象
        User user = new User();
        user.setPhone(request.getPhone());
        // 关键：绝不能存明文密码！encode() 会把 "123456" 变成类似
        // $2a$10$N9qo8uLOickgx2ZMRZoMy... 的 60 位密文，且无法反推回明文
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(buildNickname(request.getNickname(), request.getPhone()));
        user.setRole(DEFAULT_ROLE);   // 前端无权指定角色，只能注册成学生
        user.setStatus(1);            // 1 = 正常可用

        // ④ 时间字段必须自己设置：user 表里 create_time 没有数据库默认值
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);

        // ⑤ 插入数据库（MyBatis-Plus 的 insert 方法）
        userMapper.insert(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // ① 按手机号查用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, request.getPhone())
        );

        // ② 用户不存在，或者密码不对 —— 都返回同一句话！
        //    为什么故意不区分？见下面解释
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("手机号或密码不正确");
        }

        // ③ 检查账号是否被禁用（status: 1 正常 / 0 禁用）
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // ④ 签发令牌：把用户 id 和角色写进去
        String token = jwtUtil.generateToken(user.getId(), user.getRole());

        return new LoginResponse(
                token,
                user.getId(),
                user.getNickname(),
                user.getRole(),
                user.getAvatar()
        );
    }

    @Override
    public void changeStatus(Long operatorId, Long userId, boolean enabled) {
        // ① 目标用户必须存在
        if (userId == null || userId <= 0) {
            throw new BusinessException("用户不存在");
        }
        User target = userMapper.selectById(userId);
        if (target == null) {
            throw new BusinessException("用户不存在");
        }

        // ② 不能操作自己，管理员账号也统一保护起来
        if (userId.equals(operatorId)) {
            throw new BusinessException("不能修改自己的账号状态");
        }
        if ("ADMIN".equals(target.getRole())) {
            throw new BusinessException("不能修改管理员账号的状态");
        }

        // ③ 已经是目标状态，就不重复写库
        int targetStatus = enabled ? 1 : 0;
        if (target.getStatus() != null && target.getStatus() == targetStatus) {
            throw new BusinessException(enabled ? "该账号已是启用状态" : "该账号已被禁用");
        }

        // ④ 只改 status 和 update_time，其他字段一律不动
        User patch = new User();
        patch.setId(userId);
        patch.setStatus(targetStatus);
        patch.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(patch);
    }

    @Override
    @Transactional
    public void changeRole(Long operatorId, Long userId, String role) {
        // ① 角色白名单：接口不提供授予 ADMIN 的能力
        if (!"STUDENT".equals(role) && !"TEACHER".equals(role)) {
            throw new BusinessException("角色只能是 STUDENT 或 TEACHER");
        }

        // ② 目标用户必须存在
        if (userId == null || userId <= 0) {
            throw new BusinessException("用户不存在");
        }
        User target = userMapper.selectById(userId);
        if (target == null) {
            throw new BusinessException("用户不存在");
        }

        // ③ 不能改自己，也不能改其他管理员
        if (userId.equals(operatorId)) {
            throw new BusinessException("不能修改自己的角色");
        }
        if ("ADMIN".equals(target.getRole())) {
            throw new BusinessException("不能修改管理员账号的角色");
        }

        // ④ 已经是这个角色，就不重复写库
        if (role.equals(target.getRole())) {
            throw new BusinessException("该用户已经是该角色");
        }

        LocalDateTime now = LocalDateTime.now();

        // ⑤ 只改 role 和 update_time，其他字段一律不动
        User patch = new User();
        patch.setId(userId);
        patch.setRole(role);
        patch.setUpdateTime(now);
        userMapper.updateById(patch);

        // ⑥ ★ 联动：管理员直接把角色改成 TEACHER 时，
        //    如果这个人有一条“待审核”的申请，同一事务里把它标为已通过，
        //    备注写明是管理员直接授予的（区别于走审核接口的普通通过）
        if ("TEACHER".equals(role)) {
            teacherApplyMapper.update(null,
                    new LambdaUpdateWrapper<TeacherApply>()
                            .eq(TeacherApply::getUserId, userId)
                            .eq(TeacherApply::getStatus, TeacherApply.STATUS_PENDING)
                            .set(TeacherApply::getStatus, TeacherApply.STATUS_APPROVED)
                            .set(TeacherApply::getAuditRemark, "管理员直接授予教师身份")
                            .set(TeacherApply::getAuditTime, now)
                            .set(TeacherApply::getUpdateTime, now));
        }
        // 收回教师身份（改成 STUDENT）时不动申请记录：
        // 审核通过是历史事实；被收回的人以后再提交申请会复用这条旧记录重新置为待审核
    }

    /**
     * 生成昵称：用户填了就用自己的，没填就给个默认昵称
     * 例如手机号 13800001234 → 昵称"学员1234"
     */
    private String buildNickname(String nickname, String phone) {
        if (StringUtils.hasText(nickname)) {
            return nickname;
        }
        return "学员" + phone.substring(phone.length() - 4);
    }
}