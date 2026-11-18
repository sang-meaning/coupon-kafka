package com.example.couponkafka.coupon.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 컨슈머 그룹 B: 같은 발급 이벤트를 따로 받아 알림을 보냈다고 가정하고 개수만 센다 (fan-out 확인용).
 */
@Component
public class CouponNotificationConsumer {

    private final AtomicLong notifiedCount = new AtomicLong();

    @KafkaListener(topics = KafkaTopicConfig.COUPON_ISSUE_TOPIC, groupId = "coupon-issue-notify")
    public void consume(String message) {
        notifiedCount.incrementAndGet();
    }

    public long notifiedCount() {
        return notifiedCount.get();
    }

    public void reset() {
        notifiedCount.set(0);
    }
}
