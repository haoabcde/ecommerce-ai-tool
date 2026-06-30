import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 后端地址：开发期通过 Vite 代理转发，避免跨域问题
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
