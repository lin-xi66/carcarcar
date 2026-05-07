package com.carrental.backend.vo;

import java.math.BigDecimal;

public class ReturnSettleVO {

    private String orderNo;
    private String brand;
    private String model;
    private String plateNumber;
    private String customerName;

    private int rentalDays;
    private int availableMileagePerDay;
    private int totalAllowedMileage;
    private int carStoredMileage;
    private int returnMileage;
    private int actualDriven;
    private int overMileage;

    private BigDecimal extraMoneyPerKm;
    private BigDecimal overMileageFee;
    private BigDecimal damageCost;
    private BigDecimal totalExtraFee;

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public int getRentalDays() { return rentalDays; }
    public void setRentalDays(int rentalDays) { this.rentalDays = rentalDays; }

    public int getAvailableMileagePerDay() { return availableMileagePerDay; }
    public void setAvailableMileagePerDay(int availableMileagePerDay) { this.availableMileagePerDay = availableMileagePerDay; }

    public int getTotalAllowedMileage() { return totalAllowedMileage; }
    public void setTotalAllowedMileage(int totalAllowedMileage) { this.totalAllowedMileage = totalAllowedMileage; }

    public int getCarStoredMileage() { return carStoredMileage; }
    public void setCarStoredMileage(int carStoredMileage) { this.carStoredMileage = carStoredMileage; }

    public int getReturnMileage() { return returnMileage; }
    public void setReturnMileage(int returnMileage) { this.returnMileage = returnMileage; }

    public int getActualDriven() { return actualDriven; }
    public void setActualDriven(int actualDriven) { this.actualDriven = actualDriven; }

    public int getOverMileage() { return overMileage; }
    public void setOverMileage(int overMileage) { this.overMileage = overMileage; }

    public BigDecimal getExtraMoneyPerKm() { return extraMoneyPerKm; }
    public void setExtraMoneyPerKm(BigDecimal extraMoneyPerKm) { this.extraMoneyPerKm = extraMoneyPerKm; }

    public BigDecimal getOverMileageFee() { return overMileageFee; }
    public void setOverMileageFee(BigDecimal overMileageFee) { this.overMileageFee = overMileageFee; }

    public BigDecimal getDamageCost() { return damageCost; }
    public void setDamageCost(BigDecimal damageCost) { this.damageCost = damageCost; }

    public BigDecimal getTotalExtraFee() { return totalExtraFee; }
    public void setTotalExtraFee(BigDecimal totalExtraFee) { this.totalExtraFee = totalExtraFee; }
}
