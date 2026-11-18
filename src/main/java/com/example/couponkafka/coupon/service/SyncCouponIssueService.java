package com.example.couponkafka.coupon.service;

import com.example.couponkafka.coupon.domain.Coupon;
import com.example.couponkafka.coupon.domain.CouponIssue;
import com.example.couponkafka.coupon.domain.IssueResult;
import com.example.couponkafka.coupon.repository.CouponIssueRepository;
import com.example.couponkafka.coupon.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * 2단계 기준(baseline) 버전: Kafka 없이 요청 스레드에서 바로 DB에 저장한다.
 *
 * v1 (naive)  : 발급 건수를 세고 남아 있으면 저장. 락이 없어서 동시 요청이 몰리면 초과 발급이 생긴다.
 * v2 (DB 락)  : 쿠폰 행을 SELECT ... FOR UPDATE 로 잠그고 카운터를 올린다. 정확하지만 요청이 한 줄로 서서 느려진다.
 *
 * 중복 발급(같은 사용자)은 두 버전 모두 DB 유니크 제약으로 막는다.
 * 제약 위반 예외는 트랜잭션 밖(컨트롤러)에서 DUPLICATE 로 변환한다.
 */
@Service
@RequiredArgsConstructor
public class SyncCouponIssueService {

    private final CouponRepository couponRepository;
    private final CouponIssueRepository couponIssueRepository;

    @Transactional
    public IssueResult issueNaive(Long couponId, Long userId) {
        Coupon coupon = couponRepository.findById(couponId).orElseThrow(() -> notFound(couponId));

        long issuedCount = couponIssueRepository.countByCouponId(couponId);
        if (issuedCount >= coupon.getTotalQuantity()) {
            return IssueResult.SOLD_OUT;
        }

        couponIssueRepository.saveAndFlush(new CouponIssue(couponId, userId));
        return IssueResult.ISSUED;
    }

    @Transactional
    public IssueResult issueWithLock(Long couponId, Long userId) {
        Coupon coupon = couponRepository.findByIdForUpdate(couponId).orElseThrow(() -> notFound(couponId));

        if (coupon.isSoldOut()) {
            return IssueResult.SOLD_OUT;
        }

        coupon.increaseIssued();
        couponIssueRepository.saveAndFlush(new CouponIssue(couponId, userId));
        return IssueResult.ISSUED;
    }

    private ResponseStatusException notFound(Long couponId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "쿠폰이 없습니다. couponId=" + couponId);
    }
}
