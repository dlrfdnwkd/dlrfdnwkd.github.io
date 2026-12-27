import type { Metadata } from "next";
import { site } from "../../lib/site.ts";

export const metadata: Metadata = { title: "프로젝트", description: "직접 만들었거나 함께 만든 프로젝트입니다.", alternates: { canonical: "/projects/" } };

// 내용은 GitHub 프로필 README와 같게 유지한다
const projects = [
  { repo: "computer-science", name: "computer-science", when: "2021~", who: "개인", what: "백엔드와 AI 시대에 필요한 지식을 쉽게 설명할 수 있을 때까지 정리합니다.", tech: "Java, SQL" },
  { repo: "ai-workspace", name: "ai-workspace", when: "2026", who: "개인", what: "여러 AI 코딩 도구를 바꿔 써도 파일만 읽고 일을 이어 가는 구조입니다.", tech: "AI 도구, 독립 리뷰" },
  { repo: "ATM", name: "ATM", when: "2023", who: "개인", what: "계층을 나누고 테스트를 쓰는 연습용 API입니다.", tech: "Spring Boot, JPA" },
  { repo: "Team_MLD", name: "Team MLD", when: "2019", who: "3인 팀", what: "카메라로 차종과 번호판을 알아봅니다. 카메라 두 대 동시 인식과, 프레임을 모아 번호를 정하는 일을 맡았습니다.", tech: "C, YOLO, MySQL" },
  { repo: "Webponent", name: "Webponent", when: "2019", who: "개인", what: "엑셀의 특허 정보를 웹 차트로 보여 줍니다. 차트는 Webponent 컴포넌트를 썼습니다.", tech: "Spring MVC, MySQL" },
  { repo: "openSource", name: "가계부", when: "2018", who: "3인 팀", what: "달력에 수입, 지출, 일정을 적습니다. 로그인, 입력, 목표 금액, 월별 보고서를 맡았습니다.", tech: "JavaFX, MySQL" },
];

export default function Projects() {
  return (
    <div className="page wide">
      <h1>프로젝트</h1>
      <p className="lead">누르면 GitHub 저장소로 갑니다.</p>
      <ul className="projects">
        {projects.map((project) => (
          <li key={project.repo}>
            <a href={`${site.github}/${project.repo}`}>
              <span className="meta"><span>{project.when}</span><span>{project.who}</span></span>
              <strong>{project.name}</strong>
              <span className="description">{project.what}</span>
              <span className="tech">{project.tech}</span>
            </a>
          </li>
        ))}
      </ul>
    </div>
  );
}
