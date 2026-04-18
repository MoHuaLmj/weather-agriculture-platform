package com.pps.mapper;

import com.pps.pojo.PriceOne;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface PriceMapper {
    @Select("select cate_name, breed_name, unit, now_avg_price, province_name, city_name, area_name, market_date from price" +
            " where area_name = #{areaName} and cate_name = #{categoryName} and market_date = #{date}")
    List<PriceOne> select(String areaName, String categoryName, LocalDate date);
}
