import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    allowedHosts: [
      '574451ea-0f00-498a-b99f-9f310835d152--5173.westus3.adcproxy.io',
    ],
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
