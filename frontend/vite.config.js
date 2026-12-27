/*
 * [폴더] frontend : 화면 프로젝트의 설정
 * [역할] 개발용 화면 서버(5173)의 설정. /api로 시작하는 요청은 백엔드(8080)로 대신 전달함
 */
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({
  plugins: [react()],
  server: {
    host: '127.0.0.1',
    port: 5173,
    proxy: {
      '/api': 'http://127.0.0.1:8080',
    },
  },
});
