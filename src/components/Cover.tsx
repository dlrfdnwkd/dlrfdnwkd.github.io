import type { PostMeta } from "../lib/posts.ts";

/** 글 주소로 늘 같은 점과 선을 만든다. 프로필 배너의 연결된 점 모양을 이어 쓴다. */
function network(seed: string) {
  let state = 2166136261;
  for (const char of seed) state = Math.imul(state ^ char.charCodeAt(0), 16777619) >>> 0;
  const random = () => {
    state = (Math.imul(state, 1664525) + 1013904223) >>> 0;
    return state / 2 ** 32;
  };
  const points = Array.from({ length: 7 }, (_, i) => ({
    x: Math.round(28 + i * 44 + random() * 20),
    y: Math.round((i % 2 ? 78 : 22) + random() * 30),
    r: Math.round(4 + random() * 4),
    green: random() < 0.35,
  }));
  const lines = points.slice(1).map((point, i) => [points[i], point]);
  for (let i = 0; i + 2 < points.length; i += 2) lines.push([points[i], points[i + 2]]);
  return { points, lines };
}

export function Cover({ post }: { post: PostMeta }) {
  if (post.cover) return <img className="cover" src={post.cover} alt="" loading="lazy" />;
  const { points, lines } = network(post.slug);
  const size = Math.min(30, Math.floor(270 / Math.max(6, [...post.coverText].reduce((sum, c) => sum + (c > "ÿ" ? 1 : 0.62), 0))));
  return (
    <svg className="cover" viewBox="0 0 320 180" aria-hidden="true">
      <rect width="320" height="180" className="cover-bg" />
      <g className="cover-line">
        {lines.map(([a, b], i) => <line key={i} x1={a.x} y1={a.y} x2={b.x} y2={b.y} />)}
      </g>
      {points.map((p, i) => <circle key={i} cx={p.x} cy={p.y} r={p.r} className={p.green ? "cover-green" : "cover-blue"} />)}
      <text x="22" y="156" fontSize={size} className="cover-text">{post.coverText}</text>
    </svg>
  );
}
