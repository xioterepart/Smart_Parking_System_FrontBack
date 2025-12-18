import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Proxy backend APIs for local dev to avoid CORS issues.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/reservations': {
        target: 'http://localhost:8082',
        changeOrigin: true,
      },
    },
  },
});
