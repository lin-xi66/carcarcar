package com.carrental.backend.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RentOrder {

    private Long id;
    private Long userId;
    private Long carId;
    private LocalDateTime rentStartTime;
    private LocalDateTime rentEndTime;
    private BigDecimal totalAmount;
    private Integer status;
    private Long branchId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getCarId() { return carId; }
    public void setCarId(Long carId) { this.carId = carId; }

    public LocalDateTime getRentStartTime() { return rentStartTime; }
    public void setRentStartTime(LocalDateTime rentStartTime) { this.rentStartTime = rentStartTime; }

    public LocalDateTime getRentEndTime() { return rentEndTime; }
    public void setRentEndTime(LocalDateTime rentEndTime) { this.rentEndTime = rentEndTime; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }
}
