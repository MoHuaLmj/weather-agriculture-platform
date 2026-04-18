package com.pps.service;

import com.pps.pojo.PriceOne;

import java.time.LocalDate;
import java.util.List;

public interface PriceService {
    List<PriceOne> getPrice(String areaName, String categoryName, LocalDate date);
}
