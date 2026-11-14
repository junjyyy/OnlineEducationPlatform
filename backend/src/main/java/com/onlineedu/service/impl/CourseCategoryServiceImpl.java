package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.entity.CourseCategory;
import com.onlineedu.mapper.CourseCategoryMapper;
import com.onlineedu.service.CourseCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 课程分类业务实现类 —— 真正"干活"的地方
 */
@Service   // 告诉 Spring：请创建这个类的对象并管理它（这就是"依赖注入"的基础）
public class CourseCategoryServiceImpl implements CourseCategoryService {

    /** 需要用到 Mapper 去查数据库，通过构造方法注入进来 */
    private final CourseCategoryMapper courseCategoryMapper;

    public CourseCategoryServiceImpl(CourseCategoryMapper courseCategoryMapper) {
        this.courseCategoryMapper = courseCategoryMapper;
    }

    @Override
    public List<CourseCategory> listAll() {
        // LambdaQueryWrapper 是 MyBatis-Plus 提供的"条件构造器"
        // 这句话的意思是：查 course_category 表所有数据，按 sort 字段升序排列
        return courseCategoryMapper.selectList(
                new LambdaQueryWrapper<CourseCategory>().orderByAsc(CourseCategory::getSort)
        );
    }
}
