import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';
import tsconfigPaths from 'vite-tsconfig-paths';

export default defineConfig({
  plugins: [react(), tsconfigPaths()],
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: ['./vitest.setup.ts'],
    css: false,
    coverage: {
      provider: 'v8',
      reporter: ['text', 'html', 'lcov'],
      thresholds: {
        lines: 70,
        statements: 70,
        functions: 70,
        branches: 60,
      },
      exclude: [
        'src/components/ui/**',
        'src/types/**',
        'src/app/main.tsx',
        'node_modules/**',
        'vitest.config.ts',
        'vitest.setup.ts',
        'src/__mocks__/**',
      ],
    },
    exclude: ['node_modules', 'dist', 'e2e'],
  },
});
