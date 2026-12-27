import type { Metadata, Viewport } from "next";
import Link from "next/link";
import type { ReactNode } from "react";
import "pretendard/dist/web/variable/pretendardvariable-dynamic-subset.css";
import "./globals.css";
import { Nav } from "../components/Nav.tsx";
import { ThemeButton } from "../components/ThemeButton.tsx";
import { site } from "../lib/site.ts";

export const metadata: Metadata = {
  metadataBase: new URL(site.url),
  title: { default: site.title, template: `%s | ${site.name}` },
  description: site.description,
  openGraph: { type: "website", locale: "ko_KR", siteName: site.title, title: site.title, description: site.description },
  alternates: { types: { "application/rss+xml": "/feed.xml" } },
};
export const viewport: Viewport = { colorScheme: "light dark" };

// 화면이 그려지기 전에 색을 정해 번쩍임을 막는다
const themeScript = `(function(){var t;try{t=localStorage.getItem("theme")}catch(e){}
document.documentElement.dataset.theme=t==="dark"||t==="light"?t:matchMedia("(prefers-color-scheme: dark)").matches?"dark":"light"})()`;

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="ko" suppressHydrationWarning>
      <head><script dangerouslySetInnerHTML={{ __html: themeScript }} /></head>
      <body>
        <a className="skip" href="#main">본문으로 가기</a>
        <header className="top">
          <div className="wrap">
            <Link href="/" className="logo">
              <svg viewBox="0 0 28 28" width="28" height="28" aria-hidden="true">
                <path d="M6 20 13 7l9 12z" fill="none" stroke="var(--line-strong)" strokeWidth="2" />
                <circle cx="6" cy="20" r="4" fill="var(--blue)" /><circle cx="13" cy="7" r="4" fill="var(--green)" /><circle cx="22" cy="19" r="4" fill="var(--blue)" />
              </svg>
              {site.name}
            </Link>
            <Nav />
            <ThemeButton />
          </div>
        </header>
        <main id="main" className="wrap">{children}</main>
        <footer className="wrap">
          <span>© {site.name}</span>
          <span><a href={site.github}>GitHub</a><a href="/feed.xml">RSS</a></span>
        </footer>
      </body>
    </html>
  );
}
