/*
 * [폴더] utils : 여러 곳에서 쓰는 작은 도구
 * [역할] 화면을 옮길 때 옆으로 밀리는 효과를 만드는 커스텀 훅
 */
import { useEffect, useState } from "react";
import { flushSync } from "react-dom";
import { useLocation } from "react-router";

// [역할] 메뉴의 왼쪽부터 순서. 어느 쪽으로 밀지 정할 때 씀
const MENU = ["/", "/documents", "/approvals", "/budgets"];

// [역할] 앞으로 가는지 뒤로 가는지 정함
function getDirection(from, to) {
  const fromIndex = MENU.indexOf(from);
  const toIndex = MENU.indexOf(to);
  if (toIndex === -1) return "forward";
  if (fromIndex === -1) return "back";
  return toIndex > fromIndex ? "forward" : "back";
}

// [역할] 실제 주소 대신 "지금 보여 줄 주소"를 돌려줌
export function useSlideLocation() {
  const location = useLocation();
  const [shown, setShown] = useState(location);

  // [역할] 주소가 바뀌면 전환 효과 안에서 화면을 바꿈
  useEffect(() => {
    if (location === shown) return;

    const reduceMotion = window.matchMedia(
      "(prefers-reduced-motion: reduce)",
    ).matches;

    if (
      !document.startViewTransition ||
      reduceMotion ||
      location.pathname === shown.pathname
    ) {
      setShown(location);
      return;
    }

    const root = document.documentElement;
    root.dataset.slide = getDirection(shown.pathname, location.pathname);
    const oldScroll = window.scrollY;

    const transition = document.startViewTransition(() => {

      flushSync(() => setShown(location));
      window.scrollTo(0, 0);
      root.style.setProperty("--old-shift", `${-oldScroll}px`);
    });

    transition.ready.catch(() => {});
  }, [location, shown]);

  return shown;
}
