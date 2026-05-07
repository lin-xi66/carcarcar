package com.carrental.backend.vo;

import lombok.Data;

import java.util.List;

@Data
public class CarStatsVO {
    private Integer totalCars;          // 车辆总数
    private Integer availableCars;      // 可用车辆数
    private Integer rentedCars;        // 已租出车辆数
    private Integer maintenanceCars;   // 维修中车辆数
    private Double utilizationRate;    // 使用率

    // 车辆类型分布
    private List<CarTypeStats> carTypeStats;

    // 品牌分布
    private List<CarBrandStats> brandStats;

    @Data
    public static class CarTypeStats {
        private String carType;
        private Integer count;
        private Double percentage;
    }

    @Data
    public static class CarBrandStats {
        private String brandName;
        private Integer count;
        private Double percentage;
    }
}