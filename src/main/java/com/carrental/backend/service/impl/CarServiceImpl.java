package com.carrental.backend.service.impl;

import com.carrental.backend.dto.CarCreateRequest;
import com.carrental.backend.dto.CarUpdateRequest;
import com.carrental.backend.entity.Car;
import com.carrental.backend.mapper.CarMapper;
import com.carrental.backend.mapper.CarBrandMapper;
import com.carrental.backend.service.CarService;
import com.carrental.backend.vo.CarListVO;
import com.carrental.backend.vo.PopularCarVO;
import com.carrental.backend.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CarServiceImpl implements CarService {

    private final CarMapper carMapper;
    private final CarBrandMapper carBrandMapper;

    public CarServiceImpl(CarMapper carMapper, CarBrandMapper carBrandMapper) {
        this.carMapper = carMapper;
        this.carBrandMapper = carBrandMapper;
    }

    @Override
    public List<PopularCarVO> getPopularCars(int limit) {
        return carMapper.selectPopularCars(limit);
    }

    @Override
    public List<CarListVO> getAllCars() {
        return carMapper.selectAll();
    }

    @Override
    public Car getCarById(Long id) {
        Car car = carMapper.selectById(id);
        if (car == null) {
            throw new BusinessException(404, "车辆不存在");
        }
        return car;
    }

    @Override
    @Transactional
    public Car createCar(CarCreateRequest request) {
        checkBrandExists(request.getBrand());

        Car car = new Car();
        car.setBrand(request.getBrand());
        car.setModel(request.getModel());
        car.setPlateNumber(request.getPlateNumber());
        car.setDailyRent(request.getDailyRent());
        car.setSeatCount(request.getSeatCount());
        car.setCarType(request.getCarType());
        car.setEnergyType(request.getEnergyType());
        car.setStatus(1);

        carMapper.insert(car);
        return car;
    }

    @Override
    @Transactional
    public Car updateCar(Long id, CarUpdateRequest request) {
        Car car = getCarById(id);

        if (!car.getPlateNumber().equals(request.getPlateNumber())) {
            checkPlateNumberUnique(request.getPlateNumber());
        }

        if (!car.getBrand().equals(request.getBrand())) {
            checkBrandExists(request.getBrand());
        }

        car.setBrand(request.getBrand());
        car.setModel(request.getModel());
        car.setPlateNumber(request.getPlateNumber());
        car.setDailyRent(request.getDailyRent());
        car.setSeatCount(request.getSeatCount());
        car.setCarType(request.getCarType());
        car.setEnergyType(request.getEnergyType());
        if (request.getStatus() != null) {
            car.setStatus(request.getStatus().intValue());
        }

        carMapper.updateById(car);
        return car;
    }

    @Override
    @Transactional
    public void deleteCar(Long id) {
        Car car = getCarById(id);
        if (car.getStatus() == 2) {
            throw new BusinessException(400, "已租出的车辆无法删除");
        }
        carMapper.deleteById(id);
    }

    @Override
    @Transactional
    public Car updateCarStatus(Long id, Integer status, Integer currentMileage) {
        Car car = getCarById(id);
        Integer safeStatus = status != null ? status : car.getStatus();
        if (safeStatus != null && currentMileage != null) {
            carMapper.updateStatusAndMileage(id, safeStatus, currentMileage);
        } else if (safeStatus != null) {
            carMapper.updateStatus(id, safeStatus);
        }
        return getCarById(id);
    }

    private void checkBrandExists(String brand) {
        if (carBrandMapper.selectByName(brand) == null) {
            throw new BusinessException(400, "品牌不存在，请先添加品牌");
        }
    }

    private void checkPlateNumberUnique(String plateNumber) {
        if (carMapper.selectByPlateNumber(plateNumber) != null) {
            throw new BusinessException(400, "车牌号已存在");
        }
    }
}
