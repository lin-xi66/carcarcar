package com.carrental.backend.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ManagerUserListItemVO {
    private Long userId;
    private String username;
    private String phone;
    private String email;
    private LocalDateTime createTime;

    private Integer orderCount;
    private BigDecimal totalAmount;
}

