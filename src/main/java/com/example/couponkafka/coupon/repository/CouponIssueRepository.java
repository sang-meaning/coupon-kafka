package com.example.couponkafka.coupon.repository;

import com.example.couponkafka.coupon.domain.CouponIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CouponIssueRepository extends JpaRepository<CouponIssue, Long> {

    long countByCouponId(Long couponId);

    @Modifying
    @Query("delete from CouponIssue i where i.couponId = :couponId")
    int deleteAllByCouponId(@Param("couponId") Long couponId);
}
