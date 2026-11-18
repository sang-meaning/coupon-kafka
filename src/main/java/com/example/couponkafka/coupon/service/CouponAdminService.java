package com.example.couponkafka.coupon.service;

import com.example.couponkafka.coupon.domain.Coupon;
import com.example.couponkafka.coupon.kafka.CouponNotificationConsumer;
import com.example.couponkafka.coupon.redis.CouponRedisRepository;
import com.example.couponkafka.coupon.repository.CouponIssueRepository;
import com.example.couponkafka.coupon.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** 테스트 준비·검증용: 쿠폰 생성, 결과 집계, 초기화 */
@Service
@RequiredArgsConstructor
public class CouponAdminService {

    private final CouponRepository couponRepository;
    private final CouponIssueRepository couponIssueRepository;
    private final CouponRedisRepository couponRedisRepository;
    private final CouponNotificationConsumer couponNotificationConsumer;

    @Transactional
    public Long create(String name, int totalQuantity) {
        return couponRepository.save(new Coupon(name, totalQuantity)).getId();
    }

    @Transactional(readOnly = true)
    public CouponStats stats(Long couponId) {
        Coupon coupon = find(couponId);
        long issuedRows = couponIssueRepository.countByCouponId(couponId);
        long redisIssued = couponRedisRepository.issuedCount(couponId);
        return new CouponStats(
                couponId,
                coupon.getTotalQuantity(),
                coupon.getIssuedQuantity(),
                issuedRows,
                Math.max(0, issuedRows - coupon.getTotalQuantity()),
                redisIssued,
                Math.max(0, redisIssued - issuedRows),
                couponNotificationConsumer.notifiedCount()
        );
    }

    @Transactional
    public void reset(Long couponId) {
        Coupon coupon = find(couponId);
        couponIssueRepository.deleteAllByCouponId(couponId);
        coupon.reset();
        couponRedisRepository.reset(couponId);
        couponNotificationConsumer.reset();
    }

    private Coupon find(Long couponId) {
        return couponRepository.findById(couponId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "쿠폰이 없습니다. couponId=" + couponId));
    }

    /**
     * @param issuedCounter v2 방식에서 올린 카운터 값
     * @param issuedRows    실제 coupon_issue 행 수 (진짜 발급 수)
     * @param overIssued    한도를 넘어 발급된 수 (0이어야 정상)
     * @param redisIssued   v3에서 Redis가 발급 처리한 수 (컨슈머가 다 처리하면 issuedRows와 같아야 함)
     * @param pendingRows   v3에서 Redis는 발급했지만 아직 DB에 저장되지 않은 수 (컨슈머가 밀린 양)
     * @param notifiedCount v3에서 알림 컨슈머(그룹 B)가 받은 이벤트 수
     */
    public record CouponStats(Long couponId, int totalQuantity, int issuedCounter, long issuedRows, long overIssued,
                              long redisIssued, long pendingRows, long notifiedCount) {
    }
}
