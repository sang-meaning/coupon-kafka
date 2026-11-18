package com.example.couponkafka.coupon.api;

import com.example.couponkafka.coupon.service.CouponAdminService;
import com.example.couponkafka.coupon.service.CouponAdminService.CouponStats;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupons")
@RequiredArgsConstructor
public class CouponAdminController {

    private final CouponAdminService couponAdminService;

    @PostMapping
    public CreateResponse create(@RequestBody CreateRequest request) {
        return new CreateResponse(couponAdminService.create(request.name(), request.totalQuantity()));
    }

    @GetMapping("/{couponId}/stats")
    public CouponStats stats(@PathVariable Long couponId) {
        return couponAdminService.stats(couponId);
    }

    @PostMapping("/{couponId}/reset")
    public CouponStats reset(@PathVariable Long couponId) {
        couponAdminService.reset(couponId);
        return couponAdminService.stats(couponId);
    }

    public record CreateRequest(String name, int totalQuantity) {
    }

    public record CreateResponse(Long couponId) {
    }
}
