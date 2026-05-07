package com.carrental.backend.service;

import com.carrental.backend.vo.UserProfileVO;

public interface UserService {

    UserProfileVO getProfileByUserId(Long userId);
}
