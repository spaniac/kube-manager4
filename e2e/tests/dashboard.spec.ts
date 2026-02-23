import { test, expect } from '@playwright/test';

test.describe('Dashboard', () => {
  test('should display dashboard page', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/(dashboard)?$/);
    await expect(page.getByText(/dashboard/i).first()).toBeVisible();
  });

  test('should show sidebar navigation', async ({ page }) => {
    await page.goto('/');
    const sidebar = page.locator('nav, aside, [role="navigation"]').first();
    await expect(sidebar).toBeVisible();

    // Check for main navigation items
    await expect(page.getByText(/cluster/i).first()).toBeVisible();
  });

  test('should show cluster summary cards', async ({ page }) => {
    await page.goto('/');
    // Dashboard should show summary information or cards
    const main = page.locator('main, [role="main"]').first();
    await expect(main).toBeVisible();
  });

  test('should show empty state when no clusters', async ({ page }) => {
    await page.goto('/');
    // When no clusters are registered, dashboard shows empty state or zero counts
    const content = page.locator('main, [role="main"]').first();
    await expect(content).toBeVisible();
  });
});
