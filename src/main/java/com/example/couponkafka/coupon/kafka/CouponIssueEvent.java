package com.example.couponkafka.coupon.kafka;

/**
 * Kafka로 보내는 발급 이벤트. 직렬화 설정 없이 쓰려고 "couponId:userId" 문자열로 주고받는다.
 */
public record CouponIssueEvent(Long couponId, Long userId) {

    public String toMessage() {
        return couponId + ":" + userId;
    }

    public static CouponIssueEvent parse(String message) {
        String[] parts = message.split(":");
        return new CouponIssueEvent(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
    }
}
