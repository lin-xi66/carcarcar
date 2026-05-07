package com.carrental.backend.service.impl;

import com.carrental.backend.entity.User;
import com.carrental.backend.exception.BusinessException;
import com.carrental.backend.mapper.UserMapper;
import com.carrental.backend.service.UserService;
import com.carrental.backend.vo.UserProfileVO;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserProfileVO getProfileByUserId(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        UserProfileVO profile = new UserProfileVO();
        profile.setUserId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setPhone(user.getPhone());
        profile.setEmail("暂无邮箱信息");
        profile.setAvatarText(buildAvatarText(user.getUsername()));
        return profile;
    }

    private String buildAvatarText(String username) {
        if (username == null || username.isBlank()) {
            return "U";
        }

        return username.substring(0, 1);
    }
}
