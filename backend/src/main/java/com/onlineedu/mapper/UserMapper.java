package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineedu.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper（数据访问层）
 * 继承 BaseMapper 后自动拥有增删改查方法
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}