package com.carrental.backend.mapper;

import com.carrental.backend.entity.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserAccountMapper {

    @Select("""
        SELECT id, user_id, login_account, login_password
        FROM user_account
        WHERE login_account = #{account}
        LIMIT 1
        """)
    UserAccount selectByLoginAccount(@Param("account") String account);
}
