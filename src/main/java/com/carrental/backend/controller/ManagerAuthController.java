package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.dto.LoginRequest;
import com.carrental.backend.service.RoleAuthService;
import com.carrental.backend.vo.StaffLoginVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/manager-auth")
public class ManagerAuthController {

    private final RoleAuthService roleAuthService;

    public ManagerAuthController(RoleAuthService roleAuthService) {
        this.roleAuthService = roleAuthService;
    }

    @PostMapping("/login")
    public ApiResponse<StaffLoginVO> login(@RequestBody LoginRequest request) {
        return ApiResponse.success("管理员登录成功", roleAuthService.loginManager(request));
    }
}
