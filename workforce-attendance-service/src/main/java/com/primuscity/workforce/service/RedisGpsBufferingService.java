package com.primuscity.workforce.service;

import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisGpsBufferingService {

    private final StringRedisTemplate redisTemplate;
    private static final String GPS_GEO_KEY = "workforce:gps:buffer";

    public RedisGpsBufferingService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void bufferWorkerGpsCheckIn(String workerId, double latitude, double longitude) {
        // High-speed Redis GEO spatial data buffering
        redisTemplate.opsForGeo().add(GPS_GEO_KEY, new Point(longitude, latitude), workerId);
    }
}
