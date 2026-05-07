package com.carrental.backend.service.impl;

import com.carrental.backend.dto.EmployeeCreateRequest;
import com.carrental.backend.dto.EmployeeUpdateRequest;
import com.carrental.backend.entity.Employee;
import com.carrental.backend.exception.BusinessException;
import com.carrental.backend.mapper.EmployeeMapper;
import com.carrental.backend.service.EmployeeService;
import com.carrental.backend.vo.EmployeeProfileVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    @Override
    public EmployeeProfileVO getEmployeeProfile(Long employeeId) {
        EmployeeProfileVO profile = employeeMapper.selectProfileById(employeeId);
        if (profile == null) {
            throw new BusinessException(404, "员工不存在");
        }
        return profile;
    }

    @Override
    public List<EmployeeProfileVO> getAllEmployees() {
        return employeeMapper.selectAllProfiles();
    }

    @Override
    @Transactional
    public EmployeeProfileVO createEmployee(EmployeeCreateRequest request) {
        checkEmployeeNoUnique(request.getEmpNo());

        Employee employee = new Employee();
        employee.setEmpNo(request.getEmpNo());
        employee.setName(request.getName());
        employee.setPosition(request.getPosition());
        employee.setPhone(request.getPhone());
        employee.setBranchId(request.getBranchId());
        employee.setStatus(0);

        employeeMapper.insert(employee);
        return getEmployeeProfile(employee.getId());
    }

    @Override
    @Transactional
    public EmployeeProfileVO updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee employee = employeeMapper.selectById(id);
        if (employee == null) {
            throw new BusinessException(404, "员工不存在");
        }

        if (request.getName() != null) {
            employee.setName(request.getName());
        }
        if (request.getPosition() != null) {
            employee.setPosition(request.getPosition());
        }
        if (request.getPhone() != null) {
            employee.setPhone(request.getPhone());
        }
        if (request.getBranchId() != null) {
            employee.setBranchId(request.getBranchId());
        }

        employeeMapper.updateById(employee);
        return getEmployeeProfile(id);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = employeeMapper.selectById(id);
        if (employee == null) {
            throw new BusinessException(404, "员工不存在");
        }
        employeeMapper.softDeleteById(id);
    }

    private void checkEmployeeNoUnique(String empNo) {
        if (employeeMapper.selectByEmpNo(empNo) != null) {
            throw new BusinessException(400, "工号已存在");
        }
    }
}
