package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.service.EmployeeService;
import com.carrental.backend.vo.EmployeeProfileVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/{employeeId}/profile")
    public ApiResponse<EmployeeProfileVO> getProfile(@PathVariable Long employeeId) {
        return ApiResponse.success(employeeService.getEmployeeProfile(employeeId));
    }
}
