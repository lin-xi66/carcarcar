package com.carrental.backend.dto;

import java.math.BigDecimal;

public class ReturnSettleRequest {

    private Long orderId;
    private Integer currentMileage;
    private BigDecimal damageCost;
    private String remark;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Integer getCurrentMileage() { return currentMileage; }
    public void setCurrentMileage(Integer currentMileage) { this.currentMileage = currentMileage; }

    public BigDecimal getDamageCost() { return damageCost; }
    public void setDamageCost(BigDecimal damageCost) { this.damageCost = damageCost; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
