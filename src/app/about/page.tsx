import type { Metadata } from "next";
import { site } from "../../lib/site.ts";

export const metadata: Metadata = { title: "소개", description: "쉽고 단순한 서버를 만드는 백엔드 개발자입니다.", alternates: { canonical: "/about/" } };

export default function About() {
  return (
    <div className="page">
      <h1>소개</h1>
      <p className="lead">쉽고 단순한 서버를 만드는 백엔드 개발자입니다.</p>
      <div className="prose">
        <p>제조기업이 쓰는 솔루션을 만듭니다. 2023년부터 백엔드 개발자로 일했고, 지금은 개발과 함께 두 역할을 맡고 있습니다.</p>
        <ul>
          <li><strong>PO(Product Owner)</strong>: 맡은 기능을 끝까지 책임집니다.</li>
          <li><strong>CO(Customer Owner)</strong>: 맡은 고객에 관한 모든 일을 관리합니다.</li>
        </ul>
        <h2>이 블로그에 쓰는 것</h2>
        <p>Java, Spring, 서버, DB를 다룹니다. 쓰는 방법에서 멈추지 않고 왜 그렇게 동작하는지까지 적습니다. 회사 코드와 고객 정보는 적지 않습니다.</p>
        <h2>다른 곳</h2>
        <ul>
          <li><a href={site.github}>GitHub</a></li>
          <li><a href={`${site.github}/computer-science`}>computer-science</a>: 배운 것을 짧게 정리하는 저장소</li>
        </ul>
      </div>
    </div>
  );
}
