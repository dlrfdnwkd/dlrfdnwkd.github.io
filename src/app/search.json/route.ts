import { getPosts, plainText } from "../../lib/posts.ts";

export const dynamic = "force-static";

export const GET = () => Response.json(Object.fromEntries(getPosts().map((post) => [post.slug, plainText(post.body)])));
