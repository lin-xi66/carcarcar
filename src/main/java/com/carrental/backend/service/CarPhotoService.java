package com.carrental.backend.service;

import com.carrental.backend.dto.CarPhotoCreateRequest;
import com.carrental.backend.entity.CarPhoto;

import java.util.List;

public interface CarPhotoService {

    CarPhoto uploadPhoto(Long carId, org.springframework.web.multipart.MultipartFile file);

    List<CarPhoto> uploadMultiplePhotos(Long carId, org.springframework.web.multipart.MultipartFile[] files);

    List<CarPhoto> getCarPhotos(Long carId);

    CarPhoto getPhotoById(Long carId, Long photoId);

    void deletePhoto(Long carId, Long photoId);
}