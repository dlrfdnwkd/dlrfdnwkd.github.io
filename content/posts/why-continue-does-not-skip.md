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

번호가 서로 맞는지 보려고 먼저 로그를 넣었습니다. 그리고 `continue`의 자리가 잘못된 것을 찾았습니다. 바깥 반복을 건너뛰어야 하는데, 안쪽 반복문 안에 있었습니다.

연결한 부품을 `Set`에 모아 두고 한 번에 확인하도록 고쳤습니다.

## 먼저 결론

- `continue`는 **자기를 감싼 가장 가까운 반복문**만 다음으로 넘깁니다.
- "목록에 있는지" 확인할 때는 안쪽 반복문 대신 `Set`을 쓰면, 틀릴 일도 확인하는 횟수도 줄어듭니다.

## 왜 건너뛰지 않을까

이 글을 위해 새로 만든 예제입니다. 부품 네 개 가운데 `다리 1`과 `나사`는 이미 썼습니다. 둘을 빼고 보여 주려고 합니다.

```java
for (Part part : parts) {
    for (Used used : usedParts) {
        if (isSame(part, used)) {
            continue;              // 안쪽 반복만 넘어간다
        }
    }
    result.add(part.name());       // 그래서 언제나 실행된다
}
```

```text
이미 쓴 부품: 다리 1, 나사
1. 안쪽에서 continue: [상판, 다리 1, 다리 2, 나사]
```

하나도 빠지지 않았습니다. `continue`를 만나면 **다음 `used`로** 넘어갈 뿐이고, 안쪽 반복이 끝나면 `result.add`가 그대로 실행됩니다. 안쪽 반복문은 돌기만 하고 아무 일도 하지 않은 셈입니다.

이 오류는 눈에 잘 띄지 않습니다.

- 예외가 나지 않습니다.
- 조건도 맞고 `continue`도 있어서, 읽으면 맞는 코드처럼 보입니다.
- 이미 쓴 부품이 없는 자료로 시험하면 결과도 맞습니다.

## 고치기: Set으로 한 번에 확인하기

```java
Set<Used> usedSet = new HashSet<>(usedParts);

for (Part part : parts) {
    if (usedSet.contains(new Used(part.id(), part.no()))) {
        continue;                  // 이제 바깥 반복을 넘긴다
    }
    result.add(part.name());
}
```

```text
3. Set으로 확인: [상판, 다리 2]
```

안쪽 반복문이 없어지니 `continue`가 가리키는 곳도 하나뿐입니다. 부품이 많을 때 확인하는 횟수도 크게 줄어듭니다. 겹치는 부품이 하나도 없을 때를 세어 봤습니다.

| 부품과 쓴 부품 | 안쪽 반복문 | Set |
|---|---|---|
| 100개씩 | 10,000번 비교 | 100번 찾기 |
| 10,000개씩 | 100,000,000번 비교 | 10,000번 찾기 |

`Set`에서 찾으려면 **같다는 기준**이 맞아야 합니다. 예제의 `Used`는 `record`라서 값이 같으면 같은 것으로 봅니다. 보통 클래스라면 `equals`와 `hashCode`를 만들어야 합니다.

두 값을 글자로 이어 붙여 열쇠로 쓸 때는 사이에 구분하는 글자를 넣습니다. 그냥 붙이면 `1`과 `23`, `12`와 `3`이 모두 `123`이 됩니다.

## 다른 방법: 이름표 붙이기

Java에서는 바깥 반복문에 이름을 붙이고, 어디를 넘길지 정할 수도 있습니다.

```java
parts:
for (Part part : parts) {
    for (Used used : usedParts) {
        if (isSame(part, used)) {
            continue parts;
        }
    }
    result.add(part.name());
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
