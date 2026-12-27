import type { MetadataRoute } from "next";
import { getPosts } from "../lib/posts.ts";
import { absolute } from "../lib/site.ts";

export const dynamic = "force-static";

export default function sitemap(): MetadataRoute.Sitemap {
  return [
    ...["/", "/about/", "/projects/"].map((path) => ({ url: absolute(path) })),
    ...getPosts(false).map((post) => ({ url: absolute(`/posts/${post.slug}/`), lastModified: post.date })),
  ];
}
