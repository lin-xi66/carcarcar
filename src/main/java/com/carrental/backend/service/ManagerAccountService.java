package com.carrental.backend.service;

import com.carrental.backend.dto.ManagerAccountCreateRequest;
import com.carrental.backend.entity.MangerAccount;

public interface ManagerAccountService {

    MangerAccount createManagerAccount(Long employeeId, ManagerAccountCreateRequest request);

    MangerAccount updateManagerAccount(Long employeeId, Integer accountId, ManagerAccountCreateRequest request);

    void deleteManagerAccount(Long employeeId, Integer accountId);
}