package com.example.couponkafka.coupon;

import com.example.couponkafka.coupon.domain.Coupon;
import com.example.couponkafka.coupon.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** 쿠폰 테이블이 비어 있으면 테스트용 쿠폰(1,000장)을 하나 만든다. */
@Slf4j
@Component
@RequiredArgsConstructor
public class CouponDataInitializer implements ApplicationRunner {

    private final CouponRepository couponRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (couponRepository.count() == 0) {
            Coupon coupon = couponRepository.save(new Coupon("선착순 1000장 쿠폰", 1000));
            log.info("테스트 쿠폰 생성: id={}, total={}", coupon.getId(), coupon.getTotalQuantity());
        }
    }
}
