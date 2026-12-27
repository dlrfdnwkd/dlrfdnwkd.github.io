---
title: 조회는 왜 데이터가 많아지면 갑자기 느려질까
description: 한 건은 빠른데 목록은 시간 초과가 났습니다. 한 건씩 묻는 코드를 한 번에 묻게 바꾸면 무엇이 달라지는지 확인합니다.
date: 2026-12-27
category: DB
tags: [DB, 성능, N+1]
coverText: 1,000번 → 1번
---

## 겪은 일

부품이 어디에 쓰이는지 거꾸로 찾아 올라가는 조회가 있었습니다. 데이터가 많은 경우에 시간 초과가 났습니다.

운영 로그를 보니 화면 쪽 연결은 먼저 끊겼는데 **서버는 계속 일하고 있었습니다.** 멈춘 것이 아니라 느린 것이었습니다.

느린 곳은 행마다 되풀이하는 조회였습니다. 그래서 권한과 미리보기 그림은 한 번에 조회하고, 이미 찾은 하위 정보는 다시 썼습니다.

## 먼저 결론

행이 늘 때 **조회 횟수도 함께 느는지** 먼저 봅니다. 한 번이 아무리 빨라도 횟수가 행 수만큼 늘면 결국 느려집니다.

## 왜 갑자기 느려질까

목록을 만들며 행마다 권한을 묻는 코드를 생각해 봅시다. DB에 한 번 다녀오는 데 2ms가 걸린다면 이렇게 됩니다.

| 행 | 조회 횟수 | 다녀오는 시간 |
|---|---|---|
| 10 | 10번 | 0.02초 |
| 1,000 | 1,000번 | 2초 |
| 100,000 | 100,000번 | 200초 |

개발할 때는 데이터가 적어서 티가 나지 않습니다. SQL 하나하나도 빠르기 때문에, 느린 쿼리 목록에도 잘 나오지 않습니다.

## 세 가지 방법 비교하기

회사 코드가 아니라 이 글을 위해 새로 만든 예제입니다. 행은 1,000개, 부품 종류는 200가지입니다. DB에 다녀오는 시간은 2ms를 기다리는 것으로 흉내 냈습니다.

```java
// 1. 한 건씩 묻기
rows.stream().filter(id -> findPermissions(List.of(id)).get(id)).count();

// 2. 같은 답 다시 쓰기
Map<Integer, Boolean> known = new HashMap<>();
rows.stream()
    .filter(id -> known.computeIfAbsent(id, key -> findPermissions(List.of(key)).get(key)))
    .count();

// 3. 한 번에 묻기
Map<Integer, Boolean> permissions = findPermissions(new HashSet<>(rows));
rows.stream().filter(permissions::get).count();
```

제 PC에서 돌린 결과입니다. 세 방법의 답은 모두 같습니다.

| 방법 | 조회 횟수 | 걸린 시간 |
|---|---|---|
| 한 건씩 묻기 | 1,000번 | 2,136ms |
| 같은 답 다시 쓰기 | 200번 | 420ms |
| 한 번에 묻기 | **1번** | **4ms** |

실제 DB에서는 한 번에 많이 물으면 그 조회 하나가 조금 더 걸립니다. 그래도 다녀오는 횟수가 줄어드는 이득이 훨씬 큰 경우가 많습니다.

## 한 번에 물을 때 조심할 것

- **`IN`에 넣는 수를 나눕니다.** DB마다 한 문장에 넣을 수 있는 수에 제한이 있습니다. 예를 들어 500개씩 나눕니다.
- **빈 목록이면 묻지 않습니다.** `IN ()`은 많은 DB에서 문법 오류입니다.
- **다시 쓰는 답은 요청 안에서만 둡니다.** 권한을 오래 기억하면, 권한을 뺏은 뒤에도 보일 수 있습니다.

## 정리

1. 로그에서 멈춘 것인지 느린 것인지 나눕니다.
2. 한 요청에서 같은 SQL이 몇 번 나가는지 셉니다.
3. 행 수만큼 나간다면 한 번에 묻고, 같은 답은 다시 씁니다.
4. 고친 뒤 답이 전과 같은지 확인합니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/batch-query/BatchQuery.java)
- [Use The Index, Luke - N+1 문제](https://use-the-index-luke.com/sql/join/nested-loops-join-n1-problem)
- [내가 정리한 문서: 실행 계획 읽기](https://github.com/dlrfdnwkd/computer-science/blob/main/Database/%EC%8B%A4%ED%96%89%20%EA%B3%84%ED%9A%8D%20%EC%9D%BD%EA%B8%B0.md)
