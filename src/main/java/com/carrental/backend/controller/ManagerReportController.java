package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.vo.MonthlyReportVO;
import com.carrental.backend.vo.PopularCarsVO;
import com.carrental.backend.vo.RentalTrendVO;
import com.carrental.backend.service.ManagerReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/reports")
@CrossOrigin(origins = "*")
public class ManagerReportController {

    private final ManagerReportService reportService;

    public ManagerReportController(ManagerReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public ApiResponse<MonthlyReportVO> getMonthlyReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") String yearMonth) {
        return ApiResponse.success(reportService.getMonthlyReport(yearMonth));
    }

    @GetMapping("/popular-cars")
    public ApiResponse<List<PopularCarsVO>> getPopularCars(
            @RequestParam(defaultValue = "30") int days) {
        return ApiResponse.success(reportService.getPopularCars(days));
    }

    @GetMapping("/rental-trend")
    public ApiResponse<RentalTrendVO> getRentalTrend(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return ApiResponse.success(reportService.getRentalTrend(startDate, endDate));
    }

    @GetMapping("/revenue-chart")
    public ApiResponse<List<Map<String, Object>>> getRevenueChart(
            @RequestParam(defaultValue = "30") int days) {
        return ApiResponse.success(reportService.getRevenueChart(days));
    }
}