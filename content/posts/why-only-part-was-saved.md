---
title: 오류가 났는데 왜 데이터가 일부만 저장됐을까
description: 고객 문의를 재현하다가 트랜잭션이 없는 코드를 찾았습니다. 언제 일부만 남는지 여섯 가지 경우를 직접 돌려 봤습니다.
date: 2026-12-27
category: Spring
tags: [Spring, 트랜잭션, 프록시]
coverText: "@Transactional"
---

## 겪은 일

고객 문의가 들어왔습니다. 오류가 났는데 데이터가 일부만 저장되어 있었습니다.

처음에는 고객이 실수한 줄 알았습니다. 그런데 같은 상황을 재현하다가 원인을 찾았습니다. 고객의 실수가 아니었습니다. **트랜잭션이 없었습니다.**

`@Transactional`을 붙여서 고쳤습니다.

## 먼저 결론

함께 저장되어야 하는 일은 **하나의 트랜잭션으로 묶어야 합니다.** 묶지 않으면 저장 하나하나가 따로 확정됩니다. 뒤에서 오류가 나도 앞에서 확정된 것은 돌아오지 않습니다.

## 왜 일부만 남을까

아래는 이 글을 위해 새로 만든 예제입니다. 주문을 저장하고, 이어서 주문 상품을 저장합니다. 상품 저장은 일부러 실패하게 했습니다.

```java
public void noTransaction() {
    saveOrder();              // 여기서 이미 확정된다
    failWhileSavingItem();    // 여기서 오류가 난다
}
```

DB 연결은 보통 **자동 커밋** 상태입니다. SQL 한 문장이 끝날 때마다 바로 확정한다는 뜻입니다. 그래서 상품 저장이 실패했을 때 주문은 이미 저장된 뒤입니다.

`@Transactional`을 붙이면 스프링이 자동 커밋을 끄고, 메서드가 끝날 때 한 번에 확정합니다. 도중에 `RuntimeException`이 밖으로 나오면 모두 되돌립니다.

```java
@Transactional
public void withTransaction() {
    saveOrder();
    failWhileSavingItem();
}
```

## 붙이기만 하면 끝일까

`@Transactional`이 있어도 일부만 남는 경우가 있습니다. Spring Boot 4.2.1과 H2 메모리 DB로 여섯 가지를 돌려 봤습니다.

| 경우 | 남은 주문 | 밖으로 나온 예외 |
|---|---|---|
| 1. 트랜잭션 없음 | **1건** | `DataIntegrityViolationException` |
| 2. 트랜잭션 있음 | 0건 | `DataIntegrityViolationException` |
| 3. 같은 클래스 안에서 부름 | **1건** | `DataIntegrityViolationException` |
| 4. 예외를 잡고 넘어감 | **1건** | 없음 |
| 5. 체크 예외가 나감 | **1건** | `IOException` |
| 6. 체크 예외 + `rollbackFor` | 0건 | `IOException` |

모두 0건이어야 맞습니다. 1번뿐 아니라 3, 4, 5번에서도 주문이 남았습니다.

### 같은 클래스 안에서 부르면

```java
public void callInside() {
    this.withTransaction();   // @Transactional이 적용되지 않는다
}
```

트랜잭션은 메서드가 스스로 시작하지 않습니다. 스프링이 객체 앞에 세운 대리인, **프록시**가 시작합니다. `this`는 프록시가 아니라 진짜 객체이므로 프록시를 지나지 않습니다. `callInside`에도 `@Transactional`을 붙이거나, 메서드를 다른 클래스로 옮깁니다.

### 예외를 잡고 넘어가면

프록시는 예외가 밖으로 나와야 실패를 압니다. 안에서 잡고 넘어가면 성공으로 보고 커밋합니다. 부른 쪽에도 예외가 가지 않아 더 찾기 어렵습니다. 기록을 남겼다면 예외를 다시 던집니다.

### 체크 예외가 나가면

스프링은 기본으로 `RuntimeException`과 `Error`에만 롤백합니다. `IOException` 같은 체크 예외에도 되돌리려면 적어 주어야 합니다.

```java
@Transactional(rollbackFor = IOException.class)
```

## 정리

"일부만 저장됐다"는 문의를 받으면 이 순서로 봅니다.

1. 함께 저장되어야 하는 일이 트랜잭션 하나로 묶여 있는가
2. 그 메서드를 다른 클래스에서 부르는가
3. 예외를 안에서 잡고 넘어가지 않는가
4. 체크 예외가 나가지 않는가

## 참고

- [돌려 본 예제 전체](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/tree/main/examples/transactional)
- [Spring Framework - Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)
- [Spring Framework - Rolling Back a Declarative Transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html)
- [내가 정리한 문서: 스프링 핵심](https://github.com/dlrfdnwkd/computer-science/blob/main/Backend/%EC%8A%A4%ED%94%84%EB%A7%81%20%ED%95%B5%EC%8B%AC.md)
