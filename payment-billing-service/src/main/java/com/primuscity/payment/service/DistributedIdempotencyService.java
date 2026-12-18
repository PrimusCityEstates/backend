package com.primuscity.payment.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class DistributedIdempotencyService {

    private final StringRedisTemplate redisTemplate;
    private static final Duration IDEMPOTENCY_LOCK_DURATION = Duration.ofMinutes(5);

    public DistributedIdempotencyService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean acquireTransactionLock(String transactionRef) {
        String lockKey = "idempotency:lock:" + transactionRef;
        // Set key IF NOT EXISTS (SETNX) with 5-minute TTL expiration
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "PROCESSING", IDEMPOTENCY_LOCK_DURATION);
        return Boolean.TRUE.equals(acquired);
    }

    public void releaseTransactionLock(String transactionRef) {
        String lockKey = "idempotency:lock:" + transactionRef;
        redisTemplate.delete(lockKey);
    }

    public void recordCompletedTransaction(String transactionRef, String receiptPayload) {
        String completedKey = "idempotency:completed:" + transactionRef;
        redisTemplate.opsForValue().set(completedKey, receiptPayload, Duration.ofDays(30));
    }
}
