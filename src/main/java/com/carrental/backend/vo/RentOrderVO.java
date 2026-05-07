package com.carrental.backend.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RentOrderVO {

    private Long orderId;
    private String orderNo;
    private Long carId;
    private Long userId;
    private String customerName;
    private String customerPhone;
    private String brand;
    private String model;
    private String plateNumber;
    private LocalDateTime rentStartTime;
    private LocalDateTime rentEndTime;
    private BigDecimal dailyRent;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusText;
    private String photoUrl;
    private Long employeeId;
    private String employeeName;
    private String branchLocation;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public Long getCarId() { return carId; }
    public void setCarId(Long carId) { this.carId = carId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public LocalDateTime getRentStartTime() { return rentStartTime; }
    public void setRentStartTime(LocalDateTime rentStartTime) { this.rentStartTime = rentStartTime; }

    public LocalDateTime getRentEndTime() { return rentEndTime; }
    public void setRentEndTime(LocalDateTime rentEndTime) { this.rentEndTime = rentEndTime; }

    public BigDecimal getDailyRent() { return dailyRent; }
    public void setDailyRent(BigDecimal dailyRent) { this.dailyRent = dailyRent; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getBranchLocation() { return branchLocation; }
    public void setBranchLocation(String branchLocation) { this.branchLocation = branchLocation; }

    // Getter and setter for branchId
    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }

    // Additional fields
    private Long branchId;
    private Long id;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}
