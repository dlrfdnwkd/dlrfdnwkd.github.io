import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { Cover } from "../../../components/Cover.tsx";
import { renderMarkdown } from "../../../lib/markdown.ts";
import { getPosts } from "../../../lib/posts.ts";
import { site } from "../../../lib/site.ts";

type Props = { params: Promise<{ slug: string }> };

export const dynamicParams = false;
// 정적 내보내기는 글 주소가 하나도 없으면 멈춘다. 공개한 글이 없을 때만 안내 쪽을 하나 만든다
const PREPARING = "preparing";
export const generateStaticParams = () => {
  const slugs = getPosts().map(({ slug }) => ({ slug }));
  return slugs.length ? slugs : [{ slug: PREPARING }];
};

const find = async (params: Props["params"]) => {
  const { slug } = await params;
  const posts = getPosts();
  if (!posts.length && slug === PREPARING) return null;
  return posts.find((post) => post.slug === slug) ?? notFound();
};

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const post = await find(params);
  if (!post) return { title: "준비 중", robots: { index: false } };
  const url = `/posts/${post.slug}/`;
  return {
    title: post.title,
    description: post.description,
    alternates: { canonical: url },
    robots: post.draft ? { index: false } : undefined,
    openGraph: { type: "article", url, title: post.title, description: post.description, publishedTime: post.date, siteName: site.title, locale: "ko_KR", images: post.cover ? [post.cover] : undefined },
  };
}

export default async function PostPage({ params }: Props) {
  const post = await find(params);
  if (!post) return <div className="page"><h1>첫 글을 준비하고 있습니다</h1><p className="lead"><Link href="/">글 목록으로 가기</Link></p></div>;
  const { html, headings } = await renderMarkdown(post.body);
  const toc = headings.map((heading) => (
    <li key={heading.id} className={`depth-${heading.depth}`}><a href={`#${encodeURIComponent(heading.id)}`}>{heading.text}</a></li>
  ));

  return (
    <article className="post">
      <header>
        <Link href="/" className="back">← 글 목록</Link>
        <p className="meta">
          {post.draft && <strong className="draft">초안</strong>}
          <Link href={`/?category=${encodeURIComponent(post.category)}`} className="category">{post.category}</Link>
          <time dateTime={post.date}>{post.date.replaceAll("-", ".")}</time>
          <span>읽는 시간 {post.minutes}분</span>
        </p>
        <h1>{post.title}</h1>
        <p className="lead">{post.description}</p>
        <p className="tags">{post.tags.map((tag) => <Link key={tag} className="tag" href={`/?tag=${encodeURIComponent(tag)}`}>#{tag}</Link>)}</p>
      </header>
      <div className="post-body">
        <div>
          {post.cover && <Cover post={post} />}
          {toc.length > 0 && <details className="toc-small"><summary>목차</summary><ol>{toc}</ol></details>}
          <div className="prose" dangerouslySetInnerHTML={{ __html: html }} />
        </div>
        {toc.length > 0 && <nav className="toc" aria-label="목차"><strong>목차</strong><ol>{toc}</ol></nav>}
      </div>
    </article>
  );
}
