package com.example.couponkafka.coupon.redis;

import com.example.couponkafka.coupon.domain.IssueResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Redis로 선착순 판정을 한다.
 * Lua 스크립트는 Redis 안에서 한 번에(원자적으로) 실행되므로 락 없이도 초과 발급이 생기지 않는다.
 */
@Component
@RequiredArgsConstructor
public class CouponRedisRepository {

    private static final RedisScript<String> ISSUE_SCRIPT = new DefaultRedisScript<>("""
            if redis.call('SISMEMBER', KEYS[1], ARGV[1]) == 1 then
                return 'DUPLICATE'
            end
            local issued = tonumber(redis.call('GET', KEYS[2]) or '0')
            if issued >= tonumber(ARGV[2]) then
                return 'SOLD_OUT'
            end
            redis.call('INCR', KEYS[2])
            redis.call('SADD', KEYS[1], ARGV[1])
            return 'ISSUED'
            """, String.class);

    private final StringRedisTemplate redisTemplate;

    public IssueResult tryIssue(Long couponId, Long userId, int totalQuantity) {
        String result = redisTemplate.execute(
                ISSUE_SCRIPT,
                List.of(usersKey(couponId), countKey(couponId)),
                String.valueOf(userId), String.valueOf(totalQuantity)
        );
        return IssueResult.valueOf(result);
    }

    public long issuedCount(Long couponId) {
        String value = redisTemplate.opsForValue().get(countKey(couponId));
        return value == null ? 0 : Long.parseLong(value);
    }

    public void reset(Long couponId) {
        redisTemplate.delete(List.of(usersKey(couponId), countKey(couponId)));
    }

    private String usersKey(Long couponId) {
        return "coupon:" + couponId + ":users";   // 발급받은 사용자 Set (중복 방지)
    }

    private String countKey(Long couponId) {
        return "coupon:" + couponId + ":count";   // 발급 수 카운터
    }
}
