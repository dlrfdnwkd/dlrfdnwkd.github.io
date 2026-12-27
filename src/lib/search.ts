import type { PostMeta } from "./posts.ts";

export type Filter = { q: string; category: string; tag: string };

/** 띄어 쓴 낱말이 모두 들어 있는 글만 남긴다. bodies는 늦게 불러와도 된다. */
export function filterPosts(posts: PostMeta[], { q, category, tag }: Filter, bodies: Record<string, string> = {}) {
  const words = q.normalize("NFC").toLowerCase().split(/\s+/).filter(Boolean);
  return posts.filter((post) => {
    if (category && post.category !== category) return false;
    if (tag && !post.tags.includes(tag)) return false;
    const text = [post.title, post.description, post.category, ...post.tags, bodies[post.slug] ?? ""]
      .join(" ")
      .normalize("NFC")
      .toLowerCase();
    return words.every((word) => text.includes(word));
  });
}
