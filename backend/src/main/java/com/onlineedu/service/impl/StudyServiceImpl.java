package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.dto.ReportProgressRequest;
import com.onlineedu.dto.VideoProgressVO;
import com.onlineedu.entity.CourseMaterial;
import com.onlineedu.entity.CourseVideo;
import com.onlineedu.entity.Order;
import com.onlineedu.entity.StudyRecord;
import com.onlineedu.mapper.CourseMaterialMapper;
import com.onlineedu.mapper.CourseVideoMapper;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.mapper.StudyRecordMapper;
import com.onlineedu.service.PurchaseService;
import com.onlineedu.service.StudyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {

    private final OrderMapper orderMapper;
    private final CourseMaterialMapper courseMaterialMapper;
    private final CourseVideoMapper courseVideoMapper;
    private final StudyRecordMapper studyRecordMapper;
    private final PurchaseService purchaseService;

    @Override
    public List<MyCourseVO> myCourses(Long userId) {
        // 防御性校验：正常情况拦截器已保证有值
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        return orderMapper.selectMyCourses(userId);
    }

    @Override
    public List<CourseVideo> listVideos(Long userId, Long courseId) {
        purchaseService.checkPurchased(userId, courseId);
        return courseVideoMapper.selectList(
                new LambdaQueryWrapper<CourseVideo>()
                        .eq(CourseVideo::getCourseId, courseId)
                        .orderByAsc(CourseVideo::getSort)
                        .orderByAsc(CourseVideo::getId)
        );
    }

    @Override
    public List<CourseMaterial> listMaterials(Long userId, Long courseId) {
        purchaseService.checkPurchased(userId, courseId);
        return courseMaterialMapper.selectList(
                new LambdaQueryWrapper<CourseMaterial>()
                        .eq(CourseMaterial::getCourseId, courseId)
                        .orderByAsc(CourseMaterial::getId)
        );
    }

    @Override
    public List<VideoProgressVO> courseProgress(Long userId, Long courseId) {
        // 没买过就不许看进度（进度也属于课程内容）
        purchaseService.checkPurchased(userId, courseId);

        // ① 这门课的全部课时
        List<CourseVideo> videos = courseVideoMapper.selectList(
                new LambdaQueryWrapper<CourseVideo>()
                        .eq(CourseVideo::getCourseId, courseId)
                        .orderByAsc(CourseVideo::getSort)
                        .orderByAsc(CourseVideo::getId));

        if (videos.isEmpty()) {
            return new ArrayList<>();
        }

        // ② 我在这门课上的全部学习记录（第 2 次查询，不是 N 次）
        List<StudyRecord> records = studyRecordMapper.selectList(
                new LambdaQueryWrapper<StudyRecord>()
                        .eq(StudyRecord::getUserId, userId)
                        .eq(StudyRecord::getCourseId, courseId));

        // ③ 按 videoId 建索引，方便对照
        Map<Long, StudyRecord> recordMap = records.stream()
                .collect(Collectors.toMap(StudyRecord::getVideoId, r -> r, (a, b) -> a));

        // ④ 以"课时"为主线，把进度贴上去
        List<VideoProgressVO> result = new ArrayList<>(videos.size());
        for (CourseVideo v : videos) {
            StudyRecord r = recordMap.get(v.getId());

            VideoProgressVO vo = new VideoProgressVO();
            vo.setVideoId(v.getId());
            vo.setTitle(v.getTitle());
            vo.setDuration(v.getDuration());
            vo.setLastPosition(r == null ? 0 : r.getLastPosition());
            vo.setWatchedSeconds(r == null ? 0 : r.getWatchedSeconds());
            vo.setProgress(r == null ? 0 : r.getProgress());
            vo.setFinished(r != null && r.getProgress() != null && r.getProgress() >= 90);
            result.add(vo);
        }
        return result;
    }

    @Override
    public void reportProgress(Long userId, Long courseId, ReportProgressRequest request) {
        // ① 买过才能上报
        purchaseService.checkPurchased(userId, courseId);

        // ② 这个课时必须属于这门课（防越权）
        CourseVideo video = courseVideoMapper.selectById(request.getVideoId());
        if (video == null || !courseId.equals(video.getCourseId())) {
            throw new BusinessException("课时不存在");
        }

        int duration = video.getDuration() == null ? 0 : video.getDuration();

        // ③ 前端传来的数字不可信，全部夹到 [0, duration] 范围内
        int watched = Math.max(request.getWatchedSeconds(), 0);
        int position = Math.max(request.getLastPosition(), 0);
        if (duration > 0) {
            watched = Math.min(watched, duration);
            position = Math.min(position, duration);
        }

        // ④ 进度百分比由后端算，前端算不了假
        int progress = duration > 0 ? Math.min(100, watched * 100 / duration) : 0;

        // ⑤ 查旧记录，决定 insert 还是 update
        StudyRecord old = studyRecordMapper.selectOne(
                new LambdaQueryWrapper<StudyRecord>()
                        .eq(StudyRecord::getUserId, userId)
                        .eq(StudyRecord::getVideoId, request.getVideoId()));

        LocalDateTime now = LocalDateTime.now();

        StudyRecord record = new StudyRecord();
        record.setUserId(userId);
        record.setCourseId(courseId);
        record.setVideoId(request.getVideoId());

        // ★ 关键：进度字段只增不减
        record.setWatchedSeconds(old == null
                ? watched
                : Math.max(old.getWatchedSeconds() == null ? 0 : old.getWatchedSeconds(), watched));
        record.setProgress(old == null
                ? progress
                : Math.max(old.getProgress() == null ? 0 : old.getProgress(), progress));

        // ★ 播放位置取最新（回拖就该变小）
        record.setLastPosition(position);
        record.setUpdateTime(now);

        if (old == null) {
            record.setCreateTime(now);
            try {
                studyRecordMapper.insert(record);
            } catch (DuplicateKeyException e) {
                // 并发下两个请求都以为自己是第一条 → 唯一索引挡住一个 → 改成更新
                log.warn("学习记录并发插入冲突，转为更新：userId={}, videoId={}",
                        userId, request.getVideoId());
                studyRecordMapper.update(record,
                        new LambdaUpdateWrapper<StudyRecord>()
                                .eq(StudyRecord::getUserId, userId)
                                .eq(StudyRecord::getVideoId, request.getVideoId()));
            }
        } else {
            record.setId(old.getId());
            studyRecordMapper.updateById(record);
        }
    }

    @Override
    public String downloadMaterial(Long userId, Long materialId) {
        // ① 登录校验
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        if (materialId == null || materialId <= 0) {
            throw new BusinessException("资料不存在");
        }

        // ② 资料必须存在
        CourseMaterial material = courseMaterialMapper.selectById(materialId);
        if (material == null) {
            throw new BusinessException("资料不存在");
        }

        // ③ ★ 必须买过这门课（和看视频一样的规则）
        purchaseService.checkPurchased(userId, material.getCourseId());

        // ④ 下载次数原子自增（数据库端算，避免并发丢失更新）
        courseMaterialMapper.update(null,
                new LambdaUpdateWrapper<CourseMaterial>()
                        .eq(CourseMaterial::getId, materialId)
                        .setSql("download_count = download_count + 1"));

        // ⑤ 返回文件地址，前端拿着去下载
        return material.getFileUrl();
    }
}