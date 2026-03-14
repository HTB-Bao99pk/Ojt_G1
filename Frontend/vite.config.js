import { defineConfig } from 'vite'
import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import path from 'node:path'

// API Gateway – all requests are routed through this single endpoint
const API_GATEWAY = "https://microservice-1-7foh.onrender.com/"
export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: {
      '@': path.resolve(process.cwd(), 'src'),
    },
  },
  server: {
    port: 5173,
    open: true,
    proxy: {
      '/api': {
        target: API_GATEWAY,
        changeOrigin: true,
        secure: false,
      },
    },
  },
})
