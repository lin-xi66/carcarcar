package com.carrental.backend.mapper;

import com.carrental.backend.entity.Branch;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BranchMapper {

    @Select("SELECT id, location FROM branch ORDER BY id")
    List<Branch> selectAll();

    @Select("SELECT * FROM branch WHERE id = #{id}")
    Branch selectById(@Param("id") Integer id);

    @Select("SELECT * FROM branch WHERE location = #{location}")
    Branch selectByLocation(@Param("location") String location);

    @Insert("INSERT INTO branch (location) VALUES (#{location})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Branch branch);

    @Update("UPDATE branch SET location = #{location} WHERE id = #{id}")
    void updateById(Branch branch);

    @Delete("DELETE FROM branch WHERE id = #{id}")
    void deleteById(@Param("id") Integer id);
}
