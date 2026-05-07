package com.carrental.backend.service;

import com.carrental.backend.dto.EmployeeCreateRequest;
import com.carrental.backend.dto.EmployeeUpdateRequest;
import com.carrental.backend.vo.EmployeeProfileVO;

import java.util.List;

public interface EmployeeService {

    EmployeeProfileVO getEmployeeProfile(Long employeeId);

    List<EmployeeProfileVO> getAllEmployees();

    EmployeeProfileVO createEmployee(EmployeeCreateRequest request);

    EmployeeProfileVO updateEmployee(Long id, EmployeeUpdateRequest request);

    void deleteEmployee(Long id);
}
