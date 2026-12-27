export const site = {
  name: "GilWoo Lee",
  title: "GilWoo Lee 기술 블로그",
  description: "Java, Spring, 서버, DB를 왜 그런지까지 정리합니다.",
  url: "https://dlrfdnwkd.github.io",
  github: "https://github.com/dlrfdnwkd",
};

export const absolute = (path: string) => new URL(path, site.url).href;
