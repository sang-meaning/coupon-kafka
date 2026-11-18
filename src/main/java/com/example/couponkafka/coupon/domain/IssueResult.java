package com.example.couponkafka.coupon.domain;

public enum IssueResult {
    ISSUED,     // 발급 성공
    SOLD_OUT,   // 수량 소진
    DUPLICATE   // 이미 발급받은 사용자
}
