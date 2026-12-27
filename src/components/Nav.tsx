"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

const menu = [
  { href: "/about/", label: "소개" },
  { href: "/", label: "글" },
  { href: "/projects/", label: "프로젝트" },
];

export function Nav() {
  const path = usePathname();
  const active = (href: string) => (href === "/" ? path === "/" || path.startsWith("/posts") : path.startsWith(href.slice(0, -1)));
  return (
    <nav aria-label="메뉴">
      {menu.map(({ href, label }) => (
        <Link key={href} href={href} aria-current={active(href) ? "page" : undefined}>{label}</Link>
      ))}
    </nav>
  );
}
