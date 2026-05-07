package com.carrental.backend.service;

import com.carrental.backend.dto.CarCreateRequest;
import com.carrental.backend.dto.CarUpdateRequest;
import com.carrental.backend.entity.Car;
import com.carrental.backend.vo.CarListVO;
import com.carrental.backend.vo.PopularCarVO;

import java.util.List;

public interface CarService {

    List<PopularCarVO> getPopularCars(int limit);

    List<CarListVO> getAllCars();

    Car getCarById(Long id);

    Car createCar(CarCreateRequest request);

    Car updateCar(Long id, CarUpdateRequest request);

    void deleteCar(Long id);

    com.carrental.backend.entity.Car updateCarStatus(Long id, Integer status, Integer currentMileage);
}
