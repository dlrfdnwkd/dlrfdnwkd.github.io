import Link from "next/link";

export default function NotFound() {
  return <div className="page"><h1>없는 페이지입니다</h1><p className="lead">주소가 바뀌었거나 잘못되었습니다. <Link href="/">글 목록으로 가기</Link></p></div>;
}
