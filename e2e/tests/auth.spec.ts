import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

const ADMIN_USERNAME = 'admin';
const ADMIN_PASSWORD = 'admin123!';

test.describe('Authentication - UI', () => {
  // These UI tests do their own login, no storageState needed
  test.use({ storageState: { cookies: [], origins: [] } });

  test('should show login page by default', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login/);
    await expect(page.getByRole('heading', { name: /로그인/ })).toBeVisible();
  });

  test('should login with admin credentials', async ({ page }) => {
    await page.goto('/login');

    await page.getByLabel(/사용자명/).fill(ADMIN_USERNAME);
    await page.getByLabel(/비밀번호/).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /로그인/ }).click();

    await expect(page).toHaveURL(/\/(dashboard)?$/);
    await expect(page.getByText(/대시보드/).first()).toBeVisible();
  });

  test('should show error for invalid credentials', async ({ page }) => {
    await page.goto('/login');

    await page.getByLabel(/사용자명/).fill('wrong@example.com');
    await page.getByLabel(/비밀번호/).fill('wrongpassword');
    await page.getByRole('button', { name: /로그인/ }).click();

    await expect(page.getByText(/실패|인증/)).toBeVisible();
  });

  test('should redirect to login when accessing protected route', async ({ page }) => {
    await page.goto('/clusters');
    await expect(page).toHaveURL(/\/login/);
  });

  test('should logout successfully', async ({ page }) => {
    // Login first
    await page.goto('/login');
    await page.getByLabel(/사용자명/).fill(ADMIN_USERNAME);
    await page.getByLabel(/비밀번호/).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /로그인/ }).click();
    await expect(page).toHaveURL(/\/(dashboard)?$/);

    // Open user dropdown menu (avatar button)
    await page.locator('header').getByRole('button').last().click();
    // Click logout menu item
    await page.getByRole('menuitem', { name: /로그아웃/ }).click();
    await expect(page).toHaveURL(/\/login/);
  });
});

test.describe('Authentication - API', () => {
  let api: any;
  let token: string;
  let refreshTokenValue: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
    refreshTokenValue = ctx.refreshToken;
  });

  test.afterAll(async () => {
    await api?.dispose();
  });

  test('should login via API', async () => {
    const response = await api.post('/api/v1/auth/login', {
      data: { username: ADMIN_USERNAME, password: ADMIN_PASSWORD },
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const accessToken = body.data?.accessToken || body.accessToken;
    expect(accessToken).toBeTruthy();
  });

  test('should refresh token', async () => {
    const response = await api.post('/api/v1/auth/token/refresh', {
      headers: authHeaders(token),
      data: { refreshToken: refreshTokenValue },
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const newToken = body.data?.accessToken || body.accessToken;
    expect(newToken).toBeTruthy();
  });

  test('should get current user profile', async () => {
    const response = await api.get('/api/v1/users/me', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const user = body.data || body;
    expect(user.username).toBe(ADMIN_USERNAME);
  });

  test('should update user profile', async () => {
    const response = await api.put('/api/v1/users/me', {
      headers: authHeaders(token),
      data: { name: 'Admin User' },
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should change password', async () => {
    test.skip(true, 'Skipping to avoid locking out admin during tests');
    const response = await api.put('/api/v1/users/me/password', {
      headers: authHeaders(token),
      data: {
        currentPassword: ADMIN_PASSWORD,
        newPassword: ADMIN_PASSWORD,
      },
    });
    expect(response.ok()).toBeTruthy();
  });
});
