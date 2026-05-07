package com.carrental.backend.vo;

import java.math.BigDecimal;

public class PopularCarVO {

    private Long id;
    private String brand;
    private String model;
    private BigDecimal dailyRent;
    private Integer seatCount;
    private String carType;
    private String energyType;
    private Integer rentCount7Days;
    private String photoUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public BigDecimal getDailyRent() { return dailyRent; }
    public void setDailyRent(BigDecimal dailyRent) { this.dailyRent = dailyRent; }

    public Integer getSeatCount() { return seatCount; }
    public void setSeatCount(Integer seatCount) { this.seatCount = seatCount; }

    public String getCarType() { return carType; }
    public void setCarType(String carType) { this.carType = carType; }

    public String getEnergyType() { return energyType; }
    public void setEnergyType(String energyType) { this.energyType = energyType; }

    public Integer getRentCount7Days() { return rentCount7Days; }
    public void setRentCount7Days(Integer rentCount7Days) { this.rentCount7Days = rentCount7Days; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
