package com.example.couponkafka.coupon.api;

import com.example.couponkafka.coupon.domain.IssueResult;
import com.example.couponkafka.coupon.service.AsyncCouponIssueService;
import com.example.couponkafka.coupon.service.SyncCouponIssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

import java.util.function.Supplier;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CouponIssueController {

    private final SyncCouponIssueService syncCouponIssueService;
    private final AsyncCouponIssueService asyncCouponIssueService;

    /** v1: 락 없는 동기 발급 */
    @PostMapping("/v1/coupons/{couponId}/issue")
    public IssueResponse issueV1(@PathVariable Long couponId, @RequestBody IssueRequest request) {
        return handle(() -> syncCouponIssueService.issueNaive(couponId, request.userId()));
    }

    /** v2: DB 비관적 락 동기 발급 */
    @PostMapping("/v2/coupons/{couponId}/issue")
    public IssueResponse issueV2(@PathVariable Long couponId, @RequestBody IssueRequest request) {
        return handle(() -> syncCouponIssueService.issueWithLock(couponId, request.userId()));
    }

    /** v3: Redis 판정 + Kafka 비동기 저장 */
    @PostMapping("/v3/coupons/{couponId}/issue")
    public IssueResponse issueV3(@PathVariable Long couponId, @RequestBody IssueRequest request) {
        return new IssueResponse(asyncCouponIssueService.issue(couponId, request.userId()));
    }

    private IssueResponse handle(Supplier<IssueResult> action) {
        try {
            return new IssueResponse(action.get());
        } catch (DataIntegrityViolationException e) {
            return new IssueResponse(IssueResult.DUPLICATE);
        }
    }

    public record IssueRequest(Long userId) {
    }

    public record IssueResponse(IssueResult result) {
    }
}
