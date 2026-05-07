package com.carrental.backend.vo;

import lombok.Data;

@Data
public class DashboardStatsVO {
    private Integer totalCars;         // 总车辆数
    private Integer availableCars;     // 可用车辆数
    private Integer rentedCars;        // 已租出车辆数
    private Integer totalOrders;       // 总订单数
    private Integer activeOrders;      // 进行中订单数
    private Integer totalUsers;        // 总用户数
    private Double todayRevenue;       // 今日营收
    private Integer totalEmployees;   // 员工总数
    private Double completionRate;     // 订单完成率
}