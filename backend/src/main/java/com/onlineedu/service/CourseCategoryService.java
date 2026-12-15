package com.onlineedu.service;

import com.onlineedu.dto.CategoryRequest;
import com.onlineedu.entity.CourseCategory;

import java.util.List;

/**
 * 课程分类业务接口（Service 层）
 */
public interface CourseCategoryService {

    /** 查询所有课程分类（按排序号从小到大） */
    List<CourseCategory> listAll();

    /** 管理员：新增分类 */
    CourseCategory createCategory(CategoryRequest request);

    /** 管理员：修改分类名称和排序号 */
    CourseCategory updateCategory(Long id, CategoryRequest request);

    /** 管理员：删除分类（分类下还有课程时拒绝） */
    void deleteCategory(Long id);
}