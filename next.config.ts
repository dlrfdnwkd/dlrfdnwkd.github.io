import type { NextConfig } from "next";

const config: NextConfig = {
  output: "export",      // out/ 폴더에 HTML 파일만 만든다. 서버가 필요 없다
  trailingSlash: true,   // GitHub Pages에서 /about/ 주소가 바로 열리게 한다
  images: { unoptimized: true },
  devIndicators: false,
  agentRules: false,     // Next.js가 AGENTS.md에 글을 더하지 못하게 한다
  experimental: { agentUpgrade: false },
};

export default config;
