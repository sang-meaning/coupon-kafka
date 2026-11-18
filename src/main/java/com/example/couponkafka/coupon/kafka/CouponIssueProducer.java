package com.example.couponkafka.coupon.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CouponIssueProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * 비동기 전송: 브로커 응답을 기다리지 않고 바로 돌아온다.
     * 키를 userId로 둬서 사용자별로 같은 파티션에 들어가게 한다.
     * 전송 실패 시 Redis에서는 이미 발급 처리된 상태라 미달 발급이 생길 수 있다 (5단계에서 다룸).
     */
    public void send(CouponIssueEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.COUPON_ISSUE_TOPIC, String.valueOf(event.userId()), event.toMessage())
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("발급 이벤트 전송 실패: {}", event, ex);
                    }
                });
    }
}
