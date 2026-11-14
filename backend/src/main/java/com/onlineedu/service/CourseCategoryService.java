package com.onlineedu.service;

import com.onlineedu.entity.CourseCategory;

import java.util.List;

/**
 * 课程分类业务接口（Service 层）—— 相当于"厨师"
 * <p>
 * 这里只写"要提供哪些功能"，具体怎么做在 impl 实现类里写。
 * 这样分开的好处：以后换实现方式，调用它的地方不用改。
 */
public interface CourseCategoryService {

    /**
     * 查询所有课程分类（按排序号从小到大）
     */
    List<CourseCategory> listAll();
}
