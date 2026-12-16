package com.onlineedu.service.impl;

import com.onlineedu.dto.CategoryStatVO;
import com.onlineedu.dto.LearningStatsVO;
import com.onlineedu.dto.OverviewVO;
import com.onlineedu.mapper.StatsMapper;
import com.onlineedu.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final StatsMapper statsMapper;

    @Override
    public OverviewVO overview() {
        return statsMapper.selectOverview();
    }

    @Override
    public List<CategoryStatVO> courseDistribution() {
        return statsMapper.selectCategoryStats();
    }

    @Override
    public LearningStatsVO learningStats() {
        return statsMapper.selectLearningStats();
    }
}