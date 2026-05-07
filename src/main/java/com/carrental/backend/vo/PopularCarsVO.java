package com.carrental.backend.vo;

import lombok.Data;

@Data
public class PopularCarsVO {
    private Long carId;
    private String brand;
    private String model;
    private String plateNumber;
    private String carType;
    private Double dailyRent;
    private Integer rentCount;
    private Double revenue;
    private Double utilizationRate;
    private String photoUrl;
}