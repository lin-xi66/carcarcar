package com.carrental.backend.service.impl;

import com.carrental.backend.dto.CarPhotoCreateRequest;
import com.carrental.backend.entity.Car;
import com.carrental.backend.entity.CarPhoto;
import com.carrental.backend.exception.BusinessException;
import com.carrental.backend.mapper.CarMapper;
import com.carrental.backend.mapper.CarPhotoMapper;
import com.carrental.backend.service.CarPhotoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarPhotoServiceImpl implements CarPhotoService {

    private final CarPhotoMapper carPhotoMapper;
    private final CarMapper carMapper;

    public CarPhotoServiceImpl(CarPhotoMapper carPhotoMapper, CarMapper carMapper) {
        this.carPhotoMapper = carPhotoMapper;
        this.carMapper = carMapper;
    }

    @Override
    @Transactional
    public CarPhoto uploadPhoto(Long carId, org.springframework.web.multipart.MultipartFile file) {
        Car car = carMapper.selectById(carId);
        if (car == null) {
            throw new BusinessException(404, "车辆不存在");
        }

        CarPhoto photo = new CarPhoto();
        photo.setCarId(carId);
        photo.setPhotoUrl("/uploads/" + file.getOriginalFilename());
        photo.setCreateTime(LocalDateTime.now().atZone(ZoneId.systemDefault()).toEpochSecond());
        photo.setUpdateTime(LocalDateTime.now().atZone(ZoneId.systemDefault()).toEpochSecond());

        carPhotoMapper.insert(photo);
        return photo;
    }

    @Override
    @Transactional
    public List<CarPhoto> uploadMultiplePhotos(Long carId, org.springframework.web.multipart.MultipartFile[] files) {
        return Arrays.stream(files)
                .map(file -> uploadPhoto(carId, file))
                .collect(Collectors.toList());
    }

    @Override
    public List<CarPhoto> getCarPhotos(Long carId) {
        return carPhotoMapper.selectByCarId(carId);
    }

    @Override
    public CarPhoto getPhotoById(Long carId, Long photoId) {
        CarPhoto photo = carPhotoMapper.selectById(photoId);
        if (photo == null || !photo.getCarId().equals(carId)) {
            throw new BusinessException(404, "照片不存在");
        }
        return photo;
    }

    @Override
    @Transactional
    public void deletePhoto(Long carId, Long photoId) {
        CarPhoto photo = carPhotoMapper.selectById(photoId);
        if (photo == null || !photo.getCarId().equals(carId)) {
            throw new BusinessException(404, "照片不存在");
        }
        carPhotoMapper.deleteById(photoId);
    }
}