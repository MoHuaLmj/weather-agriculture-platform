package com.pps.mapper;

import com.pps.pojo.waether.HefengInfo;
import com.pps.pojo.waether.HefengResult;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface HefengMapper {
    @Select("select * from hf_weather where region_code = #{regionCode} and fx_date = #{fxDate}")
    HefengInfo select(String regionCode, LocalDate fxDate);


    void delete(HefengResult result);

    void insert(HefengResult result);
}
