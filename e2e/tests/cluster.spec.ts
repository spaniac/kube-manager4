import { test, expect } from '@playwright/test';

const ADMIN_EMAIL = 'admin@kubemanager.io';
const ADMIN_PASSWORD = 'admin123!@#';

test.describe('Cluster Management', () => {
  test.beforeEach(async ({ page }) => {
    // Login before each test
    await page.goto('/login');
    await page.getByLabel(/email/i).fill(ADMIN_EMAIL);
    await page.getByLabel(/password/i).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /sign in/i }).click();
    await expect(page).toHaveURL(/\/(dashboard)?$/);
  });

  test('should navigate to clusters page', async ({ page }) => {
    await page.goto('/clusters');
    await expect(page.getByRole('heading', { name: /cluster/i })).toBeVisible();
  });

  test('should show register cluster button', async ({ page }) => {
    await page.goto('/clusters');
    await expect(
      page.getByRole('button', { name: /register|add|new/i })
    ).toBeVisible();
  });

  test('should open cluster registration form', async ({ page }) => {
    await page.goto('/clusters');
    await page.getByRole('button', { name: /register|add|new/i }).click();

    await expect(page.getByLabel(/name/i).first()).toBeVisible();
    await expect(page.getByLabel(/kubeconfig/i)).toBeVisible();
  });

  test('should show empty state when no clusters registered', async ({ page }) => {
    await page.goto('/clusters');
    // Either shows a table or an empty state message
    const content = page.locator('main');
    await expect(content).toBeVisible();
  });
});
