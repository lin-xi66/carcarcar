package com.carrental.backend.service.impl;

import com.carrental.backend.dto.LoginRequest;
import com.carrental.backend.entity.User;
import com.carrental.backend.entity.UserAccount;
import com.carrental.backend.exception.BusinessException;
import com.carrental.backend.mapper.UserAccountMapper;
import com.carrental.backend.mapper.UserMapper;
import com.carrental.backend.service.AuthService;
import com.carrental.backend.vo.LoginUserVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserAccountMapper userAccountMapper;
    private final UserMapper userMapper;

    public AuthServiceImpl(UserAccountMapper userAccountMapper, UserMapper userMapper) {
        this.userAccountMapper = userAccountMapper;
        this.userMapper = userMapper;
    }

    @Override
    public LoginUserVO login(LoginRequest request) {
        if (request == null
            || !StringUtils.hasText(request.getAccount())
            || !StringUtils.hasText(request.getPassword())) {
            throw new BusinessException("账号和密码不能为空");
        }

        UserAccount userAccount = userAccountMapper.selectByLoginAccount(request.getAccount().trim());
        if (userAccount == null) {
            throw new BusinessException(401, "账号或密码错误");
        }

        if (!request.getPassword().equals(userAccount.getLoginPassword())) {
            throw new BusinessException(401, "账号或密码错误");
        }

        User user = userMapper.selectById(userAccount.getUserId());
        if (user == null) {
            throw new BusinessException(404, "未找到对应的用户信息");
        }

        LoginUserVO loginUser = new LoginUserVO();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPhone(user.getPhone());
        loginUser.setEmail("暂无邮箱信息");
        loginUser.setAvatarText(buildAvatarText(user.getUsername(), request.getAccount()));
        return loginUser;
    }

    private String buildAvatarText(String username, String account) {
        if (StringUtils.hasText(username)) {
            return username.substring(0, 1);
        }

        return account.substring(0, 1).toUpperCase();
    }
}
