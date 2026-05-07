package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.mapper.UserMapper;
import com.carrental.backend.vo.ManagerUserListItemVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manager/users")
@CrossOrigin(origins = "*")
public class ManagerUserController {

    private final UserMapper userMapper;

    public ManagerUserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @GetMapping("/list")
    public ApiResponse<List<ManagerUserListItemVO>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword
    ) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, size);
        int offset = (safePage - 1) * safeSize;
        String kw = keyword == null ? null : keyword.trim();
        return ApiResponse.success(userMapper.selectManagerUserList(offset, safeSize, kw));
    }
}

