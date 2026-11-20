package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineedu.dto.CourseDetailVO;
import com.onlineedu.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 查询课程详情：三表关联，一次查出课程 + 老师信息 + 分类名
     */
    @Select("""
            SELECT c.*,
                   u.nickname AS teacher_name,
                   u.avatar   AS teacher_avatar,
                   cat.name   AS category_name
            FROM course c
            LEFT JOIN `user` u  ON u.id = c.teacher_id
            LEFT JOIN course_category cat ON cat.id = c.category_id
            WHERE c.id = #{id} AND c.status = 1
            """)
    CourseDetailVO selectDetailById(@Param("id") Long id);
}