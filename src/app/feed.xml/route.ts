import { renderMarkdown } from "../../lib/markdown.ts";
import { getPosts } from "../../lib/posts.ts";
import { absolute, site } from "../../lib/site.ts";

export const dynamic = "force-static";

const xml = (text: string) => text.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");

export async function GET() {
  const items = await Promise.all(
    getPosts(false).slice(0, 20).map(async (post) => {
      const url = absolute(`/posts/${post.slug}/`);
      const { html } = await renderMarkdown(post.body);
      const content = html.replace(/(src|href)="\/(?!\/)/g, `$1="${site.url}/`);
      return `<item><title>${xml(post.title)}</title><link>${url}</link><guid>${url}</guid><pubDate>${new Date(`${post.date}T00:00:00+09:00`).toUTCString()}</pubDate><category>${xml(post.category)}</category><description>${xml(post.description)}</description><content:encoded>${xml(content)}</content:encoded></item>`;
    }),
  );
  const feed = `<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0" xmlns:atom="http://www.w3.org/2005/Atom" xmlns:content="http://purl.org/rss/1.0/modules/content/"><channel>
<title>${xml(site.title)}</title><link>${absolute("/")}</link><description>${xml(site.description)}</description><language>ko</language>
<atom:link href="${absolute("/feed.xml")}" rel="self" type="application/rss+xml"/>
${items.join("\n")}
</channel></rss>`;
  return new Response(feed, { headers: { "Content-Type": "application/rss+xml; charset=utf-8" } });
}
