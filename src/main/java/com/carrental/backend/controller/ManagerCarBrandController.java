package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.entity.CarBrand;
import com.carrental.backend.mapper.CarBrandMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/manager/car-brands")
@CrossOrigin(origins = "*")
public class ManagerCarBrandController {

    private final CarBrandMapper carBrandMapper;

    public ManagerCarBrandController(CarBrandMapper carBrandMapper) {
        this.carBrandMapper = carBrandMapper;
    }

    @PostMapping
    public ApiResponse<CarBrand> create(@RequestBody CarBrand request) {
        String name = request.getBrandName() == null ? null : request.getBrandName().trim();
        if (name == null || name.isBlank()) {
            return ApiResponse.error(400, "品牌名称不能为空");
        }
        if (carBrandMapper.selectByName(name) != null) {
            return ApiResponse.error(400, "品牌已存在");
        }
        CarBrand brand = new CarBrand();
        brand.setBrandName(name);
        carBrandMapper.insert(brand);
        return ApiResponse.success(brand);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Integer id) {
        carBrandMapper.deleteById(id);
        return ApiResponse.success("品牌删除成功");
    }
}

