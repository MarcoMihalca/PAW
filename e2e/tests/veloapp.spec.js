const { test, expect } = require('@playwright/test');

test('pagina principala si filtrarea/paginarea provocarilor functioneaza', async ({ page }) => {
  await page.goto('/');
  await expect(page.locator('h1')).toContainText('Pedalează Carpații');

  await page.goto('/challenges');
  await expect(page.locator('.pagination-bar')).toBeVisible();

  await page.selectOption('#status', 'ACTIVE');
  await page.click('button:has-text("Aplică")');
  await expect(page.locator('.pill-badge--active').first()).toBeVisible();
});

test('ciclistul se autentifica si inregistreaza o tura pe o provocare activa', async ({ page }) => {
  await page.goto('/login');
  await page.fill('#email', 'alex.ionescu@veloapp.ro');
  await page.fill('#password', 'client1234');
  await page.click('button[type="submit"]');

  await expect(page).toHaveURL(/\/$/);
  await expect(page.locator('.user-pill')).toContainText('alex.ionescu@veloapp.ro');

  const uniqueComment = `Tura E2E Playwright ${Date.now()}`;
  await page.goto('/challenges/1');
  await page.fill('#loggedKm', '12.5');
  await page.fill('#avgSpeedKmh', '28.5');
  await page.fill('#comment', uniqueComment);
  await page.click('button:has-text("Salvează tura")');

  await expect(page.locator('.flash-banner--success')).toContainText('Tura a fost înregistrată');
  await expect(page.locator('table.data-table')).toContainText(uniqueComment);
});

test('rolul USER nu poate accesa /admin, iar Swagger UI este accesibil', async ({ page }) => {
  await page.goto('/login');
  await page.fill('#email', 'alex.ionescu@veloapp.ro');
  await page.fill('#password', 'client1234');
  await page.click('button[type="submit"]');
  await expect(page).toHaveURL(/\/$/);

  const adminResponse = await page.goto('/admin');
  expect(adminResponse.status()).toBe(403);

  const swaggerResponse = await page.goto('/swagger-ui/index.html');
  expect(swaggerResponse.status()).toBe(200);
});
