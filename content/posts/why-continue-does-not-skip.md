---
title: continue를 썼는데 왜 건너뛰지 않을까
description: 안쪽 반복문의 continue는 안쪽만 넘깁니다. 이미 쓴 부품이 목록에 그대로 나오던 오류의 원인과 고친 방법입니다.
date: 2027-01-01
category: Java
tags: [Java, 반복문, Set]
coverText: for { for { continue } }
---

## 겪은 일

제품의 주요 부품을 보여 주면서, **이미 다른 곳에 연결한 부품은 빼는** 목록이 있었습니다. 코드에는 같은 부품이면 건너뛰라는 조건이 분명히 있었습니다. 그런데 그 조건이 **아무 일도 하지 않고 있었습니다.**

원인은 `continue`의 자리였습니다. 바깥 반복을 건너뛰어야 하는데, 안쪽 반복문 안에 있었습니다.

연결한 부품을 `Set`에 모아 두고 한 번에 확인하도록 고쳤습니다.

## 먼저 결론

- `continue`는 **자기를 감싼 가장 가까운 반복문**만 다음으로 넘깁니다.
- "목록에 있는지" 확인할 때는 안쪽 반복문 대신 `Set`을 쓰면, 틀릴 일도 확인하는 횟수도 줄어듭니다.

## 왜 건너뛰지 않을까

이 글을 위해 새로 만든 예제입니다. 네 명을 초대했고, 아직 답하지 않은 사람에게만 다시 물어보려고 합니다. 나래와 라온은 이미 답했습니다.

```java
for (String guest : invited) {
    for (String name : answered) {
        if (guest.equals(name)) continue;   // 안쪽 반복만 넘어간다
    }
    remind(guest);                          // 그래서 언제나 실행된다
}
```

```text
초대한 사람: [가람, 나래, 다온, 라온]
이미 답한 사람: [라온, 나래]
1. 안쪽에서 continue
   가람에게 다시 물어보기
   나래에게 다시 물어보기
   다온에게 다시 물어보기
   라온에게 다시 물어보기
```

이미 답한 두 사람에게도 다시 물어봅니다. `continue`를 만나면 **다음 `name`으로** 넘어갈 뿐이고, 안쪽 반복이 끝나면 `remind`가 그대로 실행됩니다. 안쪽 반복문은 돌기만 하고 아무 일도 하지 않은 셈입니다.

이 오류는 눈에 잘 띄지 않습니다.

- 예외가 나지 않습니다.
- 조건도 맞고 `continue`도 있어서, 읽으면 맞는 코드처럼 보입니다.
- 아무도 답하지 않은 자료로 시험하면 결과도 맞습니다.

## 고치기: Set으로 한 번에 확인하기

```java
Set<String> done = new HashSet<>(answered);

for (String guest : invited) {
    if (!done.contains(guest)) remind(guest);
}
```

```text
2. Set으로 확인
   가람에게 다시 물어보기
   다온에게 다시 물어보기
```

안쪽 반복문이 없어지니 `continue`도 필요 없습니다. 사람이 많을 때 확인하는 횟수도 크게 줄어듭니다. 답한 사람이 초대한 사람과 한 명도 겹치지 않을 때를 세어 봤습니다.

| 초대한 사람과 답한 사람 | 안쪽 반복문 | Set |
|---|---|---|
| 100명씩 | 10,000번 비교 | 100번 찾기 |
| 10,000명씩 | 100,000,000번 비교 | 10,000번 찾기 |

`Set`에서 찾으려면 **같다는 기준**이 맞아야 합니다. `String`은 글자가 같으면 같은 것으로 봅니다. 직접 만든 클래스를 넣는다면 `equals`와 `hashCode`를 만들어야 합니다.

예제는 짧게 쓰려고 이름으로 비교했습니다. 실제로는 이름이 같은 사람이 있을 수 있으니 회원 번호처럼 **겹치지 않는 값**으로 비교합니다.

## 다른 방법: 이름표 붙이기

Java에서는 바깥 반복문에 이름을 붙이고, 어디를 넘길지 정할 수도 있습니다.

```java
guests:
for (String guest : invited) {
    for (String name : answered) {
        if (guest.equals(name)) continue guests;
    }
    remind(guest);
}
```

결과는 같습니다. 다만 반복문이 길어지면 어디로 가는지 따라가기 어렵습니다. 그럴 때는 확인하는 부분을 `Set`이나 작은 함수로 빼는 편이 읽기 쉽습니다.

## 정리

반복문 안에 반복문이 있으면 이렇게 확인합니다.

1. `continue`와 `break`가 **어느 반복문**을 가리키는가
2. 안쪽 반복이 끝난 뒤 **무엇이 실행되는가**
3. "있는지 확인"만 한다면 **`Set`으로 바꿀 수 있는가**

시험할 때는 **빠져야 할 것이 들어 있는 자료**를 꼭 넣습니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/inner-continue/InnerContinue.java)
- [Java 언어 명세: continue](https://docs.oracle.com/javase/specs/jls/se17/html/jls-14.html#jls-14.16)
- [Java 17: Set](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Set.html)
