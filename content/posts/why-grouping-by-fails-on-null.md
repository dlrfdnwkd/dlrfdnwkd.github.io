---
title: 배송지 하나가 비었는데 왜 목록 전체가 안 나올까
description: Java의 groupingBy는 null로 묶지 못합니다. 빈 값 하나 때문에 목록 조회가 실패하던 오류의 원인과 고친 방법입니다.
date: 2027-01-01
category: Java
tags: [Java, Stream, "null"]
coverText: groupingBy(null) → NPE
---

## 겪은 일

주문 자료를 **배송지별로 묶어** 보여 주는 목록이 있었습니다. 그런데 배송지가 비어 있는 자료가 하나라도 있으면 **목록 조회 전체가 실패했습니다.**

원인은 자료를 묶던 `groupingBy`였습니다. 묶는 기준이 `null`이면 `NullPointerException`이 납니다.

배송지가 `null`이면 빈 글자로 바꿔서 묶도록 고쳤습니다. 그리고 배송지가 없는 자료와 있는 자료를 함께 넣고, 둘 다 나오는지 확인하는 테스트를 더했습니다.

## 먼저 결론

- `Collectors.groupingBy`는 **묶는 기준이 `null`이면 예외**를 냅니다.
- 비어 있을 수 있는 값으로 묶을 때는 **`null`을 무엇으로 볼지 먼저 정합니다.**

## 왜 전체가 실패할까

이 글을 위해 새로 만든 예제입니다. 주문 네 개 가운데 2번은 배송지가 `null`, 4번은 빈 글자입니다.

```java
List<Order> orders = List.of(
        new Order(1, "서울"), new Order(2, null),
        new Order(3, "서울"), new Order(4, ""));

orders.stream().collect(Collectors.groupingBy(Order::place));
```

```text
2. 배송지로 묶기
   NullPointerException: element cannot be mapped to a null key
```

2번에서 예외가 나면 묶는 일 자체가 멈춥니다. 그래서 멀쩡한 1번과 3번도 받지 못합니다.

헷갈리기 쉬운 점이 있습니다. `HashMap`에는 `null`을 열쇠로 넣을 수 있습니다.

```text
1. HashMap에 null 열쇠 넣기: {null=1}
```

하지만 `groupingBy`는 결과를 담기 전에 **기준이 `null`인지 먼저 검사**합니다. 그래서 어떤 `Map`에 담든 예외가 납니다.

SQL과도 다릅니다. SQL의 `GROUP BY`는 `NULL`끼리 한 묶음으로 만듭니다. SQL로 묶던 일을 Java로 옮길 때 놓치기 쉽습니다.

## 고치기: null을 먼저 바꾸기

```java
groupingBy(o -> Objects.toString(o.place(), ""))
```

```text
4. null을 빈 글자로 바꿔 묶기
   "" → [2, 4]
   "서울" → [1, 3]
```

이제 모두 나옵니다. 다만 `null`인 2번과 빈 글자인 4번이 **한 묶음**이 됐습니다. 둘 다 "배송지 없음"으로 봐도 되면 이것으로 충분합니다.

둘을 나눠야 하면 다른 이름을 붙입니다.

```text
5. null에 이름을 붙여 묶기
   "" → [4]
   "(미정)" → [2]
   "서울" → [1, 3]
```

이때는 실제 자료에 나올 수 없는 이름을 골라야 합니다.

## 예외가 안 나는 쪽도 확인하기

글자를 이어 붙여 기준을 만들면 예외가 나지 않습니다. 대신 `null`이 **글자 "null"로** 바뀝니다.

```java
groupingBy(o -> "배송지: " + o.place())
```

```text
3. 글자를 붙여 묶기
   "배송지: " → [4]
   "배송지: null" → [2]
   "배송지: 서울" → [1, 3]
```

이 값을 화면에 그대로 보여 주면 사용자가 `null`이라는 글자를 보게 됩니다. 제가 고친 코드에도 이렇게 이어 붙이는 곳이 있어서 함께 고쳤습니다.

## 정리

자료를 묶는 코드는 이렇게 확인합니다.

1. 묶는 기준이 **비어 있을 수 있는 값**인가
2. `null`과 빈 글자를 **같은 것으로 볼 것인가**
3. 글자를 이어 붙이는 곳에서 **"null"이 보이지 않는가**

테스트 자료에는 **값이 빈 줄을 하나** 넣어 둡니다. 모두 채워진 자료로는 이 오류가 보이지 않습니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/null-group-key/NullGroupKey.java)
- [Java 17: Collectors](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collectors.html)
- [Java 17: HashMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html)
- [MySQL: GROUP BY와 NULL](https://dev.mysql.com/doc/refman/8.4/en/working-with-null.html)
