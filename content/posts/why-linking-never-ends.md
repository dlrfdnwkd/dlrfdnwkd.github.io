---
title: 부품 하나를 연결했는데 왜 끝나지 않았을까
description: 연결할 때 자동으로 실행되는 코드가 다시 연결을 부르면 끝나지 않습니다. 사용자가 한 일과 시스템이 한 일을 구분해 고칩니다.
date: 2027-01-01
category: Java
tags: [Java, 재귀, 설계]
coverText: 연결 → 찾기 → 연결
---

## 겪은 일

업무에 부품을 연결하면 그 부품의 파일과 하위 부품까지 **자동으로 함께 연결하는 기능**이 있었습니다. 같은 코드가 화면마다 따로 있어서, 모두가 쓰는 연결 함수 하나로 옮겨 합쳤습니다.

그러자 **무한 반복에 빠졌습니다.** 자동으로 연결하는 코드도 안에서 그 연결 함수를 쓰고 있었기 때문입니다. 연결하면 자동 연결이 시작되고, 자동 연결이 다시 연결을 불렀습니다.

합친 날 바로 고쳤습니다. 연결을 부를 때 **사용자가 한 일인지** 함께 알려 주고, 사용자가 한 일일 때만 자동 연결을 시작하게 했습니다.

## 먼저 결론

**"어떤 일이 생기면 자동으로 실행"되는 코드가 그 일을 다시 일으키면 끝나지 않습니다.** 자동으로 한 일은 자동 실행을 다시 시작하지 않게 막습니다.

## 왜 끝나지 않을까

이 글을 위해 새로 만든 예제에서 줄인 코드입니다.

```java
void link(String part) {
    save(part);
    linkWithChildren(part);   // 연결하면 하위 부품까지 자동으로
}

void linkWithChildren(String part) {
    link(part);               // 여기서 다시 처음으로
    for (String child : childrenOf(part)) linkWithChildren(child);
}
```

함수를 하나씩 보면 이상하지 않습니다. 하나는 "연결하면 하위 부품도 찾는다"이고, 다른 하나는 "부품과 하위 부품을 연결한다"입니다. 둘이 **서로를 부를 때** 문제가 됩니다.

```text
1. 누가 불렀는지 구분하지 않기
   부른 순서: 책상, 책상, 책상, 책상, 책상, ...
   결과: StackOverflowError
```

하위 부품은 하나도 찾지 못하고 책상만 계속 연결합니다. 두 함수가 멀리 떨어진 파일에 있으면 코드를 읽어도 알아채기 어렵습니다.

코드를 합치기 전에는 괜찮았습니다. 자동 연결을 화면 쪽 코드가 시작했고, 연결 함수는 연결만 했기 때문입니다. 시작하는 곳을 연결 함수 **안으로** 옮기면서 고리가 생겼습니다.

## 고치기: 누가 한 일인지 구분하기

```java
void link(String part, boolean byUser) {
    save(part);
    if (byUser) linkWithChildren(part);
}

void linkWithChildren(String part) {
    link(part, false);        // 시스템이 한 일
    for (String child : childrenOf(part)) linkWithChildren(child);
}
```

```text
2. 사용자가 한 일일 때만 하위 부품 찾기
   부른 순서: 책상, 책상, 상판, 다리, 나사
   결과: 끝남
```

자동 연결은 사용자가 연결한 순간에 한 번만 시작합니다. 책상이 두 번 나오는 것은 사용자가 한 번, 자동 연결이 한 번 불렀기 때문입니다. 그래서 `save`는 **같은 것을 두 번 저장해도 괜찮아야** 합니다.

`true`와 `false`만 보고는 뜻을 알기 어렵다면 `linkByUser`와 `linkBySystem`처럼 함수를 나누는 방법도 있습니다.

## 자료 때문에 끝나지 않을 수도 있다

반복은 코드가 아니라 **자료**에서도 생깁니다. 부품 `가`의 하위가 `나`이고, `나`의 하위가 다시 `가`로 잘못 들어간 경우입니다. 제가 겪은 일은 아니지만 예제로 확인했습니다.

```text
3. 2번에 서로를 가리키는 자료 넣기
   부른 순서: 가, 가, 나, 가, 나, ...
   결과: StackOverflowError
4. 이미 지나온 부품은 건너뛰기
   부른 순서: 가, 가, 나
   결과: 끝남
```

누가 불렀는지 구분해도 이것은 막지 못합니다. 지나온 부품을 적어 두고, 다시 만나면 건너뜁니다.

```java
if (!visited.add(part)) return;
```

건너뛰기만 해도 처음의 반복까지 막을 수 있습니다. 그래도 둘은 뜻이 다릅니다. 구분은 **언제 시작할지**를, 건너뛰기는 **어디서 멈출지**를 정합니다.

## 정리

자동으로 실행되는 코드를 더할 때 이렇게 확인합니다.

1. 이 코드가 **자기를 실행시킨 일을 다시 일으키는가**. 흩어진 코드를 공통 함수로 옮길 때 특히 봅니다.
2. 사용자와 시스템이 부를 때 **똑같이 움직여야 하는가**
3. 자료가 **서로를 가리켜도** 끝나는가

그리고 **하위 부품이 있는 자료**로 한 번은 끝까지 실행해 봅니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/endless-hook/EndlessHook.java)
- [Java 17: StackOverflowError](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/StackOverflowError.html)
