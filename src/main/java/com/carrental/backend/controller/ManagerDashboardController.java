package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.vo.DashboardStatsVO;
import com.carrental.backend.vo.RentOrderStatsVO;
import com.carrental.backend.vo.CarStatsVO;
import com.carrental.backend.service.ManagerDashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/manager/dashboard")
@CrossOrigin(origins = "*")
public class ManagerDashboardController {

    private final ManagerDashboardService dashboardService;

    public ManagerDashboardController(ManagerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public ApiResponse<DashboardStatsVO> getDashboardStats() {
        return ApiResponse.success(dashboardService.getDashboardStats());
    }

    @GetMapping("/orders/stats")
    public ApiResponse<RentOrderStatsVO> getOrderStats() {
        return ApiResponse.success(dashboardService.getOrderStats());
    }

    @GetMapping("/cars/stats")
    public ApiResponse<CarStatsVO> getCarStats() {
        return ApiResponse.success(dashboardService.getCarStats());
    }

    @GetMapping("/revenue")
    public ApiResponse<Double> getTodayRevenue() {
        return ApiResponse.success(dashboardService.getTodayRevenue());
    }

    @GetMapping("/active-orders")
    public ApiResponse<Integer> getActiveOrderCount() {
        return ApiResponse.success(dashboardService.getActiveOrderCount());
    }

    @GetMapping("/available-cars")
    public ApiResponse<Integer> getAvailableCarCount() {
        return ApiResponse.success(dashboardService.getAvailableCarCount());
    }
}