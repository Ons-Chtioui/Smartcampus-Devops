import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Port 3000 : c'est l'origine autorisée par le CORS de la Gateway
export default defineConfig({
  plugins: [react()],
  server: { port: 3000, strictPort: true },
});
