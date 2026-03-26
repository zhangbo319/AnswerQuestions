import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/app': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/auth(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/report(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/review(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/session(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/send-card(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/paper(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/question-bank(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/category(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/operation-log(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/system/user(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/system/role(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '^/admin/system/menu(?:/|$)': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
