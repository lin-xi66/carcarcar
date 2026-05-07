package com.carrental.backend.service;

import com.carrental.backend.dto.LoginRequest;
import com.carrental.backend.vo.LoginUserVO;

public interface AuthService {

    LoginUserVO login(LoginRequest request);
}
