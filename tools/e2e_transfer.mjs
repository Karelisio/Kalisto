// Bout en bout « PWA → Kalisto » : sert la PWA (dépôt voisin) en local et pilote son bouton
// « Transférer mes données » avec Playwright (Chromium), comme sur un téléphone Android.
//   a. user agent Android : carte visible, clic, lien intent:// capturé (CDP), forme exacte
//      et charge base64url(gzip(gatherAllData)) identique aux données injectées ;
//   b. user agent iPhone (et bureau) : aucune carte, #app identique à celui de `main` ;
//   c. charge > 200 000 caractères (ou CompressionStream absent) : fichier kalisto-donnees.json
//      téléchargé, contenu = gatherAllData ;
//   d. localStorage inchangé hors cal_kalisto_transfer_v1, carte réduite après rechargement ;
//   e. écrit fixtures/pwa_transfer_link.txt (lien complet) et fixtures/pwa_transfer_file.json,
//      relus par PwaTransferE2ETest (Kotlin) : payload → ImportIntents → parseImport.
// Données de (a) : fixtures/pwa_export.json (export réel de la PWA). Horloge figée : sorties
// reproductibles. Usage : node tools/e2e_transfer.mjs
import { execFileSync } from 'node:child_process';
import { mkdtempSync, readFileSync, rmSync, writeFileSync, copyFileSync } from 'node:fs';
import { createServer } from 'node:http';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { createRequire } from 'node:module';
import { gunzipSync, gzipSync } from 'node:zlib';
import assert from 'node:assert/strict';
import { REPO_ROOT, pwaDir } from './pwa_source.mjs';

// Playwright installé globalement (NODE_PATH) ou localement : `npm i playwright`.
const { chromium } = createRequire(import.meta.url)('playwright');

const FIXTURES = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'fixtures');
const T0 = Date.parse('2026-11-30T18:45:12.345Z');
const KEY_TRANSFER = 'cal_kalisto_transfer_v1';
const LS_KEYS = { sessions: 'cal_sessions_v1', customExos: 'cal_custom_exos_v1', settings: 'cal_settings_v1', equipment: 'cal_equipment_v1', logs: 'cal_logs_v1' };
const SECTIONS = Object.keys(LS_KEYS);
const EXPORT_KEYS = ['app', 'version', 'exportedAt', ...SECTIONS];
const RELEASE = 'https://github.com/Karelisio/Kalisto/releases/latest';
const LINK_RE = new RegExp('^intent://import#Intent;scheme=kalisto;package=com\\.karelisio\\.kalisto;S\\.payload=([A-Za-z0-9_-]+);S\\.browser_fallback_url='
  + encodeURIComponent(RELEASE).replace(/[.%]/g, '\\$&') + ';end$');
const UA = {
  android: 'Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36',
  honor: 'Mozilla/5.0 (Linux; Android 13; ANY-NX1 Build/HONORANY-N31; wv) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36',
  iphone: 'Mozilla/5.0 (iPhone; CPU iPhone OS 18_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Mobile/15E148 Safari/604.1',
};
const MOBILE = { viewport: { width: 412, height: 915 }, deviceScaleFactor: 2.625, isMobile: true, hasTouch: true };

// ---------- Serveurs statiques : branche courante et `main` ----------
const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.json': 'application/json', '.png': 'image/png' };
async function serve(root) {
  const server = createServer((req, res) => {
    const rel = decodeURIComponent(new URL(req.url, 'http://x').pathname).replace(/^\/+/, '') || 'index.html';
    const file = path.join(root, rel);
    if (!file.startsWith(root)) { res.writeHead(403).end(); return; }
    try {
      res.writeHead(200, { 'content-type': TYPES[path.extname(file)] || 'application/octet-stream' }).end(readFileSync(file));
    } catch { res.writeHead(404).end(); }
  });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  return { server, base: `http://127.0.0.1:${server.address().port}/` };
}
const root = pwaDir();
const mainDir = mkdtempSync(path.join(tmpdir(), 'pwa-main-'));
writeFileSync(path.join(mainDir, 'index.html'), execFileSync('git', ['-C', root, 'show', 'main:index.html']));
copyFileSync(path.join(root, 'manifest.json'), path.join(mainDir, 'manifest.json'));

// ---------- Données ----------
const fixture = JSON.parse(readFileSync(path.join(FIXTURES, 'pwa_export.json'), 'utf8'));
const realistic = Object.fromEntries(SECTIONS.map((k) => [k, fixture[k]]));

/** Beaucoup de suivi (noms aléatoires, peu compressibles : un vrai suivi se compresse bien mieux) : charge compressée > 200 000 caractères. */
function bigData() {
  let seed = 0x9e3779b9;
  const rnd = () => { seed = (Math.imul(seed ^ (seed >>> 15), 0x2c1b3c6d) + 0x6d2b79f5) | 0; return ((seed ^ (seed >>> 13)) >>> 0) / 4294967296; };
  const ALPHA = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
  const word = (n) => Array.from({ length: n }, () => ALPHA[Math.floor(rnd() * ALPHA.length)]).join('');
  // Noms longs (≤ 200 car., limite de cleanText) : le moins d'octets pour franchir le seuil.
  const label = () => word(60 + Math.floor(rnd() * 30)) + ' ' + word(60 + Math.floor(rnd() * 30));
  const logs = [];
  const data = { ...realistic, logs };
  for (let i = 0; ; i++) {
    const t = T0 - (6000 - i) * 3 * 3600000;
    logs.push({ id: 'log_' + t, sessionName: label(), dateISO: new Date(t).toISOString(),
      exercises: Array.from({ length: 6 }, () => {
        const type = rnd() < 0.5 ? 'time' : 'reps';
        const sets = 1 + Math.floor(rnd() * 6), val = 5 + Math.floor(rnd() * 90), ok = rnd() < 0.7;
        return { name: label(), icon: '⭐', type, plannedSets: sets, plannedVal: val, completed: ok,
          actualSets: ok ? sets : Math.floor(rnd() * sets), actualVal: ok ? val : Math.floor(rnd() * val) };
      }) });
    if (i % 10 === 9 && gzipSync(JSON.stringify(data)).toString('base64url').length > 215000) return data;
  }
}

/** Charge base64url(gzip) → objet, comme Kalisto (padding facultatif). */
const unpack = (payload) => JSON.parse(gunzipSync(Buffer.from(payload, 'base64url')).toString('utf8'));

function assertExport(obj, data, label) {
  assert.deepEqual(Object.keys(obj), EXPORT_KEYS, `${label} : clés de gatherAllData dans l'ordre`);
  assert.equal(obj.app, 'calisthenie-maison');
  assert.equal(obj.version, 1);
  assert.match(obj.exportedAt, /^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d\.\d{3}Z$/);
  for (const k of SECTIONS) assert.deepEqual(obj[k], data[k], `${label} : section ${k}`);
}

// ---------- Pilotage ----------
const ok = (msg) => console.log('  ✓ ' + msg);
const cur = await serve(root);
const old = await serve(mainDir);
const browser = await chromium.launch();

/** Page sur `base`, données injectées dans localStorage puis rechargement (loadList). */
async function openWith(base, data, options = {}) {
  const context = await browser.newContext({ locale: 'fr-FR', timezoneId: 'Europe/Paris', serviceWorkers: 'block', acceptDownloads: true, ...options });
  if (options.noCompression) await context.addInitScript(() => { delete window.CompressionStream; });
  const page = await context.newPage();
  const errors = [];
  page.on('pageerror', (e) => errors.push(e));
  page.on('dialog', (d) => d.accept());
  await page.clock.setFixedTime(new Date(T0));
  await page.goto(base + 'index.html');
  await page.evaluate(([d, keys]) => {
    localStorage.clear();
    for (const [k, key] of Object.entries(keys)) localStorage.setItem(key, JSON.stringify(d[k]));
  }, [data, LS_KEYS]);
  await page.reload();
  await page.waitForSelector('#app nav.tabs');
  // Données relues sans réparation : ce qui est stocké = ce qui a été injecté.
  const stored = await page.evaluate((keys) => Object.fromEntries(Object.entries(keys).map(([k, key]) => [k, JSON.parse(localStorage.getItem(key))])), LS_KEYS);
  assert.deepEqual(stored, data, 'données injectées relues telles quelles');
  return { context, page, errors };
}
const storage = (page) => page.evaluate(() => Object.fromEntries(Object.keys(localStorage).sort().map((k) => [k, localStorage.getItem(k)])));

/** Capture les navigations demandées par la page (y compris intent://, qui n'aboutit pas). */
async function navigations(context, page) {
  const cdp = await context.newCDPSession(page);
  await cdp.send('Page.enable');
  const urls = [];
  cdp.on('Page.frameRequestedNavigation', (e) => urls.push(e.url));
  return urls;
}
async function waitFor(fn, label) {
  for (let i = 0; i < 100; i++) { if (fn()) return; await new Promise((r) => setTimeout(r, 50)); }
  throw new Error('délai dépassé : ' + label);
}

let link, transferFile;
try {
  // ----- a + d : Android, lien intent:// -----
  console.log('a. Android : lien intent://');
  for (const ua of ['android', 'honor']) {
    const { context, page, errors } = await openWith(cur.base, realistic, { userAgent: UA[ua], ...MOBILE });
    const card = page.locator('[data-kalisto="offer"]');
    await card.waitFor({ state: 'visible' });
    assert.match(await card.innerText(), /Kalisto arrive en appli Android/);
    const firstCard = await page.evaluate(() => document.querySelector('#app .header').nextElementSibling.getAttribute('data-kalisto'));
    assert.equal(firstCard, 'offer', 'carte en haut de l\'onglet Séances');
    const before = await storage(page);
    const urls = await navigations(context, page);
    await page.getByRole('button', { name: 'Transférer mes données' }).click();
    await waitFor(() => urls.length > 0, 'navigation intent://');
    const m = LINK_RE.exec(urls[0]);
    assert.ok(m, 'forme du lien : ' + urls[0].slice(0, 200));
    assertExport(unpack(m[1]), realistic, 'charge du lien');
    assert.equal(unpack(m[1]).exportedAt, new Date(T0).toISOString());
    ok(`${ua} : carte visible, lien ${urls[0].length} car. (package, scheme, fallback encodé), charge = données injectées`);
    if (ua === 'android') link = urls[0];

    // d. localStorage : seule la date du transfert s'ajoute.
    const after = await storage(page);
    assert.equal(after[KEY_TRANSFER], new Date(T0).toISOString());
    delete after[KEY_TRANSFER];
    assert.deepEqual(after, before, 'localStorage inchangé hors ' + KEY_TRANSFER);
    await page.locator('[data-kalisto="done"]').waitFor();
    await page.reload();
    const done = page.locator('[data-kalisto="done"]');
    await done.waitFor({ state: 'visible' });
    assert.equal((await done.innerText()).replace(/\s+/g, ' ').trim(), '📲 Données transférées le 30 novembre 2026 · Renvoyer');
    assert.equal(await page.locator('[data-kalisto="offer"]').count(), 0);
    await done.getByRole('button', { name: 'Renvoyer' }).click();
    await waitFor(() => urls.length > 1, 'navigation Renvoyer');
    assert.equal(urls[1], urls[0], 'Renvoyer relance le même transfert');
    const final = await storage(page);
    delete final[KEY_TRANSFER];
    assert.deepEqual(final, before);
    assert.deepEqual(errors, []);
    if (ua === 'android') ok('d. localStorage inchangé (hors ' + KEY_TRANSFER + '), carte réduite après rechargement, Renvoyer = même lien');
    await context.close();
  }

  // ----- b : iPhone et bureau, DOM identique à main -----
  console.log('b. iPhone / bureau : aucune différence avec main');
  for (const [label, options] of [['iPhone', { userAgent: UA.iphone, ...MOBILE }], ['bureau', {}]]) {
    const html = [];
    for (const base of [cur.base, old.base]) {
      const { context, page, errors } = await openWith(base, realistic, options);
      assert.equal(await page.locator('[data-kalisto]').count(), 0, 'aucune carte Kalisto');
      assert.equal(await page.getByText('Transférer mes données').count(), 0);
      html.push(await page.evaluate(() => document.getElementById('app').innerHTML));
      assert.deepEqual(errors, []);
      await context.close();
    }
    assert.equal(html[0], html[1], `${label} : #app identique à main`);
    ok(`${label} : pas de carte, innerHTML de #app identique à main (${html[0].length} car.)`);
  }

  // ----- c : repli fichier -----
  console.log('c. Repli fichier kalisto-donnees.json');
  const big = bigData();
  for (const [label, data, extra] of [['charge > 200 000 car.', big, {}], ['sans CompressionStream', realistic, { noCompression: true }]]) {
    const { context, page, errors } = await openWith(cur.base, data, { userAgent: UA.android, ...MOBILE, ...extra });
    assert.equal(await page.evaluate(() => typeof navigator.share), 'undefined', 'navigator.share absent en headless');
    if (data === big) {
      const size = await page.evaluate(async () => {
        const text = JSON.stringify(Object.fromEntries(['cal_sessions_v1', 'cal_custom_exos_v1', 'cal_settings_v1', 'cal_equipment_v1', 'cal_logs_v1'].map((k) => [k, JSON.parse(localStorage.getItem(k))])));
        const s = new Blob([text]).stream().pipeThrough(new CompressionStream('gzip'));
        return Math.ceil(new Uint8Array(await new Response(s).arrayBuffer()).length * 4 / 3);
      });
      assert.ok(size > 200000, 'charge compressée > 200 000 : ' + size);
    }
    const before = await storage(page);
    const urls = await navigations(context, page);
    const [download] = await Promise.all([page.waitForEvent('download'), page.getByRole('button', { name: 'Transférer mes données' }).click()]);
    assert.equal(download.suggestedFilename(), 'kalisto-donnees.json');
    const text = readFileSync(await download.path(), 'utf8');
    assertExport(JSON.parse(text), data, 'fichier');
    assert.deepEqual(urls.filter((u) => u.startsWith('intent:')), [], 'pas de lien intent://');
    const note = page.locator('[data-kalisto="done"]');
    await note.waitFor();
    const noteText = await note.innerText();
    assert.match(noteText, /Ouvre ce fichier avec Kalisto \(Partager → Kalisto, ou depuis Kalisto : Réglages → Importer\)/);
    assert.equal(await note.locator('a').getAttribute('href'), RELEASE);
    const after = await storage(page);
    assert.ok(after[KEY_TRANSFER]);
    delete after[KEY_TRANSFER];
    assert.deepEqual(after, before, 'localStorage inchangé');
    assert.deepEqual(errors, []);
    ok(`${label} : fichier ${(text.length / 1024).toFixed(0)} Ko = gatherAllData, consigne et lien Release affichés`);
    if (data === big) transferFile = text;
    await context.close();
  }

  // ----- e : fixtures pour le test Kotlin -----
  writeFileSync(path.join(FIXTURES, 'pwa_transfer_link.txt'), link + '\n');
  writeFileSync(path.join(FIXTURES, 'pwa_transfer_file.json'), transferFile);
  console.log('e. fixtures/pwa_transfer_link.txt, fixtures/pwa_transfer_file.json');
  console.log('OK');
} finally {
  await browser.close();
  cur.server.close();
  old.server.close();
  rmSync(mainDir, { recursive: true, force: true });
}
