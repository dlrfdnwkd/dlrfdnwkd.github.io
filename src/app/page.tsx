import type { Metadata } from "next";
import { PostList } from "../components/PostList.tsx";
import { getPosts, toMeta } from "../lib/posts.ts";
import { site } from "../lib/site.ts";

export const metadata: Metadata = { alternates: { canonical: "/", types: { "application/rss+xml": "/feed.xml" } } };

export default function Home() {
  return (
    <>
      <div className="hero">
        <h1>글</h1>
        <p>{site.description}</p>
        <svg viewBox="0 0 300 170" aria-hidden="true">
          <path d="M20 45 105 100 195 40 270 115 160 150 55 145ZM105 100 160 150M105 100 55 145M195 40 160 150" />
          <circle cx="20" cy="45" r="11" /><circle cx="105" cy="100" r="8" className="green" /><circle cx="195" cy="40" r="11" />
          <circle cx="270" cy="115" r="8" className="green" /><circle cx="160" cy="150" r="11" /><circle cx="55" cy="145" r="8" />
        </svg>
      </div>
      <PostList posts={getPosts().map(toMeta)} />
    </>
  );
}
