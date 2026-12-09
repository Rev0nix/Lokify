import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const repoRoot = path.resolve(__dirname, '..');

function loadAndroidGoogleServicesFallback() {
  try {
    const gsPath = path.join(repoRoot, 'android', 'app', 'google-services.json');
    if (!fs.existsSync(gsPath)) return {};
    const gs = JSON.parse(fs.readFileSync(gsPath, 'utf8'));
    const projectId = gs?.project_info?.project_id || '';
    const projectNumber = gs?.project_info?.project_number || '';
    const storageBucket = gs?.project_info?.storage_bucket || '';
    const apiKey = gs?.client?.[0]?.api_key?.[0]?.current_key || '';
    return {
      apiKey,
      authDomain: projectId ? `${projectId}.firebaseapp.com` : '',
      projectId,
      storageBucket,
      messagingSenderId: projectNumber,
    };
  } catch {
    return {};
  }
}

export default defineConfig(({ mode }) => {
  const env = { ...loadEnv(mode, repoRoot, ''), ...process.env };
  const fallback = loadAndroidGoogleServicesFallback();
  const pick = (key, fbVal = '') => (env[key] || '').trim() || fbVal;

  return {
    plugins: [react(), tailwindcss()],
    envDir: '..',
    base: './',
    define: {
      __LOKIFY_FIREBASE_CONFIG__: JSON.stringify({
        apiKey: pick('VITE_FIREBASE_API_KEY', fallback.apiKey),
        authDomain: pick('VITE_FIREBASE_AUTH_DOMAIN', fallback.authDomain),
        projectId: pick('VITE_FIREBASE_PROJECT_ID', fallback.projectId),
        storageBucket: pick('VITE_FIREBASE_STORAGE_BUCKET', fallback.storageBucket),
        messagingSenderId: pick('VITE_FIREBASE_MESSAGING_SENDER_ID', fallback.messagingSenderId),
        appId: pick('VITE_FIREBASE_APP_ID', ''),
      }),
    },
    build: {
      outDir: 'dist',
      emptyOutDir: true,
    },
  };
});
