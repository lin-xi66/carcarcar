package com.carrental.backend.entity;

import java.math.BigDecimal;

public class Car {

    private Long id;
    private String brand;
    private String model;
    private String plateNumber;
    private BigDecimal dailyRent;
    private Integer status;
    private Integer seatCount;
    private String carType;
    private String energyType;
    private Integer rentCount;
    /** 由 carphoto 子查询填充，非 car 表物理列 */
    private String photoUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public BigDecimal getDailyRent() { return dailyRent; }
    public void setDailyRent(BigDecimal dailyRent) { this.dailyRent = dailyRent; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Integer getSeatCount() { return seatCount; }
    public void setSeatCount(Integer seatCount) { this.seatCount = seatCount; }

    public String getCarType() { return carType; }
    public void setCarType(String carType) { this.carType = carType; }

    public String getEnergyType() { return energyType; }
    public void setEnergyType(String energyType) { this.energyType = energyType; }

    public Integer getRentCount() { return rentCount; }
    public void setRentCount(Integer rentCount) { this.rentCount = rentCount; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
