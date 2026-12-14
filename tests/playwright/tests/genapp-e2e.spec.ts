import { test, expect } from '@playwright/test';

/**
 * 20 Post-Deployment Playwright E2E Verification Scripts
 * Derived strictly from docs/TECHNICAL_ANALYSIS_v1.0.0.md (IBM CICS TS GenApp).
 * Target URL is supplied via BASE_URL (deployed Cloud Run frontend URL).
 */

test.describe('GenApp Post-Deployment E2E Verification (20 Cases)', () => {
  test('E2E-01: Dashboard loads with GENAPP header, 5 domain cards, and API UP badge', async ({ page }) => {
    await page.goto('/');
    await expect(page.getByRole('heading', { name: /GENAPP General Insurance Administration/i })).toBeVisible();
    await expect(page.getByTestId('card-customer')).toBeVisible();
    await expect(page.getByTestId('card-motor')).toBeVisible();
    await expect(page.getByTestId('card-endowment')).toBeVisible();
    await expect(page.getByTestId('card-house')).toBeVisible();
    await expect(page.getByTestId('card-commercial')).toBeVisible();
    await expect(page.getByTestId('api-health-pill')).toContainText('API UP');
  });

  test('E2E-02: Backend health endpoint returns UP and RC 00 via frontend proxy', async ({ request }) => {
    const res = await request.get('/api/v1/health');
    expect(res.status()).toBe(200);
    const body = await res.json();
    expect(body.status).toBe('UP');
    expect(body.returnCode).toBe('00');
  });

  test('E2E-03: Customer Inquire (01ICUS) retrieves seeded customer #1 (Andrew Pandy)', async ({ page }) => {
    await page.goto('/customers');
    await page.fill('#cust-lookup-id', '1');
    await page.getByRole('button', { name: 'Inquire Customer' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('customer-result')).toContainText('Andrew Pandy');
    await expect(page.getByTestId('customer-postcode')).toContainText('PI101OO');
  });

  test('E2E-04: Customer Inquire non-existent customer returns RC 01', async ({ page }) => {
    await page.goto('/customers');
    await page.fill('#cust-lookup-id', '999999');
    await page.getByRole('button', { name: 'Inquire Customer' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 01');
  });

  test('E2E-05: Customer Add (01ACUS) creates customer >= 1000001 and uppercases postcode', async ({ page }) => {
    await page.goto('/customers');
    await page.getByRole('tab', { name: 'Add Customer' }).click();
    await page.fill('#cust-first-name', 'Martha');
    await page.fill('#cust-last-name', 'Jones');
    await page.fill('#cust-dob', '1986-03-10');
    await page.fill('#cust-house-name', 'Meadow');
    await page.fill('#cust-house-num', '42');
    await page.fill('#cust-postcode', 'sw1a1aa');
    await page.fill('#cust-email', 'martha@genapp.io');
    await page.getByRole('button', { name: 'Create Customer' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('customer-postcode')).toContainText('SW1A1AA');
    const idText = await page.getByTestId('customer-number').innerText();
    expect(Number(idText)).toBeGreaterThanOrEqual(1_000_001);
  });

  test('E2E-06: Customer Add validation rejects firstName > 10 chars with RC 98', async ({ page }) => {
    await page.goto('/customers');
    await page.getByRole('tab', { name: 'Add Customer' }).click();
    await page.fill('#cust-first-name', 'VeryLongName123');
    await page.fill('#cust-last-name', 'Smith');
    await page.fill('#cust-dob', '1990-01-01');
    await page.getByRole('button', { name: 'Create Customer' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 98');
  });

  test('E2E-07: Customer Update (01UCUS) persists updated fields and uppercases postcode', async ({ page }) => {
    await page.goto('/customers');
    await page.getByRole('tab', { name: 'Add Customer' }).click();
    await page.fill('#cust-first-name', 'Rose');
    await page.fill('#cust-last-name', 'Tyler');
    await page.fill('#cust-dob', '1987-04-27');
    await page.fill('#cust-postcode', 'e11aa');
    await page.getByRole('button', { name: 'Create Customer' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    const id = await page.getByTestId('customer-number').innerText();

    await page.getByRole('tab', { name: 'Update Customer' }).click();
    await page.fill('#cust-update-id', id);
    await page.fill('#cust-first-name', 'Rose');
    await page.fill('#cust-last-name', 'Updated');
    await page.fill('#cust-postcode', 'n11aa');
    await page.getByRole('button', { name: 'Save Customer Changes' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('customer-result')).toContainText('Rose Updated');
    await expect(page.getByTestId('customer-postcode')).toContainText('N11AA');
  });

  test('E2E-08: Motor Inquire (01IMOT) retrieves seeded motor policy #1 (FORD KA)', async ({ page }) => {
    await page.goto('/policies/motor');
    await page.fill('#motor-cust', '2');
    await page.fill('#motor-pol', '1');
    await page.getByRole('button', { name: 'Inquire Motor Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('motor-result')).toContainText('FORD KA');
    await expect(page.getByTestId('motor-result')).toContainText('LL60LOO');
  });

  test('E2E-09: Motor Add (01AMOT) for missing customer returns FK RC 70', async ({ page }) => {
    await page.goto('/policies/motor');
    await page.getByRole('tab', { name: 'Add' }).click();
    await page.fill('#motor-form-cust', '999999');
    await page.fill('#motor-make', 'AUDI');
    await page.fill('#motor-model', 'A4');
    await page.fill('#motor-reg', 'AB26AUD');
    await page.fill('#motor-colour', 'BLACK');
    await page.getByRole('button', { name: 'Create Motor Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 70');
  });

  test('E2E-10: Motor full lifecycle Add -> Update -> Delete succeeds with RC 00', async ({ page }) => {
    await page.goto('/policies/motor');
    await page.getByRole('tab', { name: 'Add' }).click();
    await page.fill('#motor-form-cust', '2');
    await page.fill('#motor-make', 'TESLA');
    await page.fill('#motor-model', 'MODEL3');
    await page.fill('#motor-reg', 'EV26TES');
    await page.fill('#motor-colour', 'WHITE');
    await page.getByRole('button', { name: 'Create Motor Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('motor-result')).toContainText('TESLA MODEL3');

    await page.getByRole('tab', { name: 'Inquire' }).click();
    await page.getByRole('button', { name: 'Edit This Policy' }).click();
    await page.fill('#motor-colour', 'BLUE');
    await page.getByRole('button', { name: 'Update Motor Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('motor-result')).toContainText('BLUE');

    await page.getByRole('tab', { name: 'Delete' }).click();
    await page.getByRole('button', { name: 'Delete Motor Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
  });

  test('E2E-11: Motor Update (01UMOT) with stale lastChanged triggers RC 02 concurrency conflict', async ({ page }) => {
    await page.goto('/policies/motor');
    await page.fill('#motor-cust', '2');
    await page.fill('#motor-pol', '1');
    await page.getByRole('button', { name: 'Inquire Motor Policy' }).click();
    await page.getByRole('button', { name: 'Edit This Policy' }).click();
    await page.fill('#motor-last-changed', '1999-01-01 00:00:00.000000');
    await page.getByRole('button', { name: 'Update Motor Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 02');
  });

  test('E2E-12: Endowment Inquire (01IEND) retrieves seeded policy #4 (LIONTMR)', async ({ page }) => {
    await page.goto('/policies/endowment');
    await page.fill('#end-cust', '8');
    await page.fill('#end-pol', '4');
    await page.getByRole('button', { name: 'Inquire Endowment Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('endowment-result')).toContainText('LIONTMR');
  });

  test('E2E-13: Endowment Add & Delete lifecycle works cleanly', async ({ page }) => {
    await page.goto('/policies/endowment');
    await page.getByRole('tab', { name: 'Add' }).click();
    await page.fill('#end-form-cust', '8');
    await page.fill('#end-fund', 'E2EFUND');
    await page.fill('#end-life', 'E2E Assured');
    await page.getByRole('button', { name: 'Create Endowment Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('endowment-result')).toContainText('E2EFUND');

    await page.getByRole('tab', { name: 'Delete' }).click();
    await page.getByRole('button', { name: 'Delete Endowment Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
  });

  test('E2E-14: House Inquire (01IHOU) retrieves seeded policy #7 (HOME FARM)', async ({ page }) => {
    await page.goto('/policies/house');
    await page.fill('#house-cust', '6');
    await page.fill('#house-pol', '7');
    await page.getByRole('button', { name: 'Inquire House Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('house-result')).toContainText('HOME FARM');
  });

  test('E2E-15: House Add uppercases postcode and Delete removes policy', async ({ page }) => {
    await page.goto('/policies/house');
    await page.getByRole('tab', { name: 'Add' }).click();
    await page.fill('#house-form-cust', '4');
    await page.fill('#house-prop', 'COTTAGE');
    await page.fill('#house-postcode', 'ox11aa');
    await page.getByRole('button', { name: 'Create House Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('house-result')).toContainText('OX11AA');

    await page.getByRole('tab', { name: 'Delete' }).click();
    await page.getByRole('button', { name: 'Delete House Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
  });

  test('E2E-16: Commercial Search by Policy # (02ICOM) retrieves policy #9 (TURF MOOR)', async ({ page }) => {
    await page.goto('/policies/commercial');
    await page.fill('#com-search-pol', '9');
    await page.getByRole('button', { name: 'Search Commercial Policies' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('commercial-results')).toContainText('TURF MOOR');
  });

  test('E2E-17: Commercial Search by Customer # (03ICOM) retrieves customer #1 (IBM)', async ({ page }) => {
    await page.goto('/policies/commercial');
    await page.getByRole('button', { name: 'Clear Filters' }).click();
    await page.fill('#com-search-cust', '1');
    await page.getByRole('button', { name: 'Search Commercial Policies' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('commercial-results')).toContainText('IBM');
  });

  test('E2E-18: Commercial Search by Postcode (05ICOM) is case-insensitive (bb104bx)', async ({ page }) => {
    await page.goto('/policies/commercial');
    await page.getByRole('button', { name: 'Clear Filters' }).click();
    await page.fill('#com-search-zip', 'bb104bx');
    await page.getByRole('button', { name: 'Search Commercial Policies' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('commercial-results')).toContainText('STADIUM');
  });

  test('E2E-19: Commercial Add (01ACOM) and Delete (01DCOM) via UI', async ({ page }) => {
    await page.goto('/policies/commercial');
    await page.getByRole('tab', { name: 'Add Commercial' }).click();
    await page.fill('#com-cust', '1');
    await page.fill('#com-addr', '99 LONDON RD');
    await page.fill('#com-zip', 'ec1a1bb');
    await page.fill('#com-biz', 'E2E CORP');
    await page.fill('#com-prop', 'WAREHOUSE');
    await page.getByRole('button', { name: 'Create Commercial Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
    await expect(page.getByTestId('commercial-results')).toContainText('EC1A1BB');
    const polId = await page.locator('[data-testid="commercial-results"] tbody tr td').first().innerText();

    await page.getByRole('tab', { name: 'Delete Commercial' }).click();
    await page.fill('#com-del-cust', '1');
    await page.fill('#com-del-pol', polId);
    await page.getByRole('button', { name: 'Delete Commercial Policy' }).click();
    await expect(page.getByTestId('return-code-badge')).toContainText('RC 00');
  });

  test('E2E-20: Commercial PUT update returns HTTP 405 and legacy RC 99 (unsupported)', async ({ request }) => {
    const res = await request.put('/api/v1/policies/commercial/5/9', { data: {} });
    expect(res.status()).toBe(405);
    const body = await res.json();
    expect(body.returnCode).toBe('99');
  });
});
