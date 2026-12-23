// 로그인한 뒤의 첫 화면. 7-2에서 메뉴와 문서 목록이 들어올 자리
export default function HomePage({ user }) {
  return (
    <>
      <h1>{user.name}님, 안녕하세요</h1>
      <p className="muted">{user.email}</p>
    </>
  );
}
