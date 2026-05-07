package com.carrental.backend.mapper;

import com.carrental.backend.entity.CarBrand;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CarBrandMapper {

    @Select("SELECT id, brand_name FROM carbrand ORDER BY brand_name")
    List<CarBrand> selectAll();

    @Select("SELECT id, brand_name FROM carbrand WHERE brand_name = #{name}")
    CarBrand selectByName(@Param("name") String name);

    @Insert("INSERT INTO carbrand (brand_name) VALUES (#{brandName})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(CarBrand carBrand);

    @Delete("DELETE FROM carbrand WHERE id = #{id}")
    void deleteById(@Param("id") Integer id);
}
