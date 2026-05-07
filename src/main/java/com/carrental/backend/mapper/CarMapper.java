package com.carrental.backend.mapper;

import com.carrental.backend.entity.Car;
import com.carrental.backend.vo.CarListVO;
import com.carrental.backend.vo.CarMileageVO;
import com.carrental.backend.vo.PopularCarVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CarMapper {

    @Select("""
        SELECT
            c.id, c.brand, c.model, c.plate_number, c.daily_rent,
            c.status, c.seat_count, c.car_type, c.energy_type, c.rent_count,
            c.current_mileage,
            (SELECT cp.photo_url FROM carphoto cp
             WHERE cp.car_id = c.id ORDER BY cp.id LIMIT 1) AS photo_url
        FROM car c
        ORDER BY c.id
        """)
    List<CarListVO> selectAll();

    @Select("""
        SELECT
            c.id,
            c.brand,
            c.model,
            c.daily_rent,
            c.seat_count,
            c.car_type,
            c.energy_type,
            COUNT(r.id)                                            AS rent_count7_days,
            (SELECT cp.photo_url
             FROM carphoto cp
             WHERE cp.car_id = c.id
             ORDER BY cp.id
             LIMIT 1)                                             AS photo_url
        FROM car c
        LEFT JOIN rentorder r
               ON r.car_id = c.id
              AND r.rent_start_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
        GROUP BY c.id, c.brand, c.model, c.daily_rent, c.seat_count, c.car_type, c.energy_type
        ORDER BY rent_count7_days DESC
        LIMIT #{limit}
        """)
    List<PopularCarVO> selectPopularCars(@Param("limit") int limit);

    @Select("SELECT current_mileage, availab_mileage, extra_money FROM car WHERE id = #{carId}")
    CarMileageVO selectMileageInfo(@Param("carId") Long carId);

    @Select("""
        SELECT
            c.*,
            (SELECT cp.photo_url FROM carphoto cp
             WHERE cp.car_id = c.id ORDER BY cp.id LIMIT 1) AS photo_url
        FROM car c
        WHERE c.id = #{id}
        """)
    Car selectById(@Param("id") Long id);

    @Select("SELECT * FROM car WHERE plate_number = #{plateNumber} LIMIT 1")
    Car selectByPlateNumber(@Param("plateNumber") String plateNumber);

    @Insert("""
        INSERT INTO car (brand, model, plate_number, daily_rent, status, seat_count, car_type, energy_type, rent_count)
        VALUES (#{brand}, #{model}, #{plateNumber}, #{dailyRent}, #{status}, #{seatCount}, #{carType}, #{energyType}, 0)
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Car car);

    @Update("""
        UPDATE car
        SET brand = #{brand},
            model = #{model},
            plate_number = #{plateNumber},
            daily_rent = #{dailyRent},
            status = #{status},
            seat_count = #{seatCount},
            car_type = #{carType},
            energy_type = #{energyType}
        WHERE id = #{id}
        """)
    void updateById(Car car);

    @Delete("DELETE FROM car WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    @Update("UPDATE car SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE car SET status = #{status}, current_mileage = #{currentMileage} WHERE id = #{id}")
    void updateStatusAndMileage(@Param("id") Long id, @Param("status") Integer status, @Param("currentMileage") Integer currentMileage);

    // 车辆统计
    @Select("""
        SELECT
            COUNT(*) as total,
            SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as available,
            SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as rented,
            SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as maintenance
        FROM car
        """)
    Map<String, Object> getCarStatistics();

    // 车辆类型统计
    @Select("""
        SELECT car_type as carType, COUNT(*) as count
        FROM car
        GROUP BY car_type
        """)
    List<Map<String, Object>> getCarTypeStatistics();

    // 车辆品牌统计
    @Select("""
        SELECT brand as brandName, COUNT(*) as count
        FROM car
        GROUP BY brand
        """)
    List<Map<String, Object>> getCarBrandStatistics();
}
