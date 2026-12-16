package com.onlineedu.service.impl;

import com.onlineedu.dto.CategoryStatVO;
import com.onlineedu.dto.LearningStatsVO;
import com.onlineedu.dto.OverviewVO;
import com.onlineedu.dto.RegisterTrendVO;
import com.onlineedu.dto.RevenueTrendVO;
import com.onlineedu.mapper.StatsMapper;
import com.onlineedu.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @Override
    public List<RegisterTrendVO> registerTrend(int days) {
        // ① 把天数限制在 1~365
        int safeDays = clampDays(days);

        // ② 算日期范围：今天往前数 days-1 天开始，到今天为止，一共 safeDays 天
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(safeDays - 1L);
        LocalDateTime start = startDate.atStartOfDay();             // 起始日 00:00:00
        LocalDateTime end = today.plusDays(1).atStartOfDay();       // 明天 00:00:00（不包含）

        // ③ 查询数据库：只会返回“确实有注册”的日期
        List<RegisterTrendVO> rows = statsMapper.selectRegisterTrend(start, end);

        // ④ 建一个“日期 -> 当天人数”的索引，方便下面按日期查
        Map<LocalDate, Long> countByDate = new HashMap<>();
        for (RegisterTrendVO row : rows) {
            countByDate.put(row.getDate(), row.getRegisterCount());
        }

        // ⑤ ★ 按天逐日生成：数据库里没有的日期，注册人数补 0
        List<RegisterTrendVO> result = new ArrayList<>(safeDays);
        for (LocalDate d = startDate; !d.isAfter(today); d = d.plusDays(1)) {
            RegisterTrendVO vo = new RegisterTrendVO();
            vo.setDate(d);
            vo.setRegisterCount(countByDate.getOrDefault(d, 0L));
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<RevenueTrendVO> revenueTrend(int days) {
        int safeDays = clampDays(days);

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(safeDays - 1L);
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        // 查询结果里已经是“date、orderCount、amount”都在的完整对象，直接按日期存起来
        List<RevenueTrendVO> rows = statsMapper.selectRevenueTrend(start, end);
        Map<LocalDate, RevenueTrendVO> byDate = new HashMap<>();
        for (RevenueTrendVO row : rows) {
            byDate.put(row.getDate(), row);
        }

        List<RevenueTrendVO> result = new ArrayList<>(safeDays);
        for (LocalDate d = startDate; !d.isAfter(today); d = d.plusDays(1)) {
            RevenueTrendVO vo = byDate.get(d);
            if (vo == null) {
                // 这一天没有支付记录：订单数 0、金额 0
                vo = new RevenueTrendVO();
                vo.setDate(d);
                vo.setOrderCount(0L);
                vo.setAmount(BigDecimal.ZERO);
            }
            result.add(vo);
        }
        return result;
    }

    /** 把天数限制在 [1, 365]：太小没有意义，太大一次查太多 */
    private int clampDays(int days) {
        return Math.min(Math.max(days, 1), 365);
    }
}