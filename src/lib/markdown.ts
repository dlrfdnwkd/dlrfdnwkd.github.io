import { Marked, type Tokens } from "marked";
import { bundledLanguages, codeToHtml } from "shiki";

export type Heading = { id: string; text: string; depth: number };

const escapeHtml = (text: string) =>
  text.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");

const headingId = (text: string) =>
  text.toLowerCase().replace(/[^\p{L}\p{N}\s-]/gu, "").trim().replace(/\s+/g, "-") || "section";

/** Markdown을 HTML로 바꾸고 목차를 함께 돌려준다. 코드 색은 빌드할 때 입힌다. */
export async function renderMarkdown(source: string): Promise<{ html: string; headings: Heading[] }> {
  const headings: Heading[] = [];
  const used = new Set<string>();
  const highlighted = new Map<Tokens.Code, string>();

  const marked = new Marked({
    async: true,
    walkTokens: async (token) => {
      if (token.type !== "code") return;
      const code = token as Tokens.Code;
      const lang = code.lang?.split(/\s/)[0] ?? "";
      const html = await codeToHtml(code.text, {
        lang: lang in bundledLanguages ? lang : "text",
        themes: { light: "github-light", dark: "github-dark" },
        defaultColor: false,
      });
      highlighted.set(code, `<div class="code" data-lang="${escapeHtml(lang)}">${html}</div>`);
    },
    renderer: {
      code: (token) => highlighted.get(token) ?? `<pre><code>${escapeHtml(token.text)}</code></pre>`,
      heading({ tokens, depth }) {
        const html = this.parser.parseInline(tokens);
        const text = html
          .replace(/<[^>]*>/g, "")
          .replace(/&lt;/g, "<").replace(/&gt;/g, ">").replace(/&quot;/g, '"').replace(/&#39;/g, "'").replace(/&amp;/g, "&");
        const base = headingId(text);
        let id = base;
        for (let n = 2; used.has(id); n++) id = `${base}-${n}`;
        used.add(id);
        if (depth === 2 || depth === 3) headings.push({ id, text, depth });
        return `<h${depth} id="${escapeHtml(id)}">${html}</h${depth}>\n`;
      },
      image: ({ href, text }) => `<img src="${escapeHtml(href)}" alt="${escapeHtml(text)}" loading="lazy">`,
    },
    hooks: {
      // 넓은 표는 휴대폰에서 표만 옆으로 밀리게 한다
      postprocess: (html) => html.replace(/<table>/g, '<div class="table" tabindex="0"><table>').replace(/<\/table>/g, "</table></div>"),
    },
  });

  return { html: await marked.parse(source), headings };
}
