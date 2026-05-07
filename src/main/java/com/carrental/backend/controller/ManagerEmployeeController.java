package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.dto.EmployeeCreateRequest;
import com.carrental.backend.dto.EmployeeUpdateRequest;
import com.carrental.backend.dto.ManagerAccountCreateRequest;
import com.carrental.backend.entity.Employee;
import com.carrental.backend.entity.MangerAccount;
import com.carrental.backend.service.EmployeeService;
import com.carrental.backend.service.ManagerAccountService;
import com.carrental.backend.vo.EmployeeProfileVO;
import com.carrental.backend.vo.StaffLoginVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manager/employees")
public class ManagerEmployeeController {

    private final EmployeeService employeeService;
    private final ManagerAccountService managerAccountService;

    public ManagerEmployeeController(EmployeeService employeeService, ManagerAccountService managerAccountService) {
        this.employeeService = employeeService;
        this.managerAccountService = managerAccountService;
    }

    @GetMapping
    public ApiResponse<List<EmployeeProfileVO>> getAllEmployees() {
        return ApiResponse.success(employeeService.getAllEmployees());
    }

    @GetMapping("/{employeeId}")
    public ApiResponse<EmployeeProfileVO> getEmployeeById(@PathVariable Long employeeId) {
        return ApiResponse.success(employeeService.getEmployeeProfile(employeeId));
    }

    @PostMapping
    public ApiResponse<EmployeeProfileVO> createEmployee(
            @RequestBody EmployeeCreateRequest request) {
        return ApiResponse.success(employeeService.createEmployee(request));
    }

    @PutMapping("/{employeeId}")
    public ApiResponse<EmployeeProfileVO> updateEmployee(
            @PathVariable Long employeeId,
            @RequestBody EmployeeUpdateRequest request) {
        return ApiResponse.success(employeeService.updateEmployee(employeeId, request));
    }

    @DeleteMapping("/{employeeId}")
    public ApiResponse<String> deleteEmployee(@PathVariable Long employeeId) {
        employeeService.deleteEmployee(employeeId);
        return ApiResponse.success("员工删除成功");
    }

    @PostMapping("/{employeeId}/account")
    public ApiResponse<MangerAccount> createEmployeeAccount(
            @PathVariable Long employeeId,
            @RequestBody ManagerAccountCreateRequest request) {
        return ApiResponse.success(managerAccountService.createManagerAccount(employeeId, request));
    }

    @PutMapping("/{employeeId}/account/{accountId}")
    public ApiResponse<MangerAccount> updateEmployeeAccount(
            @PathVariable Long employeeId,
            @PathVariable Integer accountId,
            @RequestBody ManagerAccountCreateRequest request) {
        return ApiResponse.success(managerAccountService.updateManagerAccount(employeeId, accountId, request));
    }

    @DeleteMapping("/{employeeId}/account/{accountId}")
    public ApiResponse<String> deleteEmployeeAccount(
            @PathVariable Long employeeId,
            @PathVariable Integer accountId) {
        managerAccountService.deleteManagerAccount(employeeId, accountId);
        return ApiResponse.success("员工账号删除成功");
    }
}