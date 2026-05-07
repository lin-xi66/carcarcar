package com.carrental.backend.mapper;

import com.carrental.backend.entity.User;
import com.carrental.backend.vo.ManagerUserListItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("""
        SELECT id, username, phone, id_card, driver_license, create_time
        FROM `user`
        WHERE id = #{userId}
        LIMIT 1
        """)
    User selectById(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM `user`")
    Integer getTotalUserCount();

    @Select("""
        <script>
        SELECT
            u.id AS user_id,
            u.username,
            u.phone,
            u.email,
            u.create_time,
            COUNT(r.id) AS order_count,
            IFNULL(SUM(r.total_amount), 0) AS total_amount
        FROM `user` u
        LEFT JOIN rentorder r ON r.user_id = u.id
        <where>
            <if test="keyword != null and keyword != ''">
                (u.username LIKE CONCAT('%', #{keyword}, '%')
                 OR u.phone LIKE CONCAT('%', #{keyword}, '%'))
            </if>
        </where>
        GROUP BY u.id, u.username, u.phone, u.email, u.create_time
        ORDER BY u.create_time DESC
        LIMIT #{offset}, #{size}
        </script>
        """)
    List<ManagerUserListItemVO> selectManagerUserList(@Param("offset") int offset,
                                                      @Param("size") int size,
                                                      @Param("keyword") String keyword);
}
