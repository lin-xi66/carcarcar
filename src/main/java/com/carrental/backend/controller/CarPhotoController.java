package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.dto.CarPhotoCreateRequest;
import com.carrental.backend.entity.CarPhoto;
import com.carrental.backend.service.CarPhotoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/cars/{carId}/photos")
public class CarPhotoController {

    private final CarPhotoService carPhotoService;

    public CarPhotoController(CarPhotoService carPhotoService) {
        this.carPhotoService = carPhotoService;
    }

    @PostMapping
    public ApiResponse<CarPhoto> uploadPhoto(
            @PathVariable Long carId,
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.success(carPhotoService.uploadPhoto(carId, file));
    }

    @PostMapping("/multiple")
    public ApiResponse<List<CarPhoto>> uploadMultiplePhotos(
            @PathVariable Long carId,
            @RequestParam("files") MultipartFile[] files) {
        return ApiResponse.success(carPhotoService.uploadMultiplePhotos(carId, files));
    }

    @GetMapping
    public ApiResponse<List<CarPhoto>> getCarPhotos(@PathVariable Long carId) {
        return ApiResponse.success(carPhotoService.getCarPhotos(carId));
    }

    @GetMapping("/{photoId}")
    public ApiResponse<CarPhoto> getPhotoById(@PathVariable Long carId, @PathVariable Long photoId) {
        return ApiResponse.success(carPhotoService.getPhotoById(carId, photoId));
    }

    @DeleteMapping("/{photoId}")
    public ApiResponse<String> deletePhoto(@PathVariable Long carId, @PathVariable Long photoId) {
        carPhotoService.deletePhoto(carId, photoId);
        return ApiResponse.success("照片删除成功");
    }
}