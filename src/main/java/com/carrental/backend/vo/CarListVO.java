package com.carrental.backend.vo;

import java.math.BigDecimal;

public class CarListVO {

    private Long       id;
    private String     brand;
    private String     model;
    private String     plateNumber;
    private BigDecimal dailyRent;
    private Integer    status;
    private Integer    seatCount;
    private String     carType;
    private String     energyType;
    private String     photoUrl;
    private Integer    currentMileage;

    public Long       getId()          { return id; }
    public void       setId(Long id)   { this.id = id; }

    public String     getBrand()                   { return brand; }
    public void       setBrand(String brand)        { this.brand = brand; }

    public String     getModel()                   { return model; }
    public void       setModel(String model)        { this.model = model; }

    public String     getPlateNumber()              { return plateNumber; }
    public void       setPlateNumber(String v)      { this.plateNumber = v; }

    public BigDecimal getDailyRent()                { return dailyRent; }
    public void       setDailyRent(BigDecimal v)    { this.dailyRent = v; }

    public Integer    getStatus()                   { return status; }
    public void       setStatus(Integer status)     { this.status = status; }

    public Integer    getSeatCount()                { return seatCount; }
    public void       setSeatCount(Integer v)       { this.seatCount = v; }

    public String     getCarType()                  { return carType; }
    public void       setCarType(String carType)    { this.carType = carType; }

    public String     getEnergyType()               { return energyType; }
    public void       setEnergyType(String v)       { this.energyType = v; }

    public String     getPhotoUrl()                 { return photoUrl; }
    public void       setPhotoUrl(String photoUrl)  { this.photoUrl = photoUrl; }

    public Integer    getCurrentMileage()                 { return currentMileage; }
    public void       setCurrentMileage(Integer currentMileage) { this.currentMileage = currentMileage; }
}
