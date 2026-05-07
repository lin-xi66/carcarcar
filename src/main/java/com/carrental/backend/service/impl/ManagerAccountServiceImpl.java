package com.carrental.backend.service.impl;

import com.carrental.backend.dto.ManagerAccountCreateRequest;
import com.carrental.backend.entity.Employee;
import com.carrental.backend.entity.MangerAccount;
import com.carrental.backend.exception.BusinessException;
import com.carrental.backend.mapper.EmployeeMapper;
import com.carrental.backend.mapper.MangerAccountMapper;
import com.carrental.backend.service.ManagerAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManagerAccountServiceImpl implements ManagerAccountService {

    private final EmployeeMapper employeeMapper;
    private final MangerAccountMapper mangerAccountMapper;

    public ManagerAccountServiceImpl(EmployeeMapper employeeMapper, MangerAccountMapper mangerAccountMapper) {
        this.employeeMapper = employeeMapper;
        this.mangerAccountMapper = mangerAccountMapper;
    }

    @Override
    @Transactional
    public MangerAccount createManagerAccount(Long employeeId, ManagerAccountCreateRequest request) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new BusinessException(404, "员工不存在");
        }

        checkAccountUnique(request.getLoginAccount());

        MangerAccount account = new MangerAccount();
        account.setEmployeeId(employeeId.intValue());
        account.setLoginAccount(request.getLoginAccount());
        account.setLoginPassword(request.getLoginPassword());
        account.setPrivilege(request.getPrivilege());

        mangerAccountMapper.insert(account);
        return account;
    }

    @Override
    @Transactional
    public MangerAccount updateManagerAccount(Long employeeId, Integer accountId, ManagerAccountCreateRequest request) {
        MangerAccount account = mangerAccountMapper.selectById(accountId);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        if (account.getEmployeeId() != employeeId.intValue()) {
            throw new BusinessException(403, "无权修改此账号");
        }

        if (!account.getLoginAccount().equals(request.getLoginAccount())) {
            checkAccountUnique(request.getLoginAccount());
        }

        account.setLoginAccount(request.getLoginAccount());
        account.setLoginPassword(request.getLoginPassword());
        account.setPrivilege(request.getPrivilege());

        mangerAccountMapper.updateById(account);
        return account;
    }

    @Override
    @Transactional
    public void deleteManagerAccount(Long employeeId, Integer accountId) {
        MangerAccount account = mangerAccountMapper.selectById(accountId);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        if (account.getEmployeeId() != employeeId.intValue()) {
            throw new BusinessException(403, "无权删除此账号");
        }

        mangerAccountMapper.deleteById(accountId);
    }

    private void checkAccountUnique(String loginAccount) {
        if (mangerAccountMapper.selectByAccount(loginAccount) != null) {
            throw new BusinessException(400, "登录账号已存在");
        }
    }
}