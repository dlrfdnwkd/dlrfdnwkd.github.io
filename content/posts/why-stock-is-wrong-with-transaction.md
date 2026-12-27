---
title: 트랜잭션을 걸었는데 재고는 왜 틀릴까
description: 두 요청이 같은 재고를 읽고 각자 저장하면 하나가 사라집니다. 막는 방법 세 가지를 비교합니다.
date: 2026-12-27
category: DB
tags: [트랜잭션, 잠금, SQL]
coverText: 10 - 1 - 1 = 9 ?
draft: true
---

> **아직 초안입니다.** 경험을 묻는 칸을 채우고 함께 고친 뒤에 공개합니다.

## 겪은 일

**[물어볼 것]** 두 사람이 같은 데이터를 동시에 고쳐서 한쪽이 사라진 적이 있나요? 재고가 아니어도 됩니다. 결재, 문서, 수량도 좋습니다.

## 먼저 결론

트랜잭션은 "모두 성공하거나 모두 취소"를 지켜 줍니다. 하지만 PostgreSQL과 MySQL의 기본 설정에서는 **다른 요청이 같은 값을 읽는 것**까지 막아 주지 않습니다.

## 무엇이 위험할까

```sql
-- 두 요청이 모두 10을 읽으면, 두 개를 팔아도 9가 된다
SELECT stock FROM product WHERE id = 1;       -- 10
UPDATE product SET stock = 9 WHERE id = 1;
```

## 막는 방법 세 가지

### 한 문장으로 처리하기

```sql
UPDATE product SET stock = stock - 1
WHERE id = 1 AND stock > 0;   -- 바뀐 행이 0이면 품절
```

가장 단순하므로 먼저 생각합니다.

### 읽을 때 잠그기

`SELECT ... FOR UPDATE`로 읽으면 같은 행을 잠그려는 다른 요청은 앞의 트랜잭션이 끝날 때까지 기다립니다. 충돌이 잦을 때 어울립니다.

### 버전 비교하기

```sql
UPDATE product SET stock = 9, version = version + 1
WHERE id = 1 AND version = 7;   -- 바뀐 행이 0이면 다시 읽고 재시도
```

사람이 오래 열어 두는 문서처럼 충돌이 드물 때 어울립니다.

**[물어볼 것]** 써 본 방법은 어느 것인가요? 왜 그 방법을 골랐나요?

## 참고

- [PostgreSQL - Transaction Isolation](https://www.postgresql.org/docs/current/transaction-iso.html)
- [MySQL 8.4 - Transaction Isolation Levels](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html)
- [내가 정리한 문서: 트랜잭션과 격리 수준](https://github.com/dlrfdnwkd/computer-science/blob/main/Database/%ED%8A%B8%EB%9E%9C%EC%9E%AD%EC%85%98%EA%B3%BC%20%EA%B2%A9%EB%A6%AC%20%EC%88%98%EC%A4%80.md)
