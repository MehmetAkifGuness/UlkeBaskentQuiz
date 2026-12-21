import { defineConfig } from 'vite';

export default defineConfig({
  base: '/web/',
  define: { global: 'globalThis' },
  build: { outDir: 'dist', emptyOutDir: true, sourcemap: false },
  server: {
    proxy: {
      '/api': { target: 'http://127.0.0.1:8081', changeOrigin: true },
      '/ws': { target: 'http://127.0.0.1:8081', ws: true },
    },
  },
});
