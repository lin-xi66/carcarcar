package com.carrental.backend.service.impl;

import com.carrental.backend.dto.LoginRequest;
import com.carrental.backend.entity.Employee;
import com.carrental.backend.entity.MangerAccount;
import com.carrental.backend.exception.BusinessException;
import com.carrental.backend.mapper.EmployeeMapper;
import com.carrental.backend.mapper.MangerAccountMapper;
import com.carrental.backend.service.RoleAuthService;
import com.carrental.backend.vo.StaffLoginVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RoleAuthServiceImpl implements RoleAuthService {

    private static final int MANAGER_PRIVILEGE = 1;
    private static final int EMPLOYEE_PRIVILEGE = 2;

    private final MangerAccountMapper mangerAccountMapper;
    private final EmployeeMapper employeeMapper;

    public RoleAuthServiceImpl(MangerAccountMapper mangerAccountMapper, EmployeeMapper employeeMapper) {
        this.mangerAccountMapper = mangerAccountMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public StaffLoginVO loginManager(LoginRequest request) {
        return loginByPrivilege(request, MANAGER_PRIVILEGE, "admin");
    }

    @Override
    public StaffLoginVO loginEmployee(LoginRequest request) {
        return loginByPrivilege(request, EMPLOYEE_PRIVILEGE, "staff");
    }

    private StaffLoginVO loginByPrivilege(LoginRequest request, int privilege, String role) {
        if (request == null
            || !StringUtils.hasText(request.getAccount())
            || !StringUtils.hasText(request.getPassword())) {
            throw new BusinessException("账号和密码不能为空");
        }

        String account = request.getAccount().trim();
        MangerAccount mangerAccount = mangerAccountMapper.selectByAccountAndPrivilege(account, privilege);
        if (mangerAccount == null || !request.getPassword().equals(mangerAccount.getLoginPassword())) {
            throw new BusinessException(401, "账号、密码或权限不正确");
        }

        Employee employee = employeeMapper.selectById(Long.valueOf(mangerAccount.getEmployeeId()));
        if (employee == null) {
            throw new BusinessException(404, "未找到对应员工信息");
        }

        StaffLoginVO loginVO = new StaffLoginVO();
        loginVO.setEmployeeId(employee.getId());
        loginVO.setName(employee.getName());
        loginVO.setPhone(employee.getPhone());
        loginVO.setPosition(employee.getPosition());
        loginVO.setRole(role);
        loginVO.setAvatarText(buildAvatarText(employee.getName(), account));
        return loginVO;
    }

    private String buildAvatarText(String name, String account) {
        if (StringUtils.hasText(name)) {
            return name.substring(0, 1);
        }

        return account.substring(0, 1).toUpperCase();
    }
}
