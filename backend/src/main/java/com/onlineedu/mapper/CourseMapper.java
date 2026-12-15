package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.dto.AdminCourseVO;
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

    /**
     * 管理员分页查课程：连出老师昵称、分类名
     * status 为 null 查全部；keyword 为 null 不搜（Service 已经处理了空串）
     * 排序：待审核(0)排最前，同一状态内新建的在前
     */
    @Select("""
            SELECT c.*,
                   u.nickname AS teacher_name,
                   cat.name   AS category_name
            FROM course c
            LEFT JOIN `user` u ON u.id = c.teacher_id
            LEFT JOIN course_category cat ON cat.id = c.category_id
            WHERE (#{status} IS NULL OR c.status = #{status})
              AND (#{keyword} IS NULL OR c.title LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY c.status ASC, c.create_time DESC, c.id DESC
            """)
    IPage<AdminCourseVO> selectAdminCoursePage(Page<AdminCourseVO> page,
                                               @Param("status") Integer status,
                                               @Param("keyword") String keyword);
}