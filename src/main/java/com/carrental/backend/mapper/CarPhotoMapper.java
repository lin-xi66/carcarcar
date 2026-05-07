package com.carrental.backend.mapper;

import com.carrental.backend.entity.CarPhoto;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CarPhotoMapper {

    @Select("SELECT * FROM carphoto WHERE car_id = #{carId} ORDER BY id")
    List<CarPhoto> selectByCarId(@Param("carId") Long carId);

    @Select("SELECT * FROM carphoto WHERE id = #{id}")
    CarPhoto selectById(@Param("id") Long id);

    @Insert("INSERT INTO carphoto (car_id, photo_url, create_time, update_time) VALUES (#{carId}, #{photoUrl}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(CarPhoto photo);

    @Delete("DELETE FROM carphoto WHERE id = #{id}")
    void deleteById(@Param("id") Long id);
}