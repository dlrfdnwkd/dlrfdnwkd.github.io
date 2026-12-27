---
title: DB는 한가한데 API는 왜 멈출까
description: 연결 풀이 바닥나면 DB가 놀고 있어도 요청은 기다립니다. 풀 크기를 늘리기 전에 볼 것을 정리합니다.
date: 2026-12-27
category: 서버
tags: [연결 풀, HikariCP, DB]
coverText: 연결 풀
draft: true
---

> **아직 초안입니다.** 경험을 묻는 칸을 채우고 함께 고친 뒤에 공개합니다.

## 겪은 일

**[물어볼 것]** 서버가 느려지거나 멈춰서 원인을 찾아본 적이 있나요? 처음에는 무엇을 의심했고, 실제 원인은 무엇이었나요?

## 먼저 결론

풀 크기보다 **연결을 쥐고 있는 시간**을 먼저 봅니다. 돌려주지 않는 코드가 있으면 풀을 늘려도 다시 바닥납니다.

## 연결은 몇 개가 필요할까

평균으로 필요한 수는 **초당 쓰는 횟수 × 한 번 쥐고 있는 시간**입니다.

| 초당 트랜잭션 | 쥐고 있는 시간 | 평균 필요한 연결 |
|---|---|---|
| 200 | 10ms | 2 |
| 200 | 50ms | 10 |
| 200 | 2초 | 400 |

셋째 줄은 트랜잭션 안에서 느린 외부 API를 부를 때 생깁니다. 풀을 키울 문제가 아니라 외부 호출을 트랜잭션 밖으로 뺄 문제입니다.

## 기다리는 시간에도 끝이 있다

HikariCP는 연결을 기본 30초까지 기다립니다. 그 뒤에는 오류를 냅니다.

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      connection-timeout: 3000          # 3초. 사용자가 기다릴 수 있는 만큼만
      leak-detection-threshold: 10000   # 10초 넘게 쥐고 있으면 경고
```

위의 숫자는 예시입니다. 서비스에 맞는 값은 재 보고 정합니다.

## 보는 순서

1. 기다리는 요청 수와 연결을 쥐고 있는 시간을 봅니다.
2. 쥐고 있는 시간이 길면 느린 쿼리, 트랜잭션 안의 외부 호출, 잠금 대기를 찾습니다.
3. 쥐고 있는 시간이 짧고 DB에 여유가 있을 때만 풀을 조금 늘립니다.

**[물어볼 것]** 실제로 확인한 순서와 고친 방법은 무엇이었나요? 고치기 전과 뒤를 잰 값이 있나요?

## 참고

- [HikariCP](https://github.com/brettwooldridge/HikariCP)
- [HikariCP - About Pool Sizing](https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing)
- [내가 정리한 문서: DB 연결 풀](https://github.com/dlrfdnwkd/computer-science/blob/main/Backend/DB%20%EC%97%B0%EA%B2%B0%20%ED%92%80.md)
