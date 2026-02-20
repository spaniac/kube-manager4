import { test, expect } from '@playwright/test';

const ADMIN_EMAIL = 'admin@kubemanager.io';
const ADMIN_PASSWORD = 'admin123!@#';

test.describe('Resource Management', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/login');
    await page.getByLabel(/email/i).fill(ADMIN_EMAIL);
    await page.getByLabel(/password/i).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /sign in/i }).click();
    await expect(page).toHaveURL(/\/(dashboard)?$/);
  });

  test('should navigate to dashboard', async ({ page }) => {
    await page.goto('/');
    await expect(page.getByText(/dashboard/i).first()).toBeVisible();
  });

  test('should show sidebar navigation with resource categories', async ({ page }) => {
    await page.goto('/');
    const sidebar = page.locator('nav, aside, [role="navigation"]').first();
    await expect(sidebar).toBeVisible();

    // Check for workload category
    await expect(page.getByText(/workload/i).first()).toBeVisible();
  });

  test('should navigate to workloads page via sidebar', async ({ page }) => {
    await page.goto('/');

    // Click on a workload link (e.g., Deployments)
    await page.getByRole('link', { name: /deployment/i }).first().click();
    await expect(page).toHaveURL(/\/deployments/);
  });

  test('should show access control page for admin', async ({ page }) => {
    await page.goto('/access-control/users');
    await expect(page.getByText(/user/i).first()).toBeVisible();
  });
});
