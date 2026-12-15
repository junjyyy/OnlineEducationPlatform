package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.dto.TeacherApplyVO;
import com.onlineedu.entity.TeacherApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TeacherApplyMapper extends BaseMapper<TeacherApply> {

    /**
     * 管理员分页查教师申请：连 user 表带出申请人昵称、手机号、当前角色、账号状态
     * status 传 null 表示全部；分页由 MyBatis-Plus 分页插件自动完成
     */
    @Select("""
            SELECT a.*,
                   u.nickname,
                   u.phone,
                   u.role   AS user_role,
                   u.status AS user_status
            FROM teacher_apply a
            INNER JOIN `user` u ON u.id = a.user_id
            WHERE (#{status} IS NULL OR a.status = #{status})
            ORDER BY a.status ASC, a.create_time DESC, a.id DESC
            """)
    IPage<TeacherApplyVO> selectApplyPage(Page<TeacherApplyVO> page,
                                          @Param("status") Integer status);
}