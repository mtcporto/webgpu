const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const os = require('node:os');
const path = require('node:path');
const { createRequire } = require('node:module');
const cliRequire = createRequire(require.resolve('@capacitor/cli/package.json'));
const rimraf = cliRequire('rimraf');

test('Capacitor rimraf handles patched glob and preserves files outside match', async (t) => {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'capacitor-rimraf-'));
  t.after(() => fs.rm(root, { recursive: true, force: true }));
  await fs.mkdir(path.join(root, 'nested'));
  await fs.writeFile(path.join(root, 'remove.tmp'), 'remove');
  await fs.writeFile(path.join(root, 'nested', 'remove.tmp'), 'remove nested');
  await fs.writeFile(path.join(root, 'keep.txt'), 'keep');
  await rimraf.rimraf(path.join(root, '**', '*.tmp'), { glob: true });
  assert.deepEqual((await fs.readdir(root)).sort(), ['keep.txt','nested']);
  assert.deepEqual(await fs.readdir(path.join(root, 'nested')), []);
  await rimraf.rimraf(path.join(root, 'nested'));
  assert.deepEqual(await fs.readdir(root), ['keep.txt']);
});
