package com.carrental.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DatabaseHealthMapper {

    @Select("SELECT DATABASE()")
    String selectCurrentDatabase();

    @Select("SELECT VERSION()")
    String selectDatabaseVersion();
}
