package com.example.databasepractice.service;

import com.example.databasepractice.dto.DashboardStatsResponse;
import com.example.databasepractice.mapper.StatsMapper;
import org.springframework.stereotype.Service;

@Service
public class StatsService {

    private final StatsMapper statsMapper;

    public StatsService(StatsMapper statsMapper) {
        this.statsMapper = statsMapper;
    }

    public DashboardStatsResponse dashboard() {
        return new DashboardStatsResponse(
                statsMapper.todayRevenue(),
                statsMapper.todayOrders(),
                statsMapper.activeProducts(),
                statsMapper.lowStockCount(),
                statsMapper.statusCounts(),
                statsMapper.topProducts(),
                statsMapper.categoryRevenue(),
                statsMapper.salesTrend()
        );
    }
}
