"use client";

export function ThemeButton() {
  const toggle = () => {
    const next = document.documentElement.dataset.theme === "dark" ? "light" : "dark";
    document.documentElement.dataset.theme = next;
    try {
      localStorage.setItem("theme", next);
    } catch {
      // 저장을 막아 둔 브라우저에서는 이번 화면에만 적용한다
    }
  };
  return (
    <button type="button" className="theme" onClick={toggle} aria-label="밝은 화면과 어두운 화면 바꾸기">
      <span className="when-light">어둡게</span>
      <span className="when-dark">밝게</span>
    </button>
  );
}
