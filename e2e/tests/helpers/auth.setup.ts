import { test as setup, expect } from '@playwright/test';

const authFile = 'e2e/.auth/user.json';

setup('authenticate', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel(/사용자명/).fill('admin');
  await page.getByLabel(/비밀번호/).fill('admin123!');
  await page.getByRole('button', { name: /로그인/ }).click();
  await expect(page).toHaveURL(/\/(dashboard)?$/);
  await page.context().storageState({ path: authFile });
});
