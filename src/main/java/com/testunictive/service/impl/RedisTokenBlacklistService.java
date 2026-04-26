package com.testunictive.service.impl;

import com.testunictive.service.TokenBlacklistService;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class RedisTokenBlacklistService implements TokenBlacklistService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public void blacklist(String tokenId, Duration ttl) {
        if (!StringUtils.hasText(tokenId) || ttl.isZero() || ttl.isNegative()) {
            return;
        }
        redisTemplate.opsForValue().set(key(tokenId), "true", ttl);
    }

    @Override
    public boolean isBlacklisted(String tokenId) {
        if (!StringUtils.hasText(tokenId)) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(key(tokenId)));
    }

    private String key(String tokenId) {
        return "jwt:blacklist:" + tokenId;
    }
}
