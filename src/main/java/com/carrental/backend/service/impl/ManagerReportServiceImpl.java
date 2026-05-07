package com.carrental.backend.service.impl;

import com.carrental.backend.mapper.RentOrderMapper;
import com.carrental.backend.mapper.CarMapper;
import com.carrental.backend.mapper.UserMapper;
import com.carrental.backend.service.ManagerReportService;
import com.carrental.backend.vo.MonthlyReportVO;
import com.carrental.backend.vo.PopularCarsVO;
import com.carrental.backend.vo.RentalTrendVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ManagerReportServiceImpl implements ManagerReportService {

    private final RentOrderMapper rentOrderMapper;
    private final CarMapper carMapper;
    private final UserMapper userMapper;

    public ManagerReportServiceImpl(RentOrderMapper rentOrderMapper, CarMapper carMapper, UserMapper userMapper) {
        this.rentOrderMapper = rentOrderMapper;
        this.carMapper = carMapper;
        this.userMapper = userMapper;
    }

    private static double asDouble(Object value) {
        if (value == null) return 0.0;
        if (value instanceof Number n) return n.doubleValue();
        return Double.parseDouble(String.valueOf(value));
    }

    @Override
    public MonthlyReportVO getMonthlyReport(String yearMonth) {
        MonthlyReportVO report = new MonthlyReportVO();
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));

        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();

        // 获取月度订单统计
        Map<String, Object> orderStats = rentOrderMapper.getMonthlyOrdersStats(startDate, endDate);
        Object totalOrdersValue = orderStats.get("total");
        report.setTotalOrders(totalOrdersValue instanceof Number n ? n.intValue() : 0);
        report.setTotalRevenue(asDouble(orderStats.get("revenue")));

        // 计算平均日营收和平均订单金额
        Integer daysInMonth = ym.lengthOfMonth();
        Double totalRevenue = report.getTotalRevenue();
        Integer totalOrders = report.getTotalOrders();

        if (daysInMonth > 0) {
            report.setAvgDailyRevenue(totalRevenue / daysInMonth);
        }
        if (totalOrders > 0) {
            report.setAvgOrderAmount(totalRevenue / totalOrders);
        }

        // 获取新客户和回头客
        Map<String, Object> customerStats = rentOrderMapper.getMonthlyCustomerStats(startDate, endDate);
        Object newCustomersValue = customerStats.get("new");
        report.setNewCustomers(newCustomersValue instanceof Number n ? n.intValue() : 0);
        Object returningCustomersValue = customerStats.get("returning");
        report.setReturningCustomers(returningCustomersValue instanceof Number n ? n.intValue() : 0);

        // 设置车辆类型统计
        MonthlyReportVO.CarTypeStats carTypeStats = new MonthlyReportVO.CarTypeStats();
        Map<String, Object> typeStats = rentOrderMapper.getMonthlyCarTypeStats(startDate, endDate);
        Object economyValue = typeStats.get("economy");
        carTypeStats.setEconomy(economyValue instanceof Number n ? n.intValue() : 0);
        Object suvValue = typeStats.get("suv");
        carTypeStats.setSuv(suvValue instanceof Number n ? n.intValue() : 0);
        Object luxuryValue = typeStats.get("luxury");
        carTypeStats.setLuxury(luxuryValue instanceof Number n ? n.intValue() : 0);
        Object mpvValue = typeStats.get("mpv");
        carTypeStats.setMpv(mpvValue instanceof Number n ? n.intValue() : 0);
        report.setCarTypeStats(carTypeStats);

        // 设置分店统计
        MonthlyReportVO.BranchStats branchStats = new MonthlyReportVO.BranchStats();
        Map<String, Object> branchStatsData = rentOrderMapper.getMonthlyBranchStats(startDate, endDate);
        Object downtownValue = branchStatsData.get("downtown");
        branchStats.setDowntown(downtownValue instanceof Number n ? n.intValue() : 0);
        Object airportValue = branchStatsData.get("airport");
        branchStats.setAirport(airportValue instanceof Number n ? n.intValue() : 0);
        Object railwayValue = branchStatsData.get("railway");
        branchStats.setRailway(railwayValue instanceof Number n ? n.intValue() : 0);
        report.setBranchStats(branchStats);

        report.setMonth(yearMonth);
        return report;
    }

    @Override
    public List<PopularCarsVO> getPopularCars(int days) {
        List<Map<String, Object>> popularCarData = rentOrderMapper.getPopularCarsData(days);

        return popularCarData.stream().map(data -> {
            PopularCarsVO car = new PopularCarsVO();
            Object carId = data.get("car_id");
            if (carId instanceof Number n) car.setCarId(n.longValue());
            car.setBrand((String) data.get("brand"));
            car.setModel((String) data.get("model"));
            car.setPlateNumber((String) data.get("plate_number"));
            car.setCarType((String) data.get("car_type"));
            Object dailyRent = data.get("daily_rent");
            if (dailyRent instanceof Number n) car.setDailyRent(n.doubleValue());
            Object rentCount = data.get("rent_count");
            if (rentCount instanceof Number n) car.setRentCount(n.intValue());
            Object revenue = data.get("revenue");
            if (revenue instanceof Number n) car.setRevenue(n.doubleValue());
            car.setPhotoUrl((String) data.get("photo_url"));
            return car;
        }).collect(Collectors.toList());
    }

    @Override
    public RentalTrendVO getRentalTrend(LocalDate startDate, LocalDate endDate) {
        RentalTrendVO trendVO = new RentalTrendVO();

        // 获取日度数据
        List<Map<String, Object>> dailyData = rentOrderMapper.getRentalTrendDailyData(startDate, endDate);
        trendVO.setDailyData(dailyData);

        // 获取周度数据
        List<Map<String, Object>> weeklyData = rentOrderMapper.getRentalTrendWeeklyData(startDate, endDate);
        trendVO.setWeeklyData(weeklyData);

        // 获取月度数据
        List<Map<String, Object>> monthlyData = rentOrderMapper.getRentalTrendMonthlyData(startDate, endDate);
        trendVO.setMonthlyData(monthlyData);

        // 分析趋势
        RentalTrendVO.TrendAnalysis analysis = new RentalTrendVO.TrendAnalysis();
        analysis.setGrowthRate(calculateGrowthRate(dailyData));
        analysis.setTrend(determineTrend(dailyData));
        analysis.setPeakDayRevenue(findPeakDayRevenue(dailyData));
        analysis.setAverageDailyRevenue(calculateAverageDailyRevenue(dailyData));
        analysis.setPeakSeason(determinePeakSeason(monthlyData));
        trendVO.setAnalysis(analysis);

        return trendVO;
    }

    @Override
    public List<Map<String, Object>> getRevenueChart(int days) {
        return rentOrderMapper.getRevenueChartData(days);
    }

    private double calculateGrowthRate(List<Map<String, Object>> data) {
        if (data.size() < 2) return 0;

        // 计算最近7天和前7天的增长率
        int midPoint = data.size() / 2;
        double recentWeek = data.subList(Math.max(0, data.size() - 7), data.size())
                               .stream()
                               .mapToDouble(d -> asDouble(d.get("revenue")))
                               .sum();

        double previousWeek = data.subList(Math.max(0, midPoint - 7), midPoint)
                                .stream()
                                .mapToDouble(d -> asDouble(d.get("revenue")))
                                .sum();

        if (previousWeek == 0) return recentWeek > 0 ? 100 : 0;
        return (recentWeek - previousWeek) / previousWeek * 100;
    }

    private String determineTrend(List<Map<String, Object>> data) {
        if (data.size() < 3) return "stable";

        // 简单的趋势判断
        int upCount = 0;
        int downCount = 0;

        for (int i = 1; i < data.size(); i++) {
            double current = asDouble(data.get(i).get("revenue"));
            double previous = asDouble(data.get(i - 1).get("revenue"));

            if (current > previous) upCount++;
            else if (current < previous) downCount++;
        }

        if (upCount > downCount * 1.5) return "rising";
        if (downCount > upCount * 1.5) return "falling";
        return "stable";
    }

    private double findPeakDayRevenue(List<Map<String, Object>> data) {
        return data.stream()
                  .mapToDouble(d -> asDouble(d.get("revenue")))
                  .max()
                  .orElse(0);
    }

    private double calculateAverageDailyRevenue(List<Map<String, Object>> data) {
        if (data.isEmpty()) return 0;
        return data.stream()
                  .mapToDouble(d -> asDouble(d.get("revenue")))
                  .average()
                  .orElse(0);
    }

    private String determinePeakSeason(List<Map<String, Object>> data) {
        // 简单的旺季判断，可以根据实际需求优化
        if (data.isEmpty()) return "无数据";

        double avgRevenue = data.stream()
                              .mapToDouble(d -> asDouble(d.get("revenue")))
                              .average()
                              .orElse(0);

        double maxRevenue = findPeakDayRevenue(data);
        if (maxRevenue > avgRevenue * 1.5) {
            return "旺季";
        }
        return "平季";
    }
}
