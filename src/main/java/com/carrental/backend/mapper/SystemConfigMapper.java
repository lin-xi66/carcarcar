package com.carrental.backend.mapper;

import com.carrental.backend.dto.SystemConfigDTO;
import org.apache.ibatis.annotations.*;

@Mapper
public interface SystemConfigMapper {

    @Select("""
        SELECT
            allow_self_pickup as allowSelfPickup,
            max_rental_days as maxRentalDays,
            min_rental_days as minRentalDays,
            deposit_amount as depositAmount,
            enable_notifications as enableNotifications,
            business_hours as businessHours,
            contact_info as contactInfo,
            maintenance_mode as maintenanceMode,
            maintenance_message as maintenanceMessage,
            order_timeout_minutes as orderTimeoutMinutes,
            enable_auto_approval as enableAutoApproval,
            max_discount_rate as maxDiscountRate,
            enable_loyalty_program as enableLoyaltyProgram
        FROM system_config
        LIMIT 1
        """)
    SystemConfigDTO selectSystemConfig();

    @Update("""
        UPDATE system_config
        SET
            allow_self_pickup = #{allowSelfPickup},
            max_rental_days = #{maxRentalDays},
            min_rental_days = #{minRentalDays},
            deposit_amount = #{depositAmount},
            enable_notifications = #{enableNotifications},
            business_hours = #{businessHours},
            contact_info = #{contactInfo},
            maintenance_mode = #{maintenanceMode},
            maintenance_message = #{maintenanceMessage},
            order_timeout_minutes = #{orderTimeoutMinutes},
            enable_auto_approval = #{enableAutoApproval},
            max_discount_rate = #{maxDiscountRate},
            enable_loyalty_program = #{enableLoyaltyProgram}
        """)
    void updateSystemConfig(SystemConfigDTO config);

    @Insert("""
        INSERT INTO system_config (
            allow_self_pickup, max_rental_days, min_rental_days, deposit_amount,
            enable_notifications, business_hours, contact_info, maintenance_mode,
            maintenance_message, order_timeout_minutes, enable_auto_approval,
            max_discount_rate, enable_loyalty_program
        ) VALUES (
            #{allowSelfPickup}, #{maxRentalDays}, #{minRentalDays}, #{depositAmount},
            #{enableNotifications}, #{businessHours}, #{contactInfo}, #{maintenanceMode},
            #{maintenanceMessage}, #{orderTimeoutMinutes}, #{enableAutoApproval},
            #{maxDiscountRate}, #{enableLoyaltyProgram}
        )
        ON DUPLICATE KEY UPDATE
            allow_self_pickup = VALUES(allow_self_pickup),
            max_rental_days = VALUES(max_rental_days),
            min_rental_days = VALUES(min_rental_days),
            deposit_amount = VALUES(deposit_amount),
            enable_notifications = VALUES(enable_notifications),
            business_hours = VALUES(business_hours),
            contact_info = VALUES(contact_info),
            maintenance_mode = VALUES(maintenance_mode),
            maintenance_message = VALUES(maintenance_message),
            order_timeout_minutes = VALUES(order_timeout_minutes),
            enable_auto_approval = VALUES(enable_auto_approval),
            max_discount_rate = VALUES(max_discount_rate),
            enable_loyalty_program = VALUES(enable_loyalty_program)
        """)
    void insertOrUpdateSystemConfig(SystemConfigDTO config);
}