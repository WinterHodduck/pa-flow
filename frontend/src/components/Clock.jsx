import { useEffect, useState } from "react";

// 시간대에 맞는 인사말
function getGreeting(hour) {
  if (hour < 6) return "늦은 시간까지 고생 많으세요";
  if (hour < 12) return "좋은 아침이에요";
  if (hour < 18) return "좋은 오후예요";
  return "오늘도 수고하셨어요";
}

// 홈 화면의 큰 시계. 잠금 화면처럼 날짜, 시각, 인사말을 보여 줌
export default function Clock({ name }) {
  const [now, setNow] = useState(new Date()); // 지금 날짜와 시각

  useEffect(() => {
    // setInterval(할 일, 간격): 간격(1000ms = 1초)마다 할 일을 되풀이. 멈출 때 쓸 번호를 돌려줌
    const timer = setInterval(() => setNow(new Date()), 1000);
    // 정리 함수: 다른 화면으로 가면 되풀이를 멈춤. 없으면 안 보이는 시계가 계속 돌아감
    return () => clearInterval(timer);
  }, []);

  // toLocale...String: 날짜를 그 나라의 표기로 바꿔 줌. 두 번째 값으로 보여 줄 항목을 고름
  const date = now.toLocaleDateString("ko-KR", {
    month: "long", // 12월
    day: "numeric", // 26일
    weekday: "long", // 토요일
  });
  const time = now.toLocaleTimeString("ko-KR", {
    hour: "2-digit",
    minute: "2-digit",
    hourCycle: "h23", // 0시 ~ 23시로 표시 (오전/오후를 붙이지 않음)
  });

  return (
    <header className="clock">
      <p className="clock-date">{date}</p>
      <time className="clock-time">{time}</time>
      <h1>
        {name}님, {getGreeting(now.getHours())}
      </h1>
    </header>
  );
}
