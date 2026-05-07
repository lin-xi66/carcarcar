package com.carrental.backend.service.impl;

import com.carrental.backend.entity.CarBrand;
import com.carrental.backend.mapper.CarBrandMapper;
import com.carrental.backend.service.CarBrandService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarBrandServiceImpl implements CarBrandService {

    private final CarBrandMapper carBrandMapper;

    public CarBrandServiceImpl(CarBrandMapper carBrandMapper) {
        this.carBrandMapper = carBrandMapper;
    }

    @Override
    public List<CarBrand> getAllBrands() {
        return carBrandMapper.selectAll();
    }
}
