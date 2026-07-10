import { fileURLToPath, URL } from 'node:url'

import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/login/doLogin': 'http://localhost:8080',
      '/login/register': 'http://localhost:8080',
      '/seckill': 'http://localhost:8080',
      '/user': 'http://localhost:8080',
      '/imgs': 'http://localhost:8080',
      '/background': 'http://localhost:8080',
    },
  },
  build: {
    outDir: '../src/main/resources/static',
    emptyOutDir: false,
  },
})
