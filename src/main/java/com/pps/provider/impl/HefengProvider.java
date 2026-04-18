package com.pps.provider.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.pps.mapper.HefengMapper;
import com.pps.pojo.waether.*;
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

import java.net.URI;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Component
@Slf4j
public class HefengProvider implements WeatherDataProvider {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private Cache<String, Object> cache;

    @Autowired
    private HefengMapper mapper;

    private RedissonClient redissonClient;

    /**
     * 和风天气信息获取
     */
    @Override
    @CircuitBreaker(name = "hfProvider", fallbackMethod = "hfFallBack")
    public TemperatureInfo getTemperature(String regionCode, LocalDate fxDate) {
        log.info("从和风获取");
        // service层进行regionCode校验，此处不需要校验

        // 构造缓存key
        String cacheKey = "wt:hf:rc:"+ regionCode + ":day:" + fxDate;

        // 查本地缓存
        Object hefeng = cache.getIfPresent(cacheKey);
        if (hefeng != null){
            return (TemperatureInfo) hefeng;
        }


        // 查redis缓存
        String redisKey = "rs:" + cacheKey;
        String hefengStr = redisTemplate.opsForValue().get(redisKey);
        if (hefengStr != null){ // 写入本地缓存
            HefengInfo obj = JsonUtils.toObj(hefengStr, HefengInfo.class);
            cache.put(cacheKey, obj);
            return obj;
        }

        // 多级缓存都没有，有可能是穿透或击穿，需要锁
        RLock lock = redissonClient.getLock("lock:" + redisKey);
        boolean isLocked = false;


        try {
            isLocked = lock.tryLock(1, 5, TimeUnit.SECONDS);
            if (isLocked) {
                // 获得锁后再访问一次redis，二次保险
                hefengStr = redisTemplate.opsForValue().get(redisKey);
                if (hefengStr != null){
                    HefengInfo info = JsonUtils.toObj(hefengStr, HefengInfo.class);
                    cache.put(cacheKey, info);
                    return info;
                }

                // 请求api
                HefengResult result = restTemplate.getForObject(URI.create("https://nt38kqqfpp.re.qweatherapi.com/v7/weather/3d?location=" + regionCode), HefengResult.class);
                // 存入数据库
                if (result.getCode() == 200) {

                    // 和风可以请求过来未来一周的数据
                    // 可以将这些数据批量存入缓存和数据库中，进行更新
                    result.getDaily().forEach( day -> {
                        day.setLocation(regionCode);
                        day.setTempType(0);
                    });
                    // 更新原数据库的数据
                    opsForMySql(result);

                    // 写回缓存
                    result.getDaily().forEach(day ->{
                        String cacheKey_new = "wt:hf:rc:"+ day.getLocation() + ":day:" + day.getFxDate();
                        // 写回缓存
                        redisTemplate.opsForValue().set("redis:" + cacheKey_new, JsonUtils.toJson(day), 25 * 60 + (int) (Math.random() * 5 * 60), TimeUnit.SECONDS);
                        cache.put(cacheKey_new, day);
                    });

                    return result.getDaily().get(0);
                }

                return hfFallBack(regionCode, fxDate, new Exception("api和缓存中都没有"));

            }else { // 没有获得锁就休眠，再去竞争锁
                Thread.sleep(100);
                return getTemperature(regionCode, fxDate);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            // 不可以一直持有不放， 防止死锁
            if (isLocked && lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
    }

    /**
     * 批量删除与插入操作，即批量更新
     */
    @Transactional(rollbackFor = Exception.class)
    public void opsForMySql(HefengResult result){
        mapper.delete(result);
        mapper.insert(result);
    }

    /**
     * 服务降级，从数据库中读取非最新消息
     */
    public TemperatureInfo hfFallBack(String regionCode, LocalDate fx_date, Throwable ex){
        log.info("熔断，服务降级，从数据库中查找, 异常原因: {}", ex.getMessage());
        // api也没有请求到，查找数据库
        TemperatureInfo info = mapper.select(regionCode, fx_date);
        String cacheKey = "wt:hf:rc:" + regionCode + ":day:" + fx_date;
        String redisKey = "rs:" + cacheKey;
        // 查到了，不是缓存穿透
        if (info != null) {
            info.setTempType(1);

            // 写入缓存 -- 设置随机数防止雪崩
            redisTemplate.opsForValue().set(redisKey, JsonUtils.toJson(info), 25 * 60 + (int) (Math.random() * 5 * 60), TimeUnit.SECONDS);

            // 写入本地缓存
            cache.put(cacheKey, info);
        }

        // 没查到，防止穿透,写入空对象
        info = new TemperatureInfo(-1);
        redisTemplate.opsForValue().set(redisKey, JsonUtils.toJson(info), 5, TimeUnit.MINUTES);
        return info;
    }
}
