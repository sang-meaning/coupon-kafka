package com.example.couponkafka.coupon.service;

import com.example.couponkafka.coupon.domain.IssueResult;
import com.example.couponkafka.coupon.kafka.CouponIssueEvent;
import com.example.couponkafka.coupon.kafka.CouponIssueProducer;
import com.example.couponkafka.coupon.redis.CouponRedisRepository;
import com.example.couponkafka.coupon.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v3: Redis로 선착순 판정 → Kafka로 이벤트 발행 → 바로 응답.
 * DB 저장은 CouponIssueConsumer가 자기 속도로 처리한다.
 */
@Service
@RequiredArgsConstructor
public class AsyncCouponIssueService {

    private final CouponRepository couponRepository;
    private final CouponRedisRepository couponRedisRepository;
    private final CouponIssueProducer couponIssueProducer;

    /** 쿠폰 총수량은 바뀌지 않으니 한 번만 DB에서 읽어 메모리에 둔다 (요청마다 DB 조회 방지) */
    private final Map<Long, Integer> totalQuantityCache = new ConcurrentHashMap<>();

    public IssueResult issue(Long couponId, Long userId) {
        IssueResult result = couponRedisRepository.tryIssue(couponId, userId, totalQuantity(couponId));
        if (result == IssueResult.ISSUED) {
            couponIssueProducer.send(new CouponIssueEvent(couponId, userId));
        }
        return result;
    }

    private int totalQuantity(Long couponId) {
        return totalQuantityCache.computeIfAbsent(couponId, id -> couponRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "쿠폰이 없습니다. couponId=" + id))
                .getTotalQuantity());
    }
}
