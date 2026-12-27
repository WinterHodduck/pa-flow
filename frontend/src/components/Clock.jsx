/*
 * [폴더] components : 여러 화면이 함께 쓰는 부품
 * [역할] 홈 화면의 큰 시계: 날짜, 시각, 인사말
 */
import { useEffect, useState } from "react";

// [역할] 지금 시간에 맞는 인사말을 고름
function getGreeting(hour) {
  if (hour < 6) return "늦은 시간까지 고생 많으세요";
  if (hour < 12) return "좋은 아침이에요";
  if (hour < 18) return "좋은 오후예요";
  return "오늘도 수고하셨어요";
}

// [역할] 시계를 그림
export default function Clock({ name }) {
  const [now, setNow] = useState(new Date());

  // [역할] 1초마다 시각을 새로 고침. 다른 화면으로 가면 멈춤
  useEffect(() => {

    const timer = setInterval(() => setNow(new Date()), 1000);

    return () => clearInterval(timer);
  }, []);

  const date = now.toLocaleDateString("ko-KR", {
    month: "long",
    day: "numeric",
    weekday: "long",
  });
  const time = now.toLocaleTimeString("ko-KR", {
    hour: "2-digit",
    minute: "2-digit",
    hourCycle: "h23",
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
