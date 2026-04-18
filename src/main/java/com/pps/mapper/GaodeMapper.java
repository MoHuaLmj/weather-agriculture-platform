package com.pps.mapper;

import com.pps.pojo.waether.GaodeInfo;
import com.pps.pojo.waether.HefengInfo;
import com.pps.pojo.waether.TemperatureInfo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface GaodeMapper {

    @Select("select * from gd_weather where adcode = #{regionCode} and reportday = #{}")
    GaodeInfo select(String regionCode, LocalDate reportday);


    void insert(TemperatureInfo info);

    @Delete("delete from gd_weather where adcode = #{regionCode} and reportday = #{reportday}")
    void delete(String regionCode);
}
