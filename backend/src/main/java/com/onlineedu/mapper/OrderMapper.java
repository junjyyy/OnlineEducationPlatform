package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 查询"我的课程"：订单表 JOIN 课程表，只取已支付的
     * 顺序：最近购买的在前
     */
    @Select("""
            SELECT c.*,
                   o.amount   AS paid_amount,
                   o.pay_time AS pay_time
            FROM orders o
            INNER JOIN course c ON c.id = o.course_id
            WHERE o.user_id = #{userId}
              AND o.status = 1
            ORDER BY o.pay_time DESC, o.id DESC
            """)
    List<MyCourseVO> selectMyCourses(@Param("userId") Long userId);
}