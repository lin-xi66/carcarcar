package com.carrental.backend.mapper;

import com.carrental.backend.entity.MangerAccount;
import org.apache.ibatis.annotations.*;

@Mapper
public interface MangerAccountMapper {

    @Select("""
        SELECT id, employee_id, login_account, login_password, privilege
        FROM manger_account
        WHERE login_account = #{account} AND privilege = #{privilege}
        LIMIT 1
        """)
    MangerAccount selectByAccountAndPrivilege(
        @Param("account") String account,
        @Param("privilege") Integer privilege
    );

    @Select("SELECT * FROM manger_account WHERE id = #{id}")
    MangerAccount selectById(@Param("id") Integer id);

    @Select("SELECT * FROM manger_account WHERE login_account = #{account}")
    MangerAccount selectByAccount(@Param("account") String account);

    @Insert("""
        INSERT INTO manger_account (employee_id, login_account, login_password, privilege)
        VALUES (#{employeeId}, #{loginAccount}, #{loginPassword}, #{privilege})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(MangerAccount account);

    @Update("""
        UPDATE manger_account
        SET login_account = #{loginAccount},
            login_password = #{loginPassword},
            privilege = #{privilege}
        WHERE id = #{id}
        """)
    void updateById(MangerAccount account);

    @Delete("DELETE FROM manger_account WHERE id = #{id}")
    void deleteById(@Param("id") Integer id);
}
