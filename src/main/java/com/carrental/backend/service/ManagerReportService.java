package com.carrental.backend.service;

import com.carrental.backend.vo.MonthlyReportVO;
import com.carrental.backend.vo.PopularCarsVO;
import com.carrental.backend.vo.RentalTrendVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ManagerReportService {

    MonthlyReportVO getMonthlyReport(String yearMonth);

    List<PopularCarsVO> getPopularCars(int days);

    RentalTrendVO getRentalTrend(LocalDate startDate, LocalDate endDate);

    List<Map<String, Object>> getRevenueChart(int days);
}