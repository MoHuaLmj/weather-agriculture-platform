package com.pps.provider.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.pps.mapper.GaodeMapper;
import com.pps.pojo.waether.GaodeInfo;
import com.pps.pojo.waether.GaodeResult;
import com.pps.pojo.waether.TemperatureInfo;
import com.pps.provider.WeatherDataProvider;
import com.pps.utils.JsonUtils;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Component
@Slf4j
public class GaodeProvider implements WeatherDataProvider {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private Cache<String, Object> cache;

    @Autowired
    private GaodeMapper mapper;

    private RedissonClient redissonClient;

    @Override
    @CircuitBreaker(name = "gdProvider", fallbackMethod = "gdFallBack")
    public TemperatureInfo getTemperature(String regionCode, LocalDate reportday) {
        log.info("从高德获取");

        // service层进行regionCode校验，此处不需要校验

        // 构造缓存key
        String cacheKey = "wt:gd:rc" + regionCode + ":day:" + reportday;

        // 查本地缓存
        Object gaode = cache.getIfPresent(cacheKey);
        if (gaode != null) {
            return (TemperatureInfo) gaode;
        }


        // 查redis缓存
        String redisKey = "rs:" + cacheKey;
        String gaodeStr = redisTemplate.opsForValue().get(redisKey);
        if (gaodeStr != null) {
            GaodeInfo obj = JsonUtils.toObj(gaodeStr, GaodeInfo.class);
            cache.put(cacheKey, obj);
            return obj;
        }

        // 获取分布式锁, 只允许一个线程请求api或数据库，
        RLock lock = redissonClient.getLock("local:" + redisKey);

        boolean isLocked = false;
        try {
            isLocked = lock.tryLock(1, 5, TimeUnit.SECONDS);

            if (isLocked) {
                // 再次查缓存，防止其他线程已经写入
                gaodeStr = redisTemplate.opsForValue().get(redisKey);
                if (gaodeStr != null) {

                    GaodeInfo info = JsonUtils.toObj(gaodeStr, GaodeInfo.class);
                    cache.put(cacheKey, info);
                    return info;
                }

                // 请求api
                GaodeResult result = restTemplate.getForObject(URI.create("https://restapi.amap.com/v3/weather/weatherInfo?city=" + regionCode + "&key=abcdefg"), GaodeResult.class);
                // 若正能请求到
                if (result.getStatus() == 1) {
                    GaodeInfo info = new GaodeInfo(result.getStatus(), result.getLives().getFirst());
                    info.setTempType(1);
                    // 更新原数据库的数据
                    opsForMySql(regionCode, info);

                    // 写回缓存
                    redisTemplate.opsForValue().set(redisKey, JsonUtils.toJson(info), 25 * 60 + (int) (Math.random() * 5 * 60), TimeUnit.SECONDS);

                    // 写回本地缓存
                    cache.put(cacheKey, info);
                    return info;
                }
                // 若请求不到,进行服务降级
                return gdFallBack(regionCode, reportday, new Exception("缓存和api中都没查找到"));

            } else {
                Thread.sleep(100);
                return getTemperature(regionCode, reportday);
            }

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            // 释放锁
            if (isLocked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void opsForMySql(String regionCode, GaodeInfo info) {
        mapper.delete(regionCode);
        mapper.insert(info);
    }

    public TemperatureInfo gdFallBack(String regionCode, LocalDate date, Throwable ex) {
        log.info("熔断，服务降级，从数据库中查找, 异常原因: {}", ex.getMessage());
        // api也没有请求到，查找数据库
        TemperatureInfo info = mapper.select(regionCode, date);
        info.setTempType(1);
        String cacheKey = "wt:gd:rc" + regionCode + ":day:" + date;
        String redisKey = "rs:" + cacheKey;

        if (info != null) {
            // 写入缓存 -- 设置随机数防止雪崩
            redisTemplate.opsForValue().set(redisKey, JsonUtils.toJson(info), 25 * 60 + (int) (Math.random() * 5 * 60), TimeUnit.SECONDS);

            // 写入本地缓存
            cache.put(cacheKey, info);
            return info;
        }

        info = new TemperatureInfo(-1);
        // 写入空对象，防止缓存穿透
        redisTemplate.opsForValue().set(redisKey, JsonUtils.toJson(info), 5, TimeUnit.MINUTES);

        return info;
    }
}
