# 기술 블로그

Java, Spring, 서버, DB를 왜 그런지까지 정리하는 블로그입니다. Next.js로 HTML 파일을 만들어 GitHub Pages에 올립니다.

## 실행

Node.js 24 이상이 필요합니다.

```powershell
npm install
npm run dev
```

http://localhost:3000 을 엽니다. 이 화면에는 초안도 보입니다.

## 글 쓰기

`content/posts/`에 `영어-소문자.md` 파일을 만듭니다. 파일 이름이 글 주소가 됩니다. 파일을 더하거나 이름을 바꾼 뒤 없는 페이지로 나오면 `npm run dev`를 껐다 켭니다.

```markdown
---
title: 제목
description: 목록에 보이는 한두 문장
date: 2026-12-27
category: DB
tags: [트랜잭션, SQL]
coverText: 그림 안에 쓰는 짧은 말
draft: true
---

본문
```

- `draft: true`인 글은 개발 화면에만 보이고 공개되지 않습니다. 다 쓰면 이 줄을 지웁니다.
- 카테고리와 글 수, 읽는 시간, 목차는 저절로 만들어집니다.
- 대표 그림은 `coverText`로 저절로 그려집니다. 직접 만든 그림은 `public/images/`에 넣고 `cover: /images/이름.png`를 적습니다.
- 값에 `@`나 `: `가 있으면 `"@Transactional"`처럼 따옴표로 감쌉니다.

## 확인

```powershell
npm run typecheck
npm test
npm run build
npm run check
```

`npm run build`는 `out/` 폴더를 만들고, `npm run check`는 끊긴 링크와 새어 나간 초안을 찾습니다.

## 예제

글에 실은 예제는 `examples/`에 있습니다. Java 예제에는 JDK 17 이상, Python 예제에는 Python 3이 필요합니다.

- `transactional`: Gradle을 쓰는 Spring Boot 예제입니다. 그 폴더에서 `gradle run`으로 돌립니다.
- 나머지는 파일 하나짜리입니다. 저장소 맨 위 폴더에서 이렇게 돌립니다.

```powershell
java "-Dfile.encoding=UTF-8" examples/batch-query/BatchQuery.java
python -X utf8 examples/group-by/group_by.py
```

## 올리기

`main`에 푸시하면 `.github/workflows/deploy.yml`이 GitHub Pages에 올립니다. 처음 한 번은 저장소의 Settings > Pages > Source를 **GitHub Actions**로 바꿔야 합니다. 주소는 `src/lib/site.ts`에 있습니다.
