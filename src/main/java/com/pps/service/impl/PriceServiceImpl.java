package com.pps.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.pps.mapper.PriceMapper;
import com.pps.pojo.PriceOne;
import com.pps.pojo.waether.GaodeInfo;
import com.pps.pojo.waether.GaodeResult;
import com.pps.pojo.waether.HefengResult;
import com.pps.service.PriceService;
import com.pps.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Service
@Slf4j
public class PriceServiceImpl implements PriceService {
    @Autowired
    private Cache<String, List<PriceOne>> cache;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private PriceMapper priceMapper;


    @Override
    public List<PriceOne> getPrice(String areaName, String categoryName, LocalDate date) {
        // 由于无法提前判断区域的有效范围，所以使用布隆过滤器或者锁的方式防止穿透
        // api请求十分昂贵，可以选择使用爬虫将数据存入数据库中
        // 选择将数据请求到数据库中，并使用多级缓存缓解数据库压力

        // 构造key
        String cacheKey = "area:" + areaName + ":cate:" + categoryName + ":date:" + date;
        String redisKey = "redis:" + cacheKey;

        // 本地缓存
        List<PriceOne> price = cache.getIfPresent(cacheKey);
        if (price != null){
            return price;
        }


        //redis缓存
        String priceStr = redisTemplate.opsForValue().get(redisKey);
        if (price != null){
            Object obj = JsonUtils.toObj(priceStr, Object.class);
            price = (List<PriceOne>) obj;
            cache.put(cacheKey, price);
            return price;
        }

        // 从数据库中获取 --- 分布式锁
        RLock lock = redissonClient.getLock("lock:" + redisKey);
        boolean isLocked = false;

        try {
            isLocked = lock.tryLock(1, 5, TimeUnit.SECONDS);
            // 如果拿到了锁
            if (isLocked){
                // 双重保险
                priceStr = redisTemplate.opsForValue().get(redisKey);
                if (priceStr != null){
                    Object obj = JsonUtils.toObj(priceStr, Object.class);
                    price = (List<PriceOne>) obj;
                    cache.put(cacheKey, price);
                    return price;
                }

                // 获取数据库数据
                price = priceMapper.select(areaName, categoryName, date);

                // 存入缓存
                if (!price.isEmpty()){
                    cache.put(cacheKey, price);
                    redisTemplate.opsForValue().set(redisKey, JsonUtils.toJson(price), 60, TimeUnit.MINUTES);
                    return price;
                }
                // 没有找到，即没有这个数据 缓存在缓存中--防止穿透
                cache.put(cacheKey, new ArrayList<PriceOne>());
                redisTemplate.opsForValue().set(redisKey, JsonUtils.toJson(new ArrayList<PriceOne>()));

                return null;
            }else {
                // 没拿到锁就休眠一会继续拿
                Thread.sleep(100);
                return getPrice(areaName, categoryName, date);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            // 无论如何都要释放锁
            if (isLocked && lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
    }

    @Scheduled(cron = "0 0 3 * * *")
    private void fetchPriceByFixedRate(){

        log.info("每天三点获取价格热点数据存入数据库");
        // 由于价格api过于昂贵，采用爬虫的方式爬取数据
    }
}
