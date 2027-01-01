---
title: 담당자가 두 명이면 왜 부품 구성이 두 개 생겼을까
description: 묶는 기준에 열을 하나 더 넣으면 한 줄이 둘로 나뉩니다. 왜 나뉘고 어떻게 고치는지 SQL을 돌려 봅니다.
date: 2027-01-01
category: DB
tags: [SQL, 집계, 데이터 이관]
coverText: 4개 → 2개 + 2개
---

## 겪은 일

다른 시스템의 BOM을 옮겨 오는 기능에서, 담당자가 두 명 이상이면 **같은 부품 구성이 두 개씩** 만들어졌습니다. BOM은 제품이 어떤 부품 몇 개로 이루어지는지 적은 목록입니다.

원인은 조회의 `group by`였습니다. 상위 부품과 하위 부품이 같은 것끼리 묶어 개수를 세는데, 묶는 기준에 **담당자 이름과 메일**도 들어 있었습니다.

담당자를 묶는 기준에서 빼고, 이름과 메일은 `min()`으로 하나만 고르게 했습니다.

## 먼저 결론

**`group by`에는 "무엇마다 한 줄인가"에 해당하는 열만 넣습니다.** 함께 보여 주고 싶을 뿐인 열을 넣으면 줄이 나뉠 수 있습니다.

## 왜 나뉠까

이 글을 위해 새로 만든 예제입니다. 책상 하나에 다리가 네 개 있고, 두 개는 가람이, 두 개는 나래가 등록했습니다. `part_links`에는 상위 부품, 하위 부품, 담당자의 번호가 한 줄씩 들어 있습니다. 결과 표에서 리비전과 메일은 뺐습니다.

```sql
select p.code, c.code, c.name, c.revision, u.name, u.mail, count(c.id) as qty
from part_links l
  join parts p on p.id = l.parent_id
  join parts c on c.id = l.child_id
  join users u on u.id = l.owner_id
group by p.id, p.code, c.id, c.code, c.name, c.revision, u.name, u.mail
```

| 상위 | 하위 | 이름 | 담당자 | 수량 |
|---|---|---|---|---|
| D-100 | L-300 | 다리 | 가람 | **2** |
| D-100 | L-300 | 다리 | 나래 | **2** |
| D-100 | T-200 | 상판 | 가람 | 1 |

`group by`는 적은 열의 값이 **모두 같은 것끼리** 묶습니다. 담당자가 다르니 다리는 두 묶음이 됩니다. 줄마다 부품 구성을 하나씩 만들면 두 개가 생기고, 수량도 4가 아니라 2씩으로 나뉩니다.

이런 조회는 만들기 쉽습니다. `select`에 열을 더했을 때 "group by에 없다"는 오류가 나면, 그 열을 `group by`에 넣는 것으로 오류가 사라지기 때문입니다. 담당자가 한 명인 자료로만 시험하면 결과도 맞아 보입니다.

## 고치기: 담당자는 하나만 고르기

담당자를 `group by`에서 빼고, `select`에서는 `min()`으로 감쌉니다.

```sql
select p.code, c.code, c.name, c.revision, min(u.name), min(u.mail), count(c.id) as qty
from part_links l
  join parts p on p.id = l.parent_id
  join parts c on c.id = l.child_id
  join users u on u.id = l.owner_id
group by p.id, p.code, c.id, c.code, c.name, c.revision
```

| 상위 | 하위 | 이름 | 담당자 | 수량 |
|---|---|---|---|---|
| D-100 | L-300 | 다리 | 가람 | **4** |
| D-100 | T-200 | 상판 | 가람 | 1 |

다리가 한 줄이 되고 수량도 4로 맞습니다.

대신 담당자 한 명은 결과에 남지 않습니다. 두 사람이 모두 필요하다면 담당자를 따로 저장해야 합니다. 이것은 SQL이 아니라 **업무에서 정할 일**입니다.

## 정리

`group by`를 쓸 때 이렇게 확인합니다.

1. 결과는 **무엇마다 한 줄**이어야 하는가
2. 그 밖의 열은 값이 여러 개일 때 **어느 것을** 고를 것인가

그리고 값이 둘 이상인 자료를 시험에 꼭 넣습니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/group-by/group_by.py)
- [MySQL: GROUP BY 처리](https://dev.mysql.com/doc/refman/8.4/en/group-by-handling.html)
- [PostgreSQL: GROUP BY와 HAVING](https://www.postgresql.org/docs/current/queries-table-expressions.html#QUERIES-GROUP)
