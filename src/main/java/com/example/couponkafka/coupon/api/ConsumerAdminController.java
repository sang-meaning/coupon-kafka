package com.example.couponkafka.coupon.api;

import com.example.couponkafka.coupon.kafka.ConsumerSettings;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/consumer")
@RequiredArgsConstructor
public class ConsumerAdminController {

    private final ConsumerSettings consumerSettings;

    @GetMapping("/delay")
    public DelayResponse getDelay() {
        return new DelayResponse(consumerSettings.delayMs());
    }

    @PostMapping("/delay")
    public DelayResponse setDelay(@RequestParam long ms) {
        consumerSettings.setDelayMs(ms);
        return new DelayResponse(consumerSettings.delayMs());
    }

    public record DelayResponse(long delayMs) {
    }
}
