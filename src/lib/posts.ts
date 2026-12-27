import fs from "node:fs";
import path from "node:path";
import { parse } from "yaml";

export type PostMeta = {
  slug: string;
  title: string;
  description: string;
  date: string;
  category: string;
  tags: string[];
  /** 직접 넣는 대표 그림. 예: /images/pool.png */
  cover?: string;
  /** 대표 그림을 따로 넣지 않을 때 그림 안에 쓰는 짧은 말 */
  coverText: string;
  draft: boolean;
  minutes: number;
};
export type Post = PostMeta & { body: string };

const POSTS = path.join(process.cwd(), "content", "posts");

/** 초안은 개발 화면에서만 보인다. BLOG_DRAFTS=1이면 빌드에도 넣는다(확인용). */
export const showDrafts = process.env.NODE_ENV === "development" || process.env.BLOG_DRAFTS === "1";

export function parsePost(slug: string, source: string): Post {
  const fail = (why: string): never => {
    throw new Error(`content/posts/${slug}.md: ${why}`);
  };
  if (!/^[a-z0-9]+(-[a-z0-9]+)*$/.test(slug)) fail("파일 이름은 영어 소문자, 숫자, -만 쓴다");

  const match = /^\uFEFF?---\r?\n([\s\S]*?)\r?\n---\r?\n([\s\S]*)$/.exec(source);
  if (!match) return fail("맨 위에 --- 로 감싼 글 정보가 없다");
  const info = (parse(match[1]) ?? {}) as Record<string, unknown>;
  const body = match[2].trim();

  const text = (key: string): string => {
    const value = info[key];
    return typeof value === "string" && value.trim() ? value.trim() : fail(`${key} 값이 없다`);
  };
  const date = text("date");
  const parsed = new Date(`${date}T00:00:00Z`);
  if (!/^\d{4}-\d{2}-\d{2}$/.test(date) || Number.isNaN(parsed.getTime()) || parsed.toISOString().slice(0, 10) !== date) {
    fail("date는 2026-12-27처럼 실제 날짜로 쓴다");
  }
  const tags = info.tags ?? [];
  if (!Array.isArray(tags) || tags.some((tag) => typeof tag !== "string")) fail("tags는 [Java, DB]처럼 쓴다");
  if (info.draft !== undefined && typeof info.draft !== "boolean") fail("draft는 true나 false로 쓴다");

  return {
    slug,
    title: text("title"),
    description: text("description"),
    date,
    category: text("category"),
    tags: tags as string[],
    cover: info.cover === undefined ? undefined : text("cover"),
    coverText: info.coverText === undefined ? text("category") : text("coverText"),
    draft: info.draft === true,
    minutes: readingMinutes(body),
    body,
  };
}

/** 한국어는 1분에 500자, 코드는 1분에 1,000자로 어림잡는다. */
export function readingMinutes(body: string): number {
  let code = 0;
  const prose = body.replace(/^```[\s\S]*?^```/gm, (block) => {
    code += block.replace(/\s/g, "").length;
    return "";
  });
  return Math.max(1, Math.round(prose.replace(/\s/g, "").length / 500 + code / 1000));
}

export function getPosts(includeDrafts = showDrafts): Post[] {
  return fs
    .readdirSync(POSTS)
    .filter((file) => file.endsWith(".md"))
    .map((file) => parsePost(file.slice(0, -3), fs.readFileSync(path.join(POSTS, file), "utf8")))
    .filter((post) => includeDrafts || !post.draft)
    .sort((a, b) => b.date.localeCompare(a.date) || a.slug.localeCompare(b.slug));
}

export const toMeta = ({ body: _body, ...meta }: Post): PostMeta => meta;

/** 검색에 쓸 글자만 남긴다. */
export const plainText = (body: string) =>
  body
    .replace(/!?\[([^\]]*)\]\([^)]*\)/g, "$1")
    .replace(/[`*#>|]/g, " ")
    .replace(/\s+/g, " ")
    .trim();
