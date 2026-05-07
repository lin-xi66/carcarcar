package com.carrental.backend.service;

import com.carrental.backend.vo.DashboardStatsVO;
import com.carrental.backend.vo.RentOrderStatsVO;
import com.carrental.backend.vo.CarStatsVO;

import java.util.List;

public interface ManagerDashboardService {

    /**
     * 获取仪表盘统计数据
     */
    DashboardStatsVO getDashboardStats();

    /**
     * 获取订单统计数据
     */
    RentOrderStatsVO getOrderStats();

    /**
     * 获取车辆统计数据
     */
    CarStatsVO getCarStats();

    /**
     * 获取今日营收
     */
    Double getTodayRevenue();

    /**
     * 获取进行中的订单数
     */
    Integer getActiveOrderCount();

    /**
     * 获取可用车辆数
     */
    Integer getAvailableCarCount();
}