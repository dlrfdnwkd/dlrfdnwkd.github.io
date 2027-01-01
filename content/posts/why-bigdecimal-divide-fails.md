---
title: 오류를 고쳤는데 왜 33.3%가 30%로 나왔을까
description: BigDecimal은 나누어떨어지지 않으면 예외를 냅니다. 반올림으로 막은 뒤에는 계산 순서 때문에 값이 틀릴 수 있습니다.
date: 2027-01-01
category: Java
tags: [Java, BigDecimal, 반올림]
coverText: 1 ÷ 3 × 100
---

## 겪은 일

전체 금액 가운데 얼마를 받았는지 퍼센트로 보여 주는 화면이 있었습니다. 금액이라 `BigDecimal`로 계산했습니다. 이 계산을 두 번 고쳤습니다.

**첫 번째는 오류였습니다.** 나누어떨어지지 않는 금액이 들어오면 예외가 났습니다. 소수 첫째 자리에서 반올림하게 고쳤습니다.

**두 번째는 몇 달 뒤에 고친 틀린 숫자였습니다.** 오류는 없어졌는데 퍼센트의 뒷자리가 사라졌습니다. 나누고 나서 100을 곱한 것이 원인이었습니다. 100을 먼저 곱하게 순서를 바꿨습니다.

## 먼저 결론

- `BigDecimal`로 나눌 때는 **자릿수와 반올림 방법을 꼭 정합니다.**
- **반올림은 마지막에 한 번만** 합니다.

```java
done.multiply(BigDecimal.valueOf(100))
    .divide(total, 1, RoundingMode.HALF_UP);
```

## 왜 오류가 날까

이 글을 위해 새로 만든 예제입니다.

```text
1 / 2 = 0.5
1 / 4 = 0.25
1 / 3 = ArithmeticException: Non-terminating decimal expansion; no exact representable decimal result.
```

`BigDecimal`은 정확한 값을 담으려고 만든 타입입니다. 1 ÷ 3은 0.333…으로 끝없이 이어져 정확히 담을 수 없습니다. 몇 자리에서 자를지 정해 주지 않으면 마음대로 자르지 않고 예외를 냅니다.

그래서 이 오류는 **자료에 따라** 나타납니다. 2나 4로 나눌 때는 멀쩡하다가 3으로 나누는 순간 멈춥니다. 시험할 때 100이나 1000처럼 딱 떨어지는 금액만 넣으면 놓치기 쉽습니다.

## 왜 숫자가 틀릴까

예외를 없애려고 이렇게 고치기 쉽습니다.

```java
done.divide(total, 1, RoundingMode.HALF_UP)
    .multiply(BigDecimal.valueOf(100));
```

1 ÷ 3을 소수 첫째 자리까지만 남기면 0.3입니다. 여기에 100을 곱하면 30입니다. 사라진 0.0333…은 돌아오지 않습니다.

| 계산 | 먼저 반올림 | 마지막에 반올림 |
|---|---|---|
| 1 ÷ 2 | 50.0% | 50.0% |
| 1 ÷ 3 | **30.0%** | 33.3% |
| 2 ÷ 3 | **70.0%** | 66.7% |
| 1 ÷ 30 | **0.0%** | 3.3% |

먼저 반올림하면 결과가 0%, 10%, 20%처럼 **10% 단위로만** 나옵니다. 조금이라도 받은 금액이 0%로 보일 수도 있습니다.

오류보다 이쪽이 더 늦게 드러납니다. 화면은 잘 나오고 숫자도 그럴듯하기 때문입니다.

## 그냥 double을 쓰면 안 될까

`double`은 1 ÷ 3에서 예외를 내지 않습니다. 대신 말없이 가까운 값으로 바꿉니다.

```text
1 / 3 = 0.3333333333333333
0.1 + 0.2 = 0.30000000000000004
```

화면에 보여 줄 비율만 계산한다면 쓸 수 있습니다. 하지만 금액을 더하고 비교하는 곳에서는 작은 차이가 쌓이므로 `BigDecimal`을 씁니다.

## 0으로 나누는 경우

자릿수를 정해도 0으로 나누면 예외가 납니다. 전체 금액이 0이면 나누기 전에 따로 처리합니다. 이때 비교는 `equals`가 아니라 `compareTo`로 합니다. `equals`는 `0`과 `0.00`을 다르다고 보기 때문입니다.

```java
if (total.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
```

## 정리

나눗셈이 있는 코드는 이 네 가지로 시험합니다.

1. **3으로 나누는** 경우
2. 전체에 비해 **아주 작은** 경우 (1 ÷ 30)
3. 전체가 **0인** 경우
4. 손으로 계산한 값과 **같은지**

오류가 사라진 것만 보지 말고, 나온 숫자가 맞는지까지 봅니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/bigdecimal-divide/BigDecimalDivide.java)
- [Java 17: BigDecimal](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/math/BigDecimal.html)
- [Java 17: RoundingMode](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/math/RoundingMode.html)
