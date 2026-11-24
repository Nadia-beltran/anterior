import { defineConfig } from 'vite';

export default defineConfig({
  build: {
    outDir: '../backend/src/main/resources/static',
    emptyOutDir: true,
  },
  server: {
    port: 5173,
  },
});
