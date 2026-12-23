import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Vite: React 코드를 브라우저가 이해하는 코드로 바꿔 주고, 개발용 서버(5173)를 켜 주는 도구
export default defineConfig({
  plugins: [react()],
  server: {
    host: '127.0.0.1',
    port: 5173,
    // 프록시(대리 전달): 화면(5173)이 /api로 시작하는 주소를 부르면 Spring(8080)으로 대신 전달
    // 브라우저 눈에는 전부 5173 한 곳이라 CORS 오류가 없고, 세션 쿠키도 그대로 오감
    proxy: {
      '/api': 'http://127.0.0.1:8080',
    },
  },
});
