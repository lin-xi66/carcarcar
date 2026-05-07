package com.carrental.backend.mapper;

import com.carrental.backend.entity.User;
import com.carrental.backend.vo.RentOrderVO;
import com.carrental.backend.vo.ReturnRecordVO;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface RentOrderMapper {

    @Select("""
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            c.brand,
            c.model,
            c.plate_number,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            r.status,
            (SELECT cp.photo_url FROM carphoto cp
             WHERE cp.car_id = c.id ORDER BY cp.id LIMIT 1) AS photo_url
        FROM rentorder r
        LEFT JOIN car c ON c.id = r.car_id
        WHERE r.user_id = #{userId}
        ORDER BY r.rent_start_time DESC
        """)
    List<RentOrderVO> selectByUserId(@Param("userId") Long userId);

    @Select("""
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            r.user_id,
            u.username      AS customer_name,
            c.brand,
            c.model,
            c.plate_number,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            r.status,
            (SELECT cp.photo_url FROM carphoto cp
             WHERE cp.car_id = c.id ORDER BY cp.id LIMIT 1) AS photo_url
        FROM rentorder r
        LEFT JOIN car c  ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        WHERE r.status = #{status}
        ORDER BY r.rent_start_time ASC
        """)
    List<RentOrderVO> selectByStatus(@Param("status") Integer status);

    /**
     * 与员工相关的「已完结」订单：状态为已完成(3)，或已有还车登记（兼容库中 status 未同步为 3 的历史数据）。
     * 本人相关：订单经办 emp_id，或还车记录中的 emp_id。
     */
    @Select("""
        <script>
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            r.user_id,
            u.username      AS customer_name,
            c.brand,
            c.model,
            c.plate_number,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            CASE
                WHEN EXISTS (SELECT 1 FROM returnrecord rrx2 WHERE rrx2.order_id = r.id) THEN 3
                ELSE r.status
            END AS status,
            (SELECT cp.photo_url FROM carphoto cp
             WHERE cp.car_id = c.id ORDER BY cp.id LIMIT 1) AS photo_url
        FROM rentorder r
        LEFT JOIN car c ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        WHERE (
            r.status = 3
            OR EXISTS (SELECT 1 FROM returnrecord rrx WHERE rrx.order_id = r.id)
        )
          AND (
            (r.emp_id IS NOT NULL AND r.emp_id = #{empId})
            OR EXISTS (
                SELECT 1 FROM returnrecord rr
                WHERE rr.order_id = r.id AND rr.emp_id = #{empId}
            )
          )
        <if test="keyword != null and keyword != ''">
            AND (
                r.order_no LIKE CONCAT('%', #{keyword}, '%')
                OR IFNULL(c.plate_number, '') LIKE CONCAT('%', #{keyword}, '%')
                OR IFNULL(u.username, '') LIKE CONCAT('%', #{keyword}, '%')
            )
        </if>
        ORDER BY r.rent_end_time DESC
        LIMIT #{limit} OFFSET #{offset}
        </script>
        """)
    List<RentOrderVO> selectEmployeeCompletedOrders(@Param("empId") Long empId,
                                                    @Param("keyword") String keyword,
                                                    @Param("offset") int offset,
                                                    @Param("limit") int limit);

    @Select("""
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            r.user_id,
            r.emp_id        AS employee_id,
            e.name          AS employee_name,
            e.branch_id     AS branch_id,
            b.location      AS branch_location,
            u.username      AS customer_name,
            u.phone         AS customer_phone,
            c.brand,
            c.model,
            c.plate_number,
            c.daily_rent,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            r.status
        FROM rentorder r
        LEFT JOIN car c    ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        WHERE u.phone = #{phone} AND r.status = 2
        ORDER BY r.rent_start_time DESC
        LIMIT 1
        """)
    RentOrderVO selectLatestReturnByPhone(@Param("phone") String phone);

    @Select("""
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            r.user_id,
            r.emp_id        AS employee_id,
            e.name          AS employee_name,
            e.branch_id     AS branch_id,
            b.location      AS branch_location,
            u.username      AS customer_name,
            u.phone         AS customer_phone,
            c.brand,
            c.model,
            c.plate_number,
            c.daily_rent,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            r.status
        FROM rentorder r
        LEFT JOIN car c    ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        WHERE r.order_no = #{orderNo}
        LIMIT 1
        """)
    RentOrderVO selectByOrderNo(@Param("orderNo") String orderNo);

    @Select("""
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            r.user_id,
            r.emp_id        AS employee_id,
            e.name          AS employee_name,
            e.branch_id     AS branch_id,
            b.location      AS branch_location,
            u.username      AS customer_name,
            u.phone         AS customer_phone,
            c.brand,
            c.model,
            c.plate_number,
            c.daily_rent,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            r.status
        FROM rentorder r
        LEFT JOIN car c    ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        WHERE r.order_no = #{orderNo} AND r.status = 2
        LIMIT 1
        """)
    RentOrderVO selectReturnByOrderNo(@Param("orderNo") String orderNo);

    @Select("""
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            r.user_id,
            r.emp_id        AS employee_id,
            e.name          AS employee_name,
            e.branch_id     AS branch_id,
            b.location      AS branch_location,
            u.username      AS customer_name,
            u.phone         AS customer_phone,
            c.brand,
            c.model,
            c.plate_number,
            c.daily_rent,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            r.status
        FROM rentorder r
        LEFT JOIN car c    ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        LEFT JOIN employee e ON e.id = r.emp_id
        LEFT JOIN branch b ON b.id = e.branch_id
        WHERE r.id = #{orderId}
        LIMIT 1
        """)
    RentOrderVO selectById(@Param("orderId") Long orderId);

    @Select("""
        <script>
        SELECT
            r.id            AS order_id,
            r.order_no,
            r.car_id,
            r.user_id,
            u.username      AS customer_name,
            u.phone         AS customer_phone,
            c.brand,
            c.model,
            c.plate_number,
            c.daily_rent,
            r.rent_start_time,
            r.rent_end_time,
            r.total_amount,
            r.status
        FROM rentorder r
        LEFT JOIN car c    ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        WHERE 1=1
        <if test="status != null">
            AND r.status = #{status}
        </if>
        <if test="phone != null and phone != ''">
            AND u.phone = #{phone}
        </if>
        <if test="orderNo != null and orderNo != ''">
            AND r.order_no = #{orderNo}
        </if>
        ORDER BY r.rent_start_time DESC
        LIMIT #{offset}, #{size}
        </script>
        """)
    List<RentOrderVO> selectAll(@Param("offset") int offset, @Param("size") int size,
                              @Param("status") Integer status, @Param("phone") String phone,
                              @Param("orderNo") String orderNo);

    @Select("SELECT * FROM `user` WHERE id = #{userId}")
    User selectUserById(@Param("userId") Long userId);

    @Insert("""
        INSERT INTO rentorder (order_no, car_id, user_id, rent_start_time, rent_end_time,
                             total_amount, status, branch_id)
        VALUES (#{orderNo}, #{carId}, #{userId}, #{rentStartTime}, #{rentEndTime},
                #{totalAmount}, #{status}, #{branchId})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(RentOrderVO order);

    @Update("""
        UPDATE rentorder
        SET car_id = #{carId},
            user_id = #{userId},
            rent_start_time = #{rentStartTime},
            rent_end_time = #{rentEndTime},
            total_amount = #{totalAmount},
            status = #{status},
            branch_id = #{branchId}
        WHERE id = #{id}
        """)
    void updateById(RentOrderVO order);

    @Delete("DELETE FROM rentorder WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    @Update("UPDATE rentorder SET status = #{status} WHERE id = #{orderId}")
    void updateStatus(@Param("orderId") Long orderId, @Param("status") Integer status);

    @Insert("""
        INSERT INTO returnrecord (order_id, emp_id, return_time, mileage, damage_fee, overdue_days)
        SELECT id, emp_id, NOW(), #{mileage}, #{damageFee}, GREATEST(DATEDIFF(NOW(), rent_end_time), 0)
        FROM rentorder
        WHERE id = #{orderId}
        """)
    void insertReturnRecord(@Param("orderId") Long orderId,
                            @Param("mileage") Integer mileage,
                            @Param("damageFee") BigDecimal damageFee);

    @Select("""
        SELECT
            rr.id,
            rr.order_id AS order_id,
            r.order_no,
            r.car_id,
            c.brand,
            c.model,
            c.plate_number,
            r.user_id,
            u.username AS customer_name,
            u.phone AS customer_phone,
            rr.emp_id AS employee_id,
            e.name AS employee_name,
            rr.return_time,
            rr.mileage,
            rr.damage_fee,
            rr.overdue_days
        FROM returnrecord rr
        LEFT JOIN rentorder r ON r.id = rr.order_id
        LEFT JOIN car c ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        LEFT JOIN employee e ON e.id = rr.emp_id
        ORDER BY rr.return_time DESC
        LIMIT #{offset}, #{size}
        """)
    List<ReturnRecordVO> selectReturnRecords(@Param("offset") int offset, @Param("size") int size);

    /** 员工本人办理的还车记录（returnrecord.emp_id） */
    @Select("""
        <script>
        SELECT
            rr.id,
            rr.order_id AS order_id,
            r.order_no,
            r.car_id,
            c.brand,
            c.model,
            c.plate_number,
            r.user_id,
            u.username AS customer_name,
            u.phone AS customer_phone,
            rr.emp_id AS employee_id,
            e.name AS employee_name,
            rr.return_time,
            rr.mileage,
            rr.damage_fee,
            rr.overdue_days
        FROM returnrecord rr
        LEFT JOIN rentorder r ON r.id = rr.order_id
        LEFT JOIN car c ON c.id = r.car_id
        LEFT JOIN `user` u ON u.id = r.user_id
        LEFT JOIN employee e ON e.id = rr.emp_id
        WHERE rr.emp_id = #{empId}
        <if test="keyword != null and keyword != ''">
            AND (
                IFNULL(r.order_no, '') LIKE CONCAT('%', #{keyword}, '%')
                OR IFNULL(c.plate_number, '') LIKE CONCAT('%', #{keyword}, '%')
                OR IFNULL(u.username, '') LIKE CONCAT('%', #{keyword}, '%')
            )
        </if>
        ORDER BY rr.return_time DESC
        LIMIT #{limit} OFFSET #{offset}
        </script>
        """)
    List<ReturnRecordVO> selectEmployeeReturnRecords(@Param("empId") Long empId,
                                                    @Param("keyword") String keyword,
                                                    @Param("offset") int offset,
                                                    @Param("limit") int limit);

    // 订单统计
    @Select("""
        SELECT
            COUNT(*) as total,
            SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as pending,
            SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as active,
            SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as completed
        FROM rentorder
        """)
    Map<String, Object> getOrderStatistics();

    // 获取今日营收
    @Select("""
        SELECT IFNULL(SUM(total_amount), 0) as revenue
        FROM rentorder
        WHERE DATE(rent_start_time) = CURDATE()
          AND status IN (2, 3)
        """)
    Double getTodayRevenue();

    // 按日期查询订单数
    @Select("""
        SELECT COUNT(*) as count
        FROM rentorder
        WHERE DATE(rent_start_time) = #{date}
        """)
    Integer getOrdersByDate(@Param("date") LocalDate date);

    // 按日期范围查询订单数
    @Select("""
        SELECT COUNT(*) as count
        FROM rentorder
        WHERE DATE(rent_start_time) BETWEEN #{startDate} AND #{endDate}
        """)
    Integer getOrdersBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // 按月份查询订单数
    @Select("""
        SELECT COUNT(*) as count
        FROM rentorder
        WHERE MONTH(rent_start_time) = #{month}
          AND YEAR(rent_start_time) = #{year}
        """)
    Integer getOrdersByMonth(@Param("month") int month, @Param("year") int year);

    // 订单状态统计
    @Select("""
        SELECT
            SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as pending,
            SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as ongoing,
            SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as completed,
            0 as cancelled
        FROM rentorder
        """)
    Map<String, Object> getOrderStatusStatistics();

    // 获取每日订单趋势
    @Select("""
        SELECT COUNT(*) as count
        FROM rentorder
        WHERE DATE(rent_start_time) = DATE_SUB(CURDATE(), INTERVAL #{days} DAY)
        """)
    Integer getDailyOrderCount(@Param("days") int days);

    // 获取最近N天的订单趋势
    @Select("""
        SELECT DATE(rent_start_time) as date, COUNT(*) as count
        FROM rentorder
        WHERE rent_start_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY)
        GROUP BY DATE(rent_start_time)
        ORDER BY date
        """)
    List<Map<String, Object>> getDailyOrderTrend(@Param("days") int days);

    // 月度订单统计
    @Select("""
        SELECT
            COUNT(*) as total,
            SUM(total_amount) as revenue
        FROM rentorder
        WHERE DATE(rent_start_time) BETWEEN #{startDate} AND #{endDate}
          AND status IN (2, 3)
        """)
    Map<String, Object> getMonthlyOrdersStats(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // 月度客户统计
    @Select("""
        SELECT
            -- 本月下单用户数
            (SELECT COUNT(DISTINCT r.user_id)
             FROM rentorder r
             WHERE DATE(r.rent_start_time) BETWEEN #{startDate} AND #{endDate}) as all,
            -- 新客户：历史首单发生在本月
            (SELECT COUNT(*)
             FROM (
                 SELECT r.user_id, MIN(DATE(r.rent_start_time)) AS first_date
                 FROM rentorder r
                 GROUP BY r.user_id
             ) t
             WHERE t.first_date BETWEEN #{startDate} AND #{endDate}) as new,
            -- 回头客：本月下单且本月之前有过订单
            (SELECT COUNT(DISTINCT r.user_id)
             FROM rentorder r
             WHERE DATE(r.rent_start_time) BETWEEN #{startDate} AND #{endDate}
               AND EXISTS (
                   SELECT 1 FROM rentorder r2
                   WHERE r2.user_id = r.user_id
                     AND DATE(r2.rent_start_time) < #{startDate}
               )
            ) as returning
        """)
    Map<String, Object> getMonthlyCustomerStats(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // 月度车辆类型统计
    @Select("""
        SELECT
            SUM(CASE WHEN c.car_type = 'economy' THEN 1 ELSE 0 END) as economy,
            SUM(CASE WHEN c.car_type = 'suv' THEN 1 ELSE 0 END) as suv,
            SUM(CASE WHEN c.car_type = 'luxury' THEN 1 ELSE 0 END) as luxury,
            SUM(CASE WHEN c.car_type = 'mpv' THEN 1 ELSE 0 END) as mpv
        FROM rentorder r
        JOIN car c ON r.car_id = c.id
        WHERE DATE(r.rent_start_time) BETWEEN #{startDate} AND #{endDate}
          AND r.status IN (2, 3)
        """)
    Map<String, Object> getMonthlyCarTypeStats(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // 月度分店统计
    @Select("""
        SELECT
            SUM(CASE WHEN b.location LIKE '%市中心%' THEN 1 ELSE 0 END) as downtown,
            SUM(CASE WHEN b.location LIKE '%机场%' THEN 1 ELSE 0 END) as airport,
            SUM(CASE WHEN b.location LIKE '%火车站%' THEN 1 ELSE 0 END) as railway
        FROM rentorder r
        JOIN branch b ON r.branch_id = b.id
        WHERE DATE(r.rent_start_time) BETWEEN #{startDate} AND #{endDate}
          AND r.status IN (2, 3)
        """)
    Map<String, Object> getMonthlyBranchStats(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // 热门车辆数据
    @Select("""
        SELECT
            c.id as car_id,
            c.brand,
            c.model,
            c.plate_number,
            c.car_type,
            c.daily_rent,
            COUNT(r.id) as rent_count,
            SUM(r.total_amount) as revenue,
            (SELECT cp.photo_url FROM carphoto cp WHERE cp.car_id = c.id LIMIT 1) as photo_url
        FROM car c
        LEFT JOIN rentorder r ON r.car_id = c.id
          AND r.rent_start_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY)
        GROUP BY c.id, c.brand, c.model, c.plate_number, c.car_type, c.daily_rent
        ORDER BY rent_count DESC, revenue DESC
        LIMIT 10
        """)
    List<Map<String, Object>> getPopularCarsData(@Param("days") int days);

    // 租赁趋势数据
    @Select("""
        SELECT
            DATE_FORMAT(rent_start_time, '%Y-%m-%d') as period,
            COUNT(*) as order_count,
            SUM(total_amount) as revenue,
            COUNT(DISTINCT user_id) as customer_count
        FROM rentorder
        WHERE rent_start_time BETWEEN #{startDate} AND #{endDate}
          AND status IN (2, 3)
        GROUP BY period
        ORDER BY period
        """)
    List<Map<String, Object>> getRentalTrendDailyData(@Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);

    @Select("""
        SELECT
            DATE_FORMAT(rent_start_time, '%Y-%u') as period,
            COUNT(*) as order_count,
            SUM(total_amount) as revenue,
            COUNT(DISTINCT user_id) as customer_count
        FROM rentorder
        WHERE rent_start_time BETWEEN #{startDate} AND #{endDate}
          AND status IN (2, 3)
        GROUP BY period
        ORDER BY period
        """)
    List<Map<String, Object>> getRentalTrendWeeklyData(@Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate);

    @Select("""
        SELECT
            DATE_FORMAT(rent_start_time, '%Y-%m') as period,
            COUNT(*) as order_count,
            SUM(total_amount) as revenue,
            COUNT(DISTINCT user_id) as customer_count
        FROM rentorder
        WHERE rent_start_time BETWEEN #{startDate} AND #{endDate}
          AND status IN (2, 3)
        GROUP BY period
        ORDER BY period
        """)
    List<Map<String, Object>> getRentalTrendMonthlyData(@Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);

    // 营收图表数据
    @Select("""
        SELECT
            DATE(rent_start_time) as date,
            COUNT(*) as order_count,
            SUM(total_amount) as revenue,
            COUNT(DISTINCT user_id) as customer_count
        FROM rentorder
        WHERE rent_start_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY)
          AND status IN (2, 3)
        GROUP BY DATE(rent_start_time)
        ORDER BY date
        """)
    List<Map<String, Object>> getRevenueChartData(@Param("days") int days);
}
