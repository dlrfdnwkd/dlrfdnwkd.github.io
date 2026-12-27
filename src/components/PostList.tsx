"use client";

import Link from "next/link";
import { useEffect, useRef, useState } from "react";
import type { PostMeta } from "../lib/posts.ts";
import { filterPosts, type Filter } from "../lib/search.ts";
import { Cover } from "./Cover.tsx";

const empty: Filter = { q: "", category: "", tag: "" };

export function PostList({ posts }: { posts: PostMeta[] }) {
  const [filter, setFilter] = useState(empty);
  const [bodies, setBodies] = useState<Record<string, string>>();
  const requested = useRef(false);

  // 본문은 검색할 때만 받아 첫 화면을 가볍게 한다
  const loadBodies = () => {
    if (requested.current) return;
    requested.current = true;
    fetch("/search.json")
      .then((response) => (response.ok ? response.json() : Promise.reject(new Error(String(response.status)))))
      .then(setBodies)
      .catch(() => { requested.current = false; }); // 못 받으면 제목, 설명, 태그만 찾고 다음에 다시 받는다
  };

  // 고른 조건을 주소에 남긴다. 뒤로 가거나 주소를 나눠도 같은 목록이 보인다
  useEffect(() => {
    const read = () => {
      const params = new URLSearchParams(location.search);
      const next = { q: params.get("q") ?? "", category: params.get("category") ?? "", tag: params.get("tag") ?? "" };
      setFilter(next);
      if (next.q) loadBodies();
    };
    read();
    addEventListener("popstate", read);
    return () => removeEventListener("popstate", read);
  }, []);

  const change = (part: Partial<Filter>) => {
    const next = { ...filter, ...part };
    setFilter(next);
    const params = new URLSearchParams(Object.entries(next).filter(([, value]) => value));
    history.replaceState(null, "", params.size ? `/?${params}` : "/");
  };

  const counts = new Map<string, number>();
  for (const post of posts) counts.set(post.category, (counts.get(post.category) ?? 0) + 1);
  const categories = [...counts].sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0], "ko"));
  const shown = filterPosts(posts, filter, bodies);

  return (
    <div className="browse">
      <aside>
        <label className="search">
          <span>검색</span>
          <input type="search" placeholder="제목, 내용, 태그" value={filter.q} onFocus={loadBodies}
            onChange={(event) => { loadBodies(); change({ q: event.target.value }); }} />
        </label>
        <div className="categories" role="group" aria-label="카테고리">
          {[["", posts.length] as const, ...categories].map(([name, count]) => (
            <button key={name} type="button" aria-pressed={filter.category === name} onClick={() => change({ category: name })}>
              <span>{name || "전체"}</span><span className="count">{count}</span>
            </button>
          ))}
        </div>
      </aside>

      <section aria-label="글 목록">
        <p className="result" role="status">
          {shown.length}편
          {filter.tag && <button type="button" className="tag" onClick={() => change({ tag: "" })} aria-label={`${filter.tag} 태그 조건 빼기`}>#{filter.tag} ×</button>}
        </p>
        {shown.map((post) => (
          <article key={post.slug} className="card">
            <Link href={`/posts/${post.slug}/`} className="card-cover" tabIndex={-1} aria-hidden="true"><Cover post={post} /></Link>
            <div>
              <p className="meta">
                {post.draft && <strong className="draft">초안</strong>}
                <span className="category">{post.category}</span>
                <time dateTime={post.date}>{post.date.replaceAll("-", ".")}</time>
                <span>{post.minutes}분</span>
              </p>
              <h2><Link href={`/posts/${post.slug}/`}>{post.title}</Link></h2>
              <p className="description">{post.description}</p>
              <p className="tags">
                {post.tags.map((tag) => (
                  <button key={tag} type="button" className="tag" aria-pressed={filter.tag === tag} onClick={() => change({ tag: filter.tag === tag ? "" : tag })}>#{tag}</button>
                ))}
              </p>
            </div>
          </article>
        ))}
        {!shown.length && (
          <div className="empty">
            {posts.length ? <><p>맞는 글이 없습니다.</p><button type="button" onClick={() => change(empty)}>전체 글 보기</button></> : <p>첫 글을 준비하고 있습니다.</p>}
          </div>
        )}
      </section>
    </div>
  );
}
