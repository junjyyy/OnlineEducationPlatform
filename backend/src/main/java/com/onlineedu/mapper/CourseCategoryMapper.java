package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineedu.entity.CourseCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程分类 Mapper（数据访问层）—— 相当于"仓库管理员"
 * <p>
 * 只要继承 BaseMapper，MyBatis-Plus 就自动帮你生成常用的增删改查方法：
 * selectList（查列表）、selectById（按id查）、insert（新增）、updateById（修改）、deleteById（删除）
 * 不需要你写任何 SQL！
 */
@Mapper   // 告诉 Spring：这是一个操作数据库的接口，请帮我生成实现类
public interface CourseCategoryMapper extends BaseMapper<CourseCategory> {
}
