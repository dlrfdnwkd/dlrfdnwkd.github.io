---
title: 날짜가 왜 가끔만 다르게 나올까
description: 여러 요청이 SimpleDateFormat 하나를 함께 쓰면 남의 날짜가 섞입니다. 가끔만 나타나던 날짜 오류의 원인과 고친 방법입니다.
date: 2027-01-01
category: Java
tags: [Java, 동시성, 날짜]
coverText: static SimpleDateFormat
---

## 겪은 일

날짜를 글자로 바꾸는 공통 함수가 있었습니다. 대부분은 잘 나왔지만 **가끔 틀린 날짜가 나오거나 예외가 났습니다.** 예외는 날짜와 상관없어 보이는 `ArrayIndexOutOfBoundsException`이었습니다.

원인은 날짜 모양을 정하는 `SimpleDateFormat`을 **하나만 만들어 모든 요청이 함께 쓴 것**이었습니다.

요청을 처리하는 스레드마다 하나씩 따로 쓰도록 고쳤습니다. 그리고 여러 스레드가 서로 다른 날짜를 한꺼번에 바꾸는 테스트를 더했습니다.

## 먼저 결론

- `SimpleDateFormat`은 **여러 스레드가 함께 쓰면 안 됩니다.**
- 새로 만드는 코드라면 함께 써도 되는 **`DateTimeFormatter`**를 씁니다.

## 왜 날짜가 섞일까

`SimpleDateFormat`은 날짜를 바꿀 때 그 날짜를 **자기 안에 잠깐 적어 둡니다.** 메모장이 하나뿐인 셈입니다.

1. 첫 번째 요청이 메모장에 `2005-05-15`를 적습니다.
2. 그 사이 두 번째 요청이 같은 메모장에 `2008-08-18`을 적습니다.
3. 첫 번째 요청이 메모장을 읽으면 `2008-08-18`이 나옵니다.

적는 도중에 읽으면 앞뒤가 맞지 않는 값이 되어 예외가 나기도 합니다.

이 글을 위해 새로 만든 예제로 확인했습니다. 스레드마다 자기 날짜 하나만 십만 번씩 바꿉니다. 먼저 혼자 쓸 때입니다.

```java
static final SimpleDateFormat shared = new SimpleDateFormat("yyyy-MM-dd");
```

```text
1. 하나를 혼자 쓰기
   100,000번 가운데 틀린 날짜 0번, 예외 0번
```

같은 코드를 여덟 스레드가 함께 쓰면 이렇게 됩니다.

```text
2. 하나를 여덟 스레드가 함께 쓰기
   800,000번 가운데 틀린 날짜 274,099번, 예외 496,996번
   첫 예외: ArrayIndexOutOfBoundsException
   2001-01-11 → 2006-06-16
   2004-04-14 → 2007-07-17
   2008-08-18 → 2006-06-16
```

화살표 왼쪽이 맞는 날짜이고 오른쪽이 실제로 나온 날짜입니다. 횟수는 **돌릴 때마다 달라집니다.** 일부러 쉬지 않고 부른 예제라서 훨씬 자주 틀렸습니다. 실제 서비스에서는 두 요청이 아주 짧은 순간에 겹쳐야 하므로 가끔만 나타납니다.

그래서 이 오류는 찾기 어렵습니다.

- 혼자 시험하면 언제나 맞습니다.
- 같은 자료로 다시 해 보면 잘 됩니다.
- 예외 없이 **그럴듯한 다른 날짜**가 나오면 틀린 줄도 모릅니다.

## 고치기: 스레드마다 하나씩

```java
static final ThreadLocal<SimpleDateFormat> perThread =
        ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

perThread.get().format(date);
```

`ThreadLocal`은 스레드마다 자기 것을 따로 갖게 합니다. 처음 부를 때 하나를 만들고, 그 뒤에는 만든 것을 다시 씁니다.

```text
3. 스레드마다 하나씩 쓰기
   800,000번 가운데 틀린 날짜 0번, 예외 0번
```

이미 여러 곳에서 쓰는 공통 함수라면, 부르는 쪽을 바꾸지 않고 안쪽만 고칠 수 있는 방법입니다.

## 새 코드라면: DateTimeFormatter

Java 8부터 있는 `DateTimeFormatter`는 만든 뒤에 바뀌지 않습니다. 안에 적어 두는 것이 없어서 하나를 함께 써도 됩니다.

```java
static final DateTimeFormatter modern = DateTimeFormatter.ofPattern("yyyy-MM-dd");

modern.format(localDate);
```

```text
4. DateTimeFormatter를 함께 쓰기
   800,000번 가운데 틀린 날짜 0번, 예외 0번
```

다만 `Date` 대신 `LocalDate` 같은 새 날짜 타입과 함께 써야 합니다.

## 정리

`static`으로 하나만 두고 함께 쓰는 객체가 있으면 이렇게 확인합니다.

1. 쓰는 동안 **자기 안의 값이 바뀌는가**
2. 설명서에 **여러 스레드가 함께 써도 된다**고 적혀 있는가
3. 테스트가 **여러 스레드로, 서로 다른 값**을 넣는가

모두 같은 날짜를 넣으면 섞여도 결과가 같아 보입니다. 서로 다른 값을 넣어야 드러납니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/shared-date-format/SharedDateFormat.java)
- [Java 17: SimpleDateFormat](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/text/SimpleDateFormat.html)
- [Java 17: DateTimeFormatter](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/format/DateTimeFormatter.html)
- [Java 17: ThreadLocal](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ThreadLocal.html)
