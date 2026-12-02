import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

const BACKEND = 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  // The backend serves the build itself, so the app and the API share one port and one ngrok tunnel
  build: {
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
  },
  // `npm run dev` keeps hot reload on 5173 and forwards API calls to the backend
  server: {
    port: 5173,
    allowedHosts: true,
    proxy: {
      '/api': BACKEND,
      '/uploads': BACKEND,
    },
  },
})
