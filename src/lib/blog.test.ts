import assert from "node:assert/strict";
import { test } from "node:test";
import { renderMarkdown } from "./markdown.ts";
import { getPosts, parsePost, plainText, readingMinutes, toMeta } from "./posts.ts";
import { filterPosts } from "./search.ts";

const source = (extra = "", body = "본문") =>
  `---\ntitle: 제목\ndescription: 설명\ndate: 2026-12-27\ncategory: DB\ntags: [SQL]\n${extra}---\n${body}`;

test("글 정보를 읽는다", () => {
  const post = parsePost("a-b", source("draft: true\n"));
  assert.equal(post.title, "제목");
  assert.equal(post.draft, true);
  assert.equal(post.coverText, "DB");
  assert.deepEqual(post.tags, ["SQL"]);
});

test("윈도우 줄바꿈도 읽는다", () => {
  assert.equal(parsePost("a", source().replace(/\n/g, "\r\n")).body, "본문");
});

test("잘못 쓴 글은 어느 파일인지 알려 준다", () => {
  assert.throws(() => parsePost("한글", source()), /한글\.md/);
  assert.throws(() => parsePost("a", "본문만"), /글 정보/);
  assert.throws(() => parsePost("a", source().replace("title: 제목\n", "")), /title/);
  assert.throws(() => parsePost("a", source().replace("12-27", "02-30")), /date/);
  assert.throws(() => parsePost("a", source('draft: "true"\n')), /draft/);
});

test("읽는 시간은 1분부터, 코드는 더 빨리 읽는다", () => {
  assert.equal(readingMinutes("짧은 글"), 1);
  assert.equal(readingMinutes("가".repeat(2000)), 4);
  assert.equal(readingMinutes("```\n" + "a".repeat(2000) + "\n```"), 2);
});

test("검색은 낱말이 모두 있어야 하고 본문도 찾는다", () => {
  const posts = [toMeta(parsePost("one", source())), toMeta(parsePost("two", source().replace("category: DB", "category: Java")))];
  const none = { q: "", category: "", tag: "" };
  assert.equal(filterPosts(posts, none).length, 2);
  assert.deepEqual(filterPosts(posts, { ...none, category: "Java" }).map((p) => p.slug), ["two"]);
  assert.equal(filterPosts(posts, { ...none, tag: "없음" }).length, 0);
  assert.deepEqual(filterPosts(posts, { ...none, q: "제목 hikari" }, { one: "HikariCP" }).map((p) => p.slug), ["one"]);
  assert.equal(filterPosts(posts, { ...none, q: "제목".normalize("NFD") }).length, 2);
});

test("제목 주소가 겹치지 않고 코드에 색을 입힌다", async () => {
  const { html, headings } = await renderMarkdown("## 왜 `this`\n\n## 왜 this\n\n```java\nint a = 1 < 2;\n```\n\n```이상한말\n<b>\n```\n\n| a |\n|---|\n| b |");
  assert.deepEqual(headings.map((h) => h.id), ["왜-this", "왜-this-2"]);
  assert.match(html, /data-lang="java"/);
  assert.match(html, /shiki/);
  assert.ok(!html.includes("<b>"));
  assert.match(html, /class="table"/);
});

test("검색용 글자에서 기호와 링크 주소를 뺀다", () => {
  assert.equal(plainText("## 제목\n[링크](https://a.b) `코드`"), "제목 링크 코드");
});

test("실제 글을 모두 읽을 수 있다", () => {
  assert.ok(Array.isArray(getPosts(true)));
  assert.ok(getPosts(false).every((post) => !post.draft));
});
