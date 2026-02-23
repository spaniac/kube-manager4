import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('DevOps', () => {
  let api: any;
  let token: string;
  let pipelineId: string;
  let gitRepoId: string;
  let credentialId: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    if (pipelineId) {
      await api.delete(`/api/v1/pipelines/${pipelineId}`, {
        headers: authHeaders(token),
      });
    }
    if (gitRepoId) {
      await api.delete(`/api/v1/git-repositories/${gitRepoId}`, {
        headers: authHeaders(token),
      });
    }
    if (credentialId) {
      await api.delete(`/api/v1/credentials/${credentialId}`, {
        headers: authHeaders(token),
      });
    }
    await api?.dispose();
  });

  test.describe('Pipelines', () => {
    test('should display pipeline list page', async ({ page }) => {
      await page.goto('/devops/pipelines');
      await expect(page.getByText(/pipeline/i).first()).toBeVisible();
    });

    test('should create pipeline via API', async () => {
      const response = await api.post('/api/v1/pipelines', {
        headers: authHeaders(token),
        data: {
          name: `e2e-pipeline-${Date.now()}`,
          description: 'E2E test pipeline',
          stages: [
            { name: 'build', steps: [{ name: 'compile', command: 'echo build' }] },
          ],
        },
      });
      expect(response.ok()).toBeTruthy();
      const body = await response.json();
      pipelineId = body.data?.id || body.id;
      expect(pipelineId).toBeTruthy();
    });

    test('should get pipeline detail via API', async () => {
      test.skip(!pipelineId, 'No pipeline created');
      const response = await api.get(`/api/v1/pipelines/${pipelineId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should update pipeline via API', async () => {
      test.skip(!pipelineId, 'No pipeline created');
      const response = await api.put(`/api/v1/pipelines/${pipelineId}`, {
        headers: authHeaders(token),
        data: { description: 'Updated E2E pipeline' },
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should create pipeline via UI form', async ({ page }) => {
      await page.goto('/devops/pipelines');
      await page.getByRole('button', { name: /create|add|new/i }).click();

      const pipeName = `e2e-ui-pipe-${Date.now()}`;
      await page.getByLabel(/name/i).first().fill(pipeName);
      await page.getByLabel(/description/i).fill('UI pipeline');
      await page.getByRole('button', { name: /save|create|submit/i }).click();

      await expect(
        page.getByText(/success|created/i).or(page.getByText(pipeName))
      ).toBeVisible({ timeout: 10000 });
    });

    test('should delete pipeline via API', async () => {
      test.skip(!pipelineId, 'No pipeline created');
      const response = await api.delete(`/api/v1/pipelines/${pipelineId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      pipelineId = '';
    });
  });

  test.describe('Pipeline Runs', () => {
    test('should trigger pipeline run via API', async () => {
      // Create a temporary pipeline for running
      const createResp = await api.post('/api/v1/pipelines', {
        headers: authHeaders(token),
        data: {
          name: `e2e-run-pipe-${Date.now()}`,
          description: 'Pipeline for run test',
          stages: [{ name: 'test', steps: [{ name: 'echo', command: 'echo ok' }] }],
        },
      });
      test.skip(!createResp.ok(), 'Cannot create pipeline for run test');
      const createBody = await createResp.json();
      const tempPipelineId = createBody.data?.id || createBody.id;

      const response = await api.post(`/api/v1/pipelines/${tempPipelineId}/runs`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();

      // Cleanup
      await api.delete(`/api/v1/pipelines/${tempPipelineId}`, {
        headers: authHeaders(token),
      });
    });

    test('should list pipeline runs via API', async () => {
      const response = await api.get('/api/v1/pipeline-runs', {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should get pipeline run detail via API', async () => {
      const listResp = await api.get('/api/v1/pipeline-runs?page=0&size=1', {
        headers: authHeaders(token),
      });
      const listBody = await listResp.json();
      const items = listBody.data?.content || listBody.data?.items || listBody.content || listBody.items || listBody.data;
      const runId = Array.isArray(items) && items.length > 0 ? items[0].id : null;

      test.skip(!runId, 'No pipeline runs found');
      const response = await api.get(`/api/v1/pipeline-runs/${runId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });
  });

  test.describe('Git Repositories', () => {
    test('should create git repository via API', async () => {
      const response = await api.post('/api/v1/git-repositories', {
        headers: authHeaders(token),
        data: {
          name: `e2e-repo-${Date.now()}`,
          url: 'https://github.com/example/repo.git',
          description: 'E2E test repository',
        },
      });
      expect(response.ok()).toBeTruthy();
      const body = await response.json();
      gitRepoId = body.data?.id || body.id;
      expect(gitRepoId).toBeTruthy();
    });

    test('should create git repository via UI form', async ({ page }) => {
      await page.goto('/devops/git-repositories');
      await page.getByRole('button', { name: /create|add|new/i }).click();

      const repoName = `e2e-ui-repo-${Date.now()}`;
      await page.getByLabel(/name/i).first().fill(repoName);
      await page.getByLabel(/url/i).first().fill('https://github.com/example/test.git');
      await page.getByRole('button', { name: /save|create|submit/i }).click();

      await expect(
        page.getByText(/success|created/i).or(page.getByText(repoName))
      ).toBeVisible({ timeout: 10000 });
    });

    test('should delete git repository via API', async () => {
      test.skip(!gitRepoId, 'No git repository created');
      const response = await api.delete(`/api/v1/git-repositories/${gitRepoId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      gitRepoId = '';
    });
  });

  test.describe('Credentials', () => {
    test('should create credential via API', async () => {
      const response = await api.post('/api/v1/credentials', {
        headers: authHeaders(token),
        data: {
          name: `e2e-cred-${Date.now()}`,
          type: 'basic',
          username: 'testuser',
          password: 'testpass',
        },
      });
      expect(response.ok()).toBeTruthy();
      const body = await response.json();
      credentialId = body.data?.id || body.id;
      expect(credentialId).toBeTruthy();
    });

    test('should create credential via UI form', async ({ page }) => {
      await page.goto('/devops/credentials');
      await page.getByRole('button', { name: /create|add|new/i }).click();

      const credName = `e2e-ui-cred-${Date.now()}`;
      await page.getByLabel(/name/i).first().fill(credName);
      await page.getByRole('button', { name: /save|create|submit/i }).click();

      await expect(
        page.getByText(/success|created/i).or(page.getByText(credName))
      ).toBeVisible({ timeout: 10000 });
    });

    test('should delete credential via API', async () => {
      test.skip(!credentialId, 'No credential created');
      const response = await api.delete(`/api/v1/credentials/${credentialId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      credentialId = '';
    });
  });

  test.describe('ArgoCD', () => {
    test('should list ArgoCD applications via API', async () => {
      const response = await api.get('/api/v1/argocd/applications', {
        headers: authHeaders(token),
      });
      // ArgoCD may not be configured, accept non-500
      expect(response.status()).toBeLessThan(500);
    });
  });
});
