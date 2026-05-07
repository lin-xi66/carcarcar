package com.carrental.backend.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class MonthlyReportVO {
    private String month;
    private Integer totalOrders;
    private Double totalRevenue;
    private Double avgDailyRevenue;
    private Double avgOrderAmount;
    private Integer newCustomers;
    private Integer returningCustomers;
    private CarTypeStats carTypeStats;
    private BranchStats branchStats;

    @Data
    public static class CarTypeStats {
        private Integer economy;
        private Integer suv;
        private Integer luxury;
        private Integer mpv;
    }

    @Data
    public static class BranchStats {
        private Integer downtown;
        private Integer airport;
        private Integer railway;
    }
}