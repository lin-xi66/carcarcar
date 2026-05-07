package com.carrental.backend.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class RentalTrendVO {
    private List<Map<String, Object>> dailyData;
    private List<Map<String, Object>> weeklyData;
    private List<Map<String, Object>> monthlyData;
    private TrendAnalysis analysis;

    @Data
    public static class TrendAnalysis {
        private Double growthRate;
        private String trend;
        private Double peakDayRevenue;
        private Double averageDailyRevenue;
        private String peakSeason;
    }
}