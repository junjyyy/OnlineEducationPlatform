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
     * 课程详情（正常路径）：只查已上架的。
     * 游客、没买过的人，只能看到这个方法的查询结果。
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

    /**
     * 课程详情（兜底路径）：不限上架状态。
     * 只给"已购用户看已下架课程"用，绝不能给游客走这条路。
     */
    @Select("""
            SELECT c.*,
                   u.nickname AS teacher_name,
                   u.avatar   AS teacher_avatar,
                   cat.name   AS category_name
            FROM course c
            LEFT JOIN `user` u  ON u.id = c.teacher_id
            LEFT JOIN course_category cat ON cat.id = c.category_id
            WHERE c.id = #{id}
            """)
    CourseDetailVO selectDetailByIdIgnoreStatus(@Param("id") Long id);
}