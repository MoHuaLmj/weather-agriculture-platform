package com.pps.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Configuration
public class RedisConfig {

    @Bean
    StringRedisTemplate stringRedisTemplate(){
        return new StringRedisTemplate();
    }
}
