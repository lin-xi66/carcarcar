package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.entity.CarBrand;
import com.carrental.backend.service.CarBrandService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/car-brands")
public class CarBrandController {

    private final CarBrandService carBrandService;

    public CarBrandController(CarBrandService carBrandService) {
        this.carBrandService = carBrandService;
    }

    @GetMapping
    public ApiResponse<List<CarBrand>> getAllBrands() {
        return ApiResponse.success(carBrandService.getAllBrands());
    }
}
