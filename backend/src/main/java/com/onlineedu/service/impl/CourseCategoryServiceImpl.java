package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.CategoryRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.CourseCategory;
import com.onlineedu.mapper.CourseCategoryMapper;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.service.CourseCategoryService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程分类业务实现类
 */
@Service
public class CourseCategoryServiceImpl implements CourseCategoryService {

    private final CourseCategoryMapper courseCategoryMapper;
    private final CourseMapper courseMapper;

    public CourseCategoryServiceImpl(CourseCategoryMapper courseCategoryMapper,
                                     CourseMapper courseMapper) {
        this.courseCategoryMapper = courseCategoryMapper;
        this.courseMapper = courseMapper;
    }

    @Override
    public List<CourseCategory> listAll() {
        return courseCategoryMapper.selectList(
                new LambdaQueryWrapper<CourseCategory>()
                        .orderByAsc(CourseCategory::getSort)
                        .orderByAsc(CourseCategory::getId));   // sort 相同按 id，避免顺序抖动
    }

    @Override
    public CourseCategory createCategory(CategoryRequest request) {
        String name = request.getName().trim();
        checkNameUnique(name, null);   // ① 先查重：给用户一句人话

        CourseCategory category = new CourseCategory();
        category.setName(name);
        category.setSort(request.getSort());
        LocalDateTime now = LocalDateTime.now();
        category.setCreateTime(now);
        category.setUpdateTime(now);
        try {
            courseCategoryMapper.insert(category);
        } catch (DuplicateKeyException e) {
            // ② 数据库唯一索引兜底：两个请求同时通过第①步时，后到的插不进去
            throw new BusinessException("分类名称已存在");
        }
        return category;
    }

    @Override
    public CourseCategory updateCategory(Long id, CategoryRequest request) {
        if (id == null || id <= 0) {
            throw new BusinessException("分类不存在");
        }
        CourseCategory existing = courseCategoryMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }

        String name = request.getName().trim();
        // 排除自己：把“Java开发”改成“Java开发”（只改排序）不应该算重名
        checkNameUnique(name, id);

        CourseCategory patch = new CourseCategory();
        patch.setId(id);
        patch.setName(name);
        patch.setSort(request.getSort());
        patch.setUpdateTime(LocalDateTime.now());
        try {
            courseCategoryMapper.updateById(patch);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("分类名称已存在");
        }
        return courseCategoryMapper.selectById(id);
    }

    @Override
    public void deleteCategory(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("分类不存在");
        }
        CourseCategory existing = courseCategoryMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }

        // 不管课程是待审核、已上架还是已下架，只要还挂在这个分类下就不能删
        Long courseCount = courseMapper.selectCount(
                new LambdaQueryWrapper<Course>().eq(Course::getCategoryId, id));
        if (courseCount != null && courseCount > 0) {
            throw new BusinessException("该分类下还有 " + courseCount + " 门课程，不能删除");
        }

        courseCategoryMapper.deleteById(id);
    }

    /** 分类名是否已被别的分类占用；excludeId 不为空表示“排除这个分类自己” */
    private void checkNameUnique(String name, Long excludeId) {
        Long count = courseCategoryMapper.selectCount(
                new LambdaQueryWrapper<CourseCategory>()
                        .eq(CourseCategory::getName, name)
                        .ne(excludeId != null, CourseCategory::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException("分类名称已存在");
        }
    }
}
