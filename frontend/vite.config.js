import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Em desenvolvimento, /api é repassado para a API local (evita CORS).
    proxy: { '/api': 'http://localhost:8080' },
  },
  test: { environment: 'node' },
});
