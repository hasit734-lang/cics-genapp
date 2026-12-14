import fs from 'node:fs';
import path from 'node:path';

const resultsPath = path.resolve('test-results/results.json');
const outDir = path.resolve('../../reports');
fs.mkdirSync(outDir, { recursive: true });

let total = 0;
let passed = 0;
let failed = 0;
let skipped = 0;
const failures = [];

function walkSuites(suites = []) {
  for (const suite of suites) {
    for (const spec of suite.specs || []) {
      for (const t of spec.tests || []) {
        total++;
        const status = t.status;
        if (status === 'expected') passed++;
        else if (status === 'skipped') skipped++;
        else {
          failed++;
          const errMsg = t.results?.map((r) => r.error?.message).filter(Boolean).join(' | ') || 'Failed';
          failures.push({ title: spec.title, error: errMsg });
        }
      }
    }
    walkSuites(suite.suites || []);
  }
}

if (fs.existsSync(resultsPath)) {
  const raw = JSON.parse(fs.readFileSync(resultsPath, 'utf8'));
  walkSuites(raw.suites || []);
}

const passRate = total > 0 ? Number(((passed / total) * 100).toFixed(2)) : 0;
const timestamp = new Date().toISOString();
const commitSha = process.env.GITHUB_SHA || 'local';
const frontendUrl = process.env.BASE_URL || 'N/A';
const backendUrl = process.env.BACKEND_URL || 'N/A';

const summary = {
  timestamp,
  commitSha,
  frontendUrl,
  backendUrl,
  total,
  passed,
  failed,
  skipped,
  passRate,
  failures,
};

fs.writeFileSync(path.join(outDir, 'post-deploy-playwright-report.json'), JSON.stringify(summary, null, 2));

const md = [
  '# Post-Deployment Playwright E2E Report',
  '',
  `- **Timestamp**: ${timestamp}`,
  `- **Commit SHA**: \`${commitSha}\``,
  `- **Frontend Cloud Run URL**: ${frontendUrl}`,
  `- **Backend Cloud Run URL**: ${backendUrl}`,
  `- **Total Tests**: ${total}`,
  `- **Passed**: ${passed}`,
  `- **Failed**: ${failed}`,
  `- **Skipped**: ${skipped}`,
  `- **Pass Percentage**: **${passRate}%**`,
  '',
  ...(failures.length
    ? ['## Failures', '', ...failures.map((f) => `- **${f.title}**: ${f.error}`)]
    : ['## Result', '', 'All post-deployment E2E verification checks passed.']),
  '',
].join('\n');

fs.writeFileSync(path.join(outDir, 'post-deploy-playwright-report.md'), md);

if (process.env.GITHUB_STEP_SUMMARY) {
  fs.appendFileSync(process.env.GITHUB_STEP_SUMMARY, md + '\n');
}

console.log(md);
