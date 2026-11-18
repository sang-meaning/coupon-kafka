package com.example.couponkafka.coupon.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String COUPON_ISSUE_TOPIC = "coupon-issue";

    /** 앱 시작 시 토픽이 없으면 만든다. 이미 있으면 파티션 수를 줄이지는 않는다. */
    @Bean
    public NewTopic couponIssueTopic(@Value("${coupon.kafka.partitions:3}") int partitions) {
        return TopicBuilder.name(COUPON_ISSUE_TOPIC)
                .partitions(partitions)
                .replicas(1)
                .build();
    }
}
