package com.example.couponkafka.coupon.service;

import com.example.couponkafka.coupon.domain.Coupon;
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

    @Transactional
    public Long create(String name, int totalQuantity) {
        return couponRepository.save(new Coupon(name, totalQuantity)).getId();
    }

    @Transactional(readOnly = true)
    public CouponStats stats(Long couponId) {
        Coupon coupon = find(couponId);
        long issuedRows = couponIssueRepository.countByCouponId(couponId);
        return new CouponStats(
                couponId,
                coupon.getTotalQuantity(),
                coupon.getIssuedQuantity(),
                issuedRows,
                Math.max(0, issuedRows - coupon.getTotalQuantity())
        );
    }

    @Transactional
    public void reset(Long couponId) {
        Coupon coupon = find(couponId);
        couponIssueRepository.deleteAllByCouponId(couponId);
        coupon.reset();
    }

    private Coupon find(Long couponId) {
        return couponRepository.findById(couponId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "쿠폰이 없습니다. couponId=" + couponId));
    }

    /**
     * @param issuedCounter v2 방식에서 올린 카운터 값
     * @param issuedRows    실제 coupon_issue 행 수 (진짜 발급 수)
     * @param overIssued    한도를 넘어 발급된 수 (0이어야 정상)
     */
    public record CouponStats(Long couponId, int totalQuantity, int issuedCounter, long issuedRows, long overIssued) {
    }
}
