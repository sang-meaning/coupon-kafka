// 선착순 쿠폰 발급 부하테스트
// 실행 예 (PowerShell, 프로젝트 루트에서):
//   docker run --rm -v ${PWD}/k6:/scripts grafana/k6 run -e VERSION=v1 -e RATE=500 /scripts/issue-test.js
//
// 환경변수
//   VERSION   : v1(락 없음) | v2(DB 락)         기본 v1
//   RATE      : 초당 요청 수                     기본 500
//   DURATION  : 테스트 시간                      기본 20s
//   COUPON_ID : 대상 쿠폰                        기본 1
//   BASE_URL  : 앱 주소                          기본 http://host.docker.internal:8080

import http from 'k6/http';
import { check } from 'k6';
import { Counter } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://host.docker.internal:8080';
const VERSION = __ENV.VERSION || 'v1';
const COUPON_ID = __ENV.COUPON_ID || '1';

const issued = new Counter('result_issued');
const soldOut = new Counter('result_sold_out');
const duplicate = new Counter('result_duplicate');

export const options = {
  scenarios: {
    rush: {
      // 응답이 느려져도 정해진 속도로 계속 요청을 보낸다 (실제 선착순 트래픽에 가까움)
      executor: 'constant-arrival-rate',
      rate: Number(__ENV.RATE || 500),
      timeUnit: '1s',
      duration: __ENV.DURATION || '20s',
      preAllocatedVUs: 200,
      maxVUs: 1000,
    },
  },
  summaryTrendStats: ['avg', 'p(50)', 'p(95)', 'p(99)', 'max'],
};

export default function () {
  const userId = Math.floor(Math.random() * 1000000) + 1;
  const res = http.post(
    `${BASE_URL}/api/${VERSION}/coupons/${COUPON_ID}/issue`,
    JSON.stringify({ userId }),
    { headers: { 'Content-Type': 'application/json' } },
  );

  check(res, { 'status 200': (r) => r.status === 200 });

  if (res.status === 200) {
    const result = res.json('result');
    if (result === 'ISSUED') issued.add(1);
    else if (result === 'SOLD_OUT') soldOut.add(1);
    else if (result === 'DUPLICATE') duplicate.add(1);
  }
}
