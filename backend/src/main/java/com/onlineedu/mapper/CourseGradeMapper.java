package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineedu.entity.CourseGrade;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface CourseGradeMapper extends BaseMapper<CourseGrade> {

    /**
     * 录入或覆盖成绩：没有就 INSERT，撞了 uk_course_student 唯一键就 UPDATE
     * ★ 这是 MySQL 的 upsert 语法（8.0.19+ 支持 AS new 别名，你的库是 8.0.21）
     * ★ 不更新 id 和 create_time：第一次录入时间要保留
     */
    @Insert("""
            INSERT INTO course_grade
                (course_id, student_id, score, comment, create_time, update_time)
            VALUES
                (#{courseId}, #{studentId}, #{score}, #{comment}, #{now}, #{now}) AS new
            ON DUPLICATE KEY UPDATE
                score       = new.score,
                comment     = new.comment,
                update_time = new.update_time
            """)
    int upsertGrade(@Param("courseId") Long courseId,
                    @Param("studentId") Long studentId,
                    @Param("score") BigDecimal score,
                    @Param("comment") String comment,
                    @Param("now") LocalDateTime now);
}