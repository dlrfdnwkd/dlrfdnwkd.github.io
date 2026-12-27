// out/ 폴더를 살펴 빠진 파일, 끊긴 내부 링크, 새어 나간 초안을 찾는다.
import fs from "node:fs";
import path from "node:path";

const out = path.resolve("out");
const problems = [];
const need = ["index.html", "404.html", "about/index.html", "projects/index.html", "feed.xml", "sitemap.xml", "robots.txt", "search.json"];
for (const file of need) if (!fs.existsSync(path.join(out, file))) problems.push(`없는 파일: ${file}`);

const exists = (url) => {
  const file = path.join(out, decodeURIComponent(url));
  return fs.existsSync(url.endsWith("/") ? path.join(file, "index.html") : file);
};
const pages = fs.readdirSync(out, { recursive: true }).filter((file) => file.endsWith(".html"));
for (const page of pages) {
  const html = fs.readFileSync(path.join(out, page), "utf8");
  for (const [, url] of html.matchAll(/(?:href|src)="(\/[^"#?]*)/g)) {
    if (!url.startsWith("//") && !exists(url)) problems.push(`${page}: 끊긴 링크 ${url}`);
  }
}

if (process.env.BLOG_DRAFTS !== "1") {
  for (const file of fs.readdirSync("content/posts").filter((name) => name.endsWith(".md"))) {
    const slug = file.slice(0, -3);
    if (/^draft:\s*true\s*$/m.test(fs.readFileSync(`content/posts/${file}`, "utf8").split(/^---\s*$/m)[1] ?? "") && fs.existsSync(path.join(out, "posts", slug))) {
      problems.push(`초안이 공개됨: ${slug}`);
    }
  }
}

if (problems.length) {
  console.error([...new Set(problems)].join("\n"));
  process.exit(1);
}
console.log(`확인 끝: HTML ${pages.length}개, 끊긴 내부 링크 없음`);
