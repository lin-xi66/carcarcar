package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.dto.CarCreateRequest;
import com.carrental.backend.dto.CarStatusUpdateRequest;
import com.carrental.backend.dto.CarUpdateRequest;
import com.carrental.backend.service.CarService;
import com.carrental.backend.vo.CarListVO;
import com.carrental.backend.vo.PopularCarVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping("/popular")
    public ApiResponse<List<PopularCarVO>> getPopularCars(
            @RequestParam(defaultValue = "4") int limit) {
        return ApiResponse.success(carService.getPopularCars(limit));
    }

    @GetMapping
    public ApiResponse<List<CarListVO>> getAllCars() {
        return ApiResponse.success(carService.getAllCars());
    }

    @GetMapping("/{id}")
    public ApiResponse<com.carrental.backend.entity.Car> getCarById(@PathVariable Long id) {
        return ApiResponse.success(carService.getCarById(id));
    }

    @PostMapping
    public ApiResponse<com.carrental.backend.entity.Car> createCar(@RequestBody CarCreateRequest request) {
        return ApiResponse.success(carService.createCar(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<com.carrental.backend.entity.Car> updateCar(
            @PathVariable Long id,
            @RequestBody CarUpdateRequest request) {
        return ApiResponse.success(carService.updateCar(id, request));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<com.carrental.backend.entity.Car> updateCarStatus(
            @PathVariable Long id,
            @RequestBody CarStatusUpdateRequest request
    ) {
        return ApiResponse.success(carService.updateCarStatus(id, request.getStatus(), request.getCurrentMileage()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return ApiResponse.success("车辆删除成功");
    }
}
