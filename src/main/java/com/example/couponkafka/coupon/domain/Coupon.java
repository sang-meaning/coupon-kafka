package com.example.couponkafka.coupon.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 선착순 한정 수량 쿠폰.
 * issuedQuantity 는 v2(DB 락) 방식에서만 사용하는 발급 카운터다.
 */
@Entity
@Table(name = "coupon")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int totalQuantity;

    @Column(nullable = false)
    private int issuedQuantity;

    public Coupon(String name, int totalQuantity) {
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.issuedQuantity = 0;
    }

    public boolean isSoldOut() {
        return issuedQuantity >= totalQuantity;
    }

    public void increaseIssued() {
        if (isSoldOut()) {
            throw new IllegalStateException("이미 모두 발급된 쿠폰입니다. couponId=" + id);
        }
        issuedQuantity++;
    }

    public void reset() {
        this.issuedQuantity = 0;
    }
}
