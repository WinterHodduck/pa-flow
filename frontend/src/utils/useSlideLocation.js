import { useEffect, useState } from "react";
import { flushSync } from "react-dom";
import { useLocation } from "react-router";

// 상단 메뉴의 순서. 왼쪽 메뉴에서 오른쪽 메뉴로 가면 화면도 그 방향으로 움직임
const MENU = ["/", "/documents", "/approvals", "/budgets"];

// 어느 쪽으로 밀지 정함. "forward" = 새 화면이 오른쪽에서, "back" = 왼쪽에서 들어옴
function getDirection(from, to) {
  const fromIndex = MENU.indexOf(from); // 메뉴에 없는 주소(상세, 작성)는 -1
  const toIndex = MENU.indexOf(to);
  if (toIndex === -1) return "forward"; // 상세·작성 화면으로 들어감
  if (fromIndex === -1) return "back"; // 상세·작성에서 메뉴 화면으로 나옴
  return toIndex > fromIndex ? "forward" : "back";
}

// 커스텀 훅: useState, useEffect를 묶어 이름을 붙인 함수. 이름은 use로 시작해야 함
// 주소가 바뀌면 바로 화면을 바꾸지 않고, 브라우저의 전환 효과 안에서 바꿈
export function useSlideLocation() {
  const location = useLocation(); // 실제 주소
  const [shown, setShown] = useState(location); // 지금 화면에 그려진 주소

  useEffect(() => {
    if (location === shown) return;

    const reduceMotion = window.matchMedia(
      "(prefers-reduced-motion: reduce)",
    ).matches; // 컴퓨터 설정에서 "동작 줄이기"를 켠 사람
    // 전환 효과를 모르는 브라우저이거나 같은 화면이면 효과 없이 바꿈
    if (
      !document.startViewTransition ||
      reduceMotion ||
      location.pathname === shown.pathname
    ) {
      setShown(location);
      return;
    }

    const root = document.documentElement; // <html> 태그
    root.dataset.slide = getDirection(shown.pathname, location.pathname); // CSS가 읽을 방향
    const oldScroll = window.scrollY;

    // startViewTransition: ① 지금 화면을 사진으로 찍고 ② 안의 함수로 화면을 바꾸고 ③ 둘을 움직이며 교체
    const transition = document.startViewTransition(() => {
      // flushSync: React에게 "나중에 말고 지금 바로 그려"라고 함. 그래야 ②가 끝난 시점이 정확함
      flushSync(() => setShown(location));
      window.scrollTo(0, 0); // 새 화면은 맨 위부터
      root.style.setProperty("--old-shift", `${-oldScroll}px`); // 옛 화면이 위아래로 튀지 않게 보정
    });
    // 움직이는 중에 다른 메뉴를 누르면 앞의 효과가 취소됨. 정상이라 오류로 남기지 않음
    transition.ready.catch(() => {});
  }, [location, shown]);

  return shown;
}
