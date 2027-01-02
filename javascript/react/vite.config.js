import {defineConfig} from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
    plugins: [react()],
    // The library of High-D is a single module of about 2 MB once minified
    build: {chunkSizeWarningLimit: 3000},
});
