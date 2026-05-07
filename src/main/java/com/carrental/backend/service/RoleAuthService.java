package com.carrental.backend.service;

import com.carrental.backend.dto.LoginRequest;
import com.carrental.backend.vo.StaffLoginVO;

public interface RoleAuthService {

    StaffLoginVO loginManager(LoginRequest request);

    StaffLoginVO loginEmployee(LoginRequest request);
}
