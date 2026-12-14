import { defineConfig } from 'vite'

const gateway = 'http://127.0.0.1:8080'

export default defineConfig({
  server: {
    host: '127.0.0.1',
    port: 5173,
    proxy: {
      '/auth': { target: gateway, changeOrigin: true },
      '/product': { target: gateway, changeOrigin: true },
      '/order': { target: gateway, changeOrigin: true },
      '/marketing': { target: gateway, changeOrigin: true },
      '/actuator': { target: gateway, changeOrigin: true }
    }
  }
})
