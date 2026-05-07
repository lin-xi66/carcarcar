package com.carrental.backend.vo;

import lombok.Data;

import java.util.List;

@Data
public class RentOrderStatsVO {
    private Integer todayOrders;        // 今日订单数
    private Integer weekOrders;         // 本周订单数
    private Integer monthOrders;        // 本月订单数
    private Integer pendingOrders;       // 待处理订单数
    private Integer ongoingOrders;      // 进行中订单数
    private Integer completedOrders;     // 已完成订单数
    private Integer cancelledOrders;     // 已取消订单数

    // 每日订单趋势（最近7天）
    private List<Integer> dailyOrderTrend;

    // 订单状态分布
    private OrderStatusStats statusStats;

    @Data
    public static class OrderStatusStats {
        private Integer pending;
        private Integer ongoing;
        private Integer completed;
        private Integer cancelled;
    }
}