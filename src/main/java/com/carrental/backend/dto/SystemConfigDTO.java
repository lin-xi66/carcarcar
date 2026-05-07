package com.carrental.backend.dto;

import lombok.Data;

@Data
public class SystemConfigDTO {
    private Boolean allowSelfPickup;
    private Integer maxRentalDays;
    private Integer minRentalDays;
    private Double depositAmount;
    private Boolean enableNotifications;
    private String businessHours;
    private String contactInfo;
    private Boolean maintenanceMode;
    private String maintenanceMessage;
    private Integer orderTimeoutMinutes;
    private Boolean enableAutoApproval;
    private Double maxDiscountRate;
    private Boolean enableLoyaltyProgram;
}