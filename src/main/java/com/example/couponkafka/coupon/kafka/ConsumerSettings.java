package com.example.couponkafka.coupon.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 실험용 컨슈머 설정. 앱을 재시작하지 않고 관리 API로 바꿀 수 있다.
 * delayMs: 메시지 1건 처리마다 추가로 쉬는 시간 (느린 DB나 외부 API 호출을 흉내 냄)
 */
@Component
public class ConsumerSettings {

    private final AtomicLong delayMs;

    public ConsumerSettings(@Value("${coupon.consumer.delay-ms:0}") long initialDelayMs) {
        this.delayMs = new AtomicLong(initialDelayMs);
    }

    public long delayMs() {
        return delayMs.get();
    }

    public void setDelayMs(long value) {
        delayMs.set(Math.max(0, value));
    }
}
