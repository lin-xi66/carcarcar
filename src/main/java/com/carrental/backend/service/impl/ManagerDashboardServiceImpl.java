package com.carrental.backend.service.impl;

import com.carrental.backend.mapper.CarMapper;
import com.carrental.backend.mapper.RentOrderMapper;
import com.carrental.backend.mapper.UserMapper;
import com.carrental.backend.mapper.EmployeeMapper;
import com.carrental.backend.service.ManagerDashboardService;
import com.carrental.backend.vo.DashboardStatsVO;
import com.carrental.backend.vo.RentOrderStatsVO;
import com.carrental.backend.vo.CarStatsVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ManagerDashboardServiceImpl implements ManagerDashboardService {

    private final CarMapper carMapper;
    private final RentOrderMapper rentOrderMapper;
    private final UserMapper userMapper;
    private final EmployeeMapper employeeMapper;

    public ManagerDashboardServiceImpl(CarMapper carMapper, RentOrderMapper rentOrderMapper,
                                     UserMapper userMapper, EmployeeMapper employeeMapper) {
        this.carMapper = carMapper;
        this.rentOrderMapper = rentOrderMapper;
        this.userMapper = userMapper;
        this.employeeMapper = employeeMapper;
    }

    private static int asInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Number n) return n.intValue();
        return Integer.parseInt(String.valueOf(value));
    }

    private static double asDouble(Object value) {
        if (value == null) return 0.0;
        if (value instanceof Number n) return n.doubleValue();
        return Double.parseDouble(String.valueOf(value));
    }

    @Override
    public DashboardStatsVO getDashboardStats() {
        DashboardStatsVO stats = new DashboardStatsVO();

        // 获取车辆统计
        Map<String, Object> carStats = carMapper.getCarStatistics();
        stats.setTotalCars(asInt(carStats.get("total")));
        stats.setAvailableCars(asInt(carStats.get("available")));
        stats.setRentedCars(asInt(carStats.get("rented")));

        // 获取订单统计
        Map<String, Object> orderStats = rentOrderMapper.getOrderStatistics();
        stats.setTotalOrders(asInt(orderStats.get("total")));
        stats.setActiveOrders(asInt(orderStats.get("active")));

        // 获取用户统计
        Integer totalUsers = userMapper.getTotalUserCount();
        stats.setTotalUsers(totalUsers != null ? totalUsers : 0);

        // 获取员工统计
        Integer totalEmployees = employeeMapper.getTotalEmployeeCount();
        stats.setTotalEmployees(totalEmployees != null ? totalEmployees : 0);

        // 计算订单完成率
        int completedOrders = asInt(orderStats.get("completed"));
        Integer totalOrders = stats.getTotalOrders();
        if (totalOrders > 0) {
            double completionRate = (double) completedOrders / totalOrders * 100;
            stats.setCompletionRate(completionRate);
        }

        // 获取今日营收
        Double todayRevenue = rentOrderMapper.getTodayRevenue();
        stats.setTodayRevenue(todayRevenue != null ? todayRevenue : 0.0);

        return stats;
    }

    @Override
    public RentOrderStatsVO getOrderStats() {
        RentOrderStatsVO stats = new RentOrderStatsVO();
        LocalDate today = LocalDate.now();

        // 今日订单数
        Integer todayOrders = rentOrderMapper.getOrdersByDate(today);
        stats.setTodayOrders(todayOrders != null ? todayOrders : 0);

        // 本周订单数
        Integer weekOrders = rentOrderMapper.getOrdersBetweenDates(
            today.minusDays(6), today);
        stats.setWeekOrders(weekOrders != null ? weekOrders : 0);

        // 本月订单数
        Integer monthOrders = rentOrderMapper.getOrdersByMonth(today.getMonthValue(), today.getYear());
        stats.setMonthOrders(monthOrders != null ? monthOrders : 0);

        // 订单状态统计
        Map<String, Object> statusStats = rentOrderMapper.getOrderStatusStatistics();
        RentOrderStatsVO.OrderStatusStats status = new RentOrderStatsVO.OrderStatusStats();
        status.setPending(asInt(statusStats.get("pending")));
        status.setOngoing(asInt(statusStats.get("ongoing")));
        status.setCompleted(asInt(statusStats.get("completed")));
        status.setCancelled(asInt(statusStats.get("cancelled")));
        stats.setStatusStats(status);

        // 获取每日订单趋势（最近7天）
        List<Map<String, Object>> dailyTrendRaw = rentOrderMapper.getDailyOrderTrend(7);
        List<Integer> dailyTrend = new ArrayList<>();
        for (Map<String, Object> trend : dailyTrendRaw) {
            dailyTrend.add(((Number) trend.get("count")).intValue());
        }
        stats.setDailyOrderTrend(dailyTrend);

        return stats;
    }

    @Override
    public CarStatsVO getCarStats() {
        CarStatsVO stats = new CarStatsVO();

        // 获取车辆基础统计
        Map<String, Object> carStats = carMapper.getCarStatistics();
        stats.setTotalCars(asInt(carStats.get("total")));
        stats.setAvailableCars(asInt(carStats.get("available")));
        stats.setRentedCars(asInt(carStats.get("rented")));
        stats.setMaintenanceCars(asInt(carStats.get("maintenance")));

        // 计算使用率
        Integer total = stats.getTotalCars();
        Integer rented = stats.getRentedCars();
        if (total > 0) {
            double utilizationRate = (double) rented / total * 100;
            stats.setUtilizationRate(utilizationRate);
        }

        // 获取车辆类型分布
        List<Map<String, Object>> typeStats = carMapper.getCarTypeStatistics();
        List<CarStatsVO.CarTypeStats> carTypeStats = new ArrayList<>();
        for (Map<String, Object> typeStat : typeStats) {
            CarStatsVO.CarTypeStats type = new CarStatsVO.CarTypeStats();
            type.setCarType((String) typeStat.get("carType"));
            type.setCount(asInt(typeStat.get("count")));
            Integer totalCount = stats.getTotalCars();
            if (totalCount > 0) {
                double percentage = (double) type.getCount() / totalCount * 100;
                type.setPercentage(percentage);
            }
            carTypeStats.add(type);
        }
        stats.setCarTypeStats(carTypeStats);

        // 获取品牌分布
        List<Map<String, Object>> brandStats = carMapper.getCarBrandStatistics();
        List<CarStatsVO.CarBrandStats> brandStatsList = new ArrayList<>();
        for (Map<String, Object> brandStat : brandStats) {
            CarStatsVO.CarBrandStats brand = new CarStatsVO.CarBrandStats();
            brand.setBrandName((String) brandStat.get("brandName"));
            brand.setCount(asInt(brandStat.get("count")));
            Integer totalCount = stats.getTotalCars();
            if (totalCount > 0) {
                double percentage = (double) brand.getCount() / totalCount * 100;
                brand.setPercentage(percentage);
            }
            brandStatsList.add(brand);
        }
        stats.setBrandStats(brandStatsList);

        return stats;
    }

    @Override
    public Double getTodayRevenue() {
        Double revenue = rentOrderMapper.getTodayRevenue();
        return revenue != null ? revenue : 0.0;
    }

    @Override
    public Integer getActiveOrderCount() {
        Map<String, Object> orderStats = rentOrderMapper.getOrderStatistics();
        return asInt(orderStats.get("active"));
    }

    @Override
    public Integer getAvailableCarCount() {
        Map<String, Object> carStats = carMapper.getCarStatistics();
        return asInt(carStats.get("available"));
    }
}