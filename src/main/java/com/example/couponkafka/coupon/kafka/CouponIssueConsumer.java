package com.example.couponkafka.coupon.kafka;

import com.example.couponkafka.coupon.domain.CouponIssue;
import com.example.couponkafka.coupon.repository.CouponIssueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 컨슈머 그룹 A: 발급 이벤트를 DB에 저장한다.
 * concurrency = 컨슈머 스레드 수. 파티션 수보다 크면 남는 스레드는 논다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CouponIssueConsumer {

    private final CouponIssueRepository couponIssueRepository;
    private final ConsumerSettings consumerSettings;

    @KafkaListener(
            topics = KafkaTopicConfig.COUPON_ISSUE_TOPIC,
            groupId = "coupon-issue-db",
            concurrency = "${coupon.consumer.concurrency:3}"
    )
    public void consume(String message) throws InterruptedException {
        long delayMs = consumerSettings.delayMs();
        if (delayMs > 0) {
            Thread.sleep(delayMs);   // 실험용 처리 지연
        }
        CouponIssueEvent event = CouponIssueEvent.parse(message);
        try {
            couponIssueRepository.save(new CouponIssue(event.couponId(), event.userId()));
        } catch (DataIntegrityViolationException e) {
            // 같은 메시지가 다시 들어와도(재처리) 한 번만 저장되게 한다: 멱등 처리
            log.warn("이미 저장된 발급 건이라 건너뜀: {}", message);
        }
    }
}
