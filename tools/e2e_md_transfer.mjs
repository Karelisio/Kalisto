// Bout en bout « appli material-design → Kalisto » : sert l'index.html de la copie de travail
// du dépôt voisin (branche material-design modifiée) et pilote sa carte « Kalisto arrive » avec
// Playwright (Chromium), comme dans la WebView Capacitor de l'appli Android :
//   a. stub window.Capacitor (isNativePlatform, getPlatform 'android', nativePromise factice),
//      user agent de WebView Android, données de fixtures/md_export.json injectées : journal des
//      nouveautés de la mise à jour, carte en haut de l'onglet Séances, clic, navigation
//      kalisto://import?payload=… capturée (CDP), charge base64url(gzip) = gatherAllData ;
//   b. page restée visible 1,5 s (Kalisto absente) : « Kalisto ne s'est pas ouverte ? », lien
//      de la Release, « Réessayer », localStorage strictement inchangé ;
//   c. « Réessayer » puis page masquée (Kalisto ouverte) : même lien, date notée, carte réduite
//      après rechargement, localStorage inchangé hors cal_kalisto_transfer_v1 ;
//   d. charge > 400 000 caractères, puis sans CompressionStream : presse-papiers (charge
//      compressée, ou JSON sans compression) = gatherAllData, consigne et lien affichés ;
//   e. navigateur Android (sans Capacitor) : lien intent:// ; iPhone sans Capacitor : pas de carte ;
//   f. écrit fixtures/md_transfer_link.txt (lien kalisto:// complet), relu par MdTransferE2ETest.
// Horloge figée et hasard à graine : sorties reproductibles. Usage : node tools/e2e_md_transfer.mjs
// (Playwright : NODE_PATH global ou `npm i playwright` ; dépôt voisin : PWA_DIR).
import assert from 'node:assert/strict';
import { readFileSync, writeFileSync } from 'node:fs';
import { createServer } from 'node:http';
import { createRequire } from 'node:module';
import path from 'node:path';
import { gunzipSync, gzipSync } from 'node:zlib';
import { REPO_ROOT, pwaDir } from './pwa_source.mjs';

const { chromium } = createRequire(import.meta.url)('playwright');

const FIXTURES = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'fixtures');
const T0 = Date.parse('2026-12-07T09:15:00.000Z'); // ouverture de l'appli
const T1 = T0 + 5000; // transfert
const KEY_TRANSFER = 'cal_kalisto_transfer_v1';
const LS_KEYS = { sessions: 'cal_sessions_v1', customExos: 'cal_custom_exos_v1', settings: 'cal_settings_v1', equipment: 'cal_equipment_v1', logs: 'cal_logs_v1' };
const SECTIONS = Object.keys(LS_KEYS);
const EXPORT_KEYS = ['app', 'version', 'exportedAt', ...SECTIONS];
const RELEASE = 'https://github.com/Karelisio/Kalisto/releases/latest';
const LINK_MAX = 400000;
const NATIVE_RE = /^kalisto:\/\/import\?payload=([A-Za-z0-9_-]+)$/;
const INTENT_RE = new RegExp('^intent://import#Intent;scheme=kalisto;package=com\\.karelisio\\.kalisto;S\\.payload=([A-Za-z0-9_-]+);S\\.browser_fallback_url='
  + encodeURIComponent(RELEASE).replace(/[.%]/g, '\\$&') + ';end$');
const UA = {
  webview: 'Mozilla/5.0 (Linux; Android 14; Pixel 8 Build/AP2A.240905.003; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/131.0.6778.135 Mobile Safari/537.36',
  chrome: 'Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36',
  iphone: 'Mozilla/5.0 (iPhone; CPU iPhone OS 18_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Mobile/15E148 Safari/604.1',
};
const MOBILE = { viewport: { width: 412, height: 915 }, deviceScaleFactor: 2.625, isMobile: true, hasTouch: true };

// ---------- Serveur statique : copie de travail de la branche material-design ----------
const root = pwaDir();
const html = readFileSync(path.join(root, 'index.html'), 'utf8');
const APP_BUILD = /const APP_BUILD = '(\d+)';/.exec(html)[1];
const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.json': 'application/json', '.png': 'image/png' };
const server = createServer((req, res) => {
  const rel = decodeURIComponent(new URL(req.url, 'http://x').pathname).replace(/^\/+/, '') || 'index.html';
  const file = path.join(root, rel);
  if (!file.startsWith(root)) { res.writeHead(403).end(); return; }
  try {
    res.writeHead(200, { 'content-type': TYPES[path.extname(file)] || 'application/octet-stream' }).end(readFileSync(file));
  } catch { res.writeHead(404).end(); }
});
await new Promise((r) => server.listen(0, '127.0.0.1', r));
const base = `http://127.0.0.1:${server.address().port}/`;

// ---------- Données ----------
const fixture = JSON.parse(readFileSync(path.join(FIXTURES, 'md_export.json'), 'utf8'));
const realistic = Object.fromEntries(SECTIONS.map((k) => [k, fixture[k]]));
/**
 * Ce que l'appli garde après son premier lancement en version APP_BUILD : journal des
 * nouveautés vu (lastSeenBuild) et vérification de mise à jour faite (updateAvailable,
 * updateCheckedAt), seuls réglages qu'elle écrit d'elle-même ; Kalisto les ignore.
 */
const afterStartup = (data, native) => ({ ...data, settings: { ...data.settings, lastSeenBuild: APP_BUILD,
  ...(native ? { updateAvailable: false, updateCheckedAt: T0 } : {}) } });

/** Beaucoup de suivi (noms aléatoires, peu compressibles) : charge compressée > 400 000 car. */
function bigData() {
  let seed = 0x9e3779b9;
  const rnd = () => { seed = (Math.imul(seed ^ (seed >>> 15), 0x2c1b3c6d) + 0x6d2b79f5) | 0; return ((seed ^ (seed >>> 13)) >>> 0) / 4294967296; };
  const ALPHA = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
  const word = (n) => Array.from({ length: n }, () => ALPHA[Math.floor(rnd() * ALPHA.length)]).join('');
  const label = () => word(60 + Math.floor(rnd() * 30)) + ' ' + word(60 + Math.floor(rnd() * 30));
  const logs = [...realistic.logs];
  const data = { ...realistic, logs };
  for (let i = 0; ; i++) {
    const t = T0 - (9000 - i) * 3 * 3600000;
    logs.unshift({ id: 'log_' + t, sessionName: label(), dateISO: new Date(t).toISOString(),
      exercises: Array.from({ length: 6 }, () => {
        const type = rnd() < 0.5 ? 'time' : 'reps';
        const sets = 1 + Math.floor(rnd() * 6), val = 5 + Math.floor(rnd() * 90);
        return rnd() < 0.5
          ? { name: label(), icon: '⭐', type, plannedSets: sets, plannedVal: val, completed: true, actualSets: sets, actualVal: val }
          : { name: label(), icon: '⭐', type, plannedSets: sets, plannedVal: val, completed: false, reps: Array.from({ length: sets }, () => Math.floor(rnd() * val)) };
      }) });
    if (i % 10 === 9 && gzipSync(JSON.stringify(data)).toString('base64url').length > LINK_MAX * 1.08) return data;
  }
}

/** Charge base64url(gzip) → objet, comme Kalisto. */
const unpack = (payload) => JSON.parse(gunzipSync(Buffer.from(payload, 'base64url')).toString('utf8'));

function assertExport(obj, data, label) {
  assert.deepEqual(Object.keys(obj), EXPORT_KEYS, `${label} : clés de gatherAllData dans l'ordre`);
  assert.equal(obj.app, 'calisthenie-maison');
  assert.equal(obj.version, 1);
  assert.equal(obj.exportedAt, new Date(T1).toISOString(), `${label} : exportedAt`);
  for (const k of SECTIONS) assert.deepEqual(obj[k], data[k], `${label} : section ${k}`);
}

// ---------- Pilotage ----------
const ok = (msg) => console.log('  ✓ ' + msg);
const browser = await chromium.launch();

/** Script d'init : pont Capacitor factice, comme l'injecte la WebView de l'appli Android. */
function capacitorStub() {
  window.__nativeCalls = [];
  const replies = { MaterialColors: { getDynamicColors: { available: false } }, AppUpdater: { checkForUpdate: { available: false } } };
  window.Capacitor = {
    isNativePlatform: () => true,
    getPlatform: () => 'android',
    Plugins: {},
    nativePromise: (plugin, method, options) => {
      window.__nativeCalls.push(plugin + '.' + method);
      return Promise.resolve((replies[plugin] && replies[plugin][method]) || {});
    },
  };
  // Visibilité pilotable : passer l'appli en arrière-plan quand Kalisto « s'ouvre ».
  window.__visibility = 'visible';
  Object.defineProperty(Document.prototype, 'visibilityState', { configurable: true, get: () => window.__visibility });
  Object.defineProperty(Document.prototype, 'hidden', { configurable: true, get: () => window.__visibility === 'hidden' });
}
function seededRandom() {
  let seed = 0x5eed1234; // mulberry32
  Math.random = () => {
    seed |= 0; seed = (seed + 0x6d2b79f5) | 0;
    let t = Math.imul(seed ^ (seed >>> 15), 1 | seed);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

/**
 * Appli ouverte avec `data` dans localStorage (première ouverture après la mise à jour : le
 * journal des nouveautés s'affiche, on le ferme), horloge à T1 ensuite.
 */
async function openWith(data, { native = false, noCompression = false, ...options } = {}) {
  const context = await browser.newContext({ locale: 'fr-FR', timezoneId: 'Europe/Paris', serviceWorkers: 'block', ...options });
  await context.addInitScript(seededRandom);
  if (native) await context.addInitScript(capacitorStub);
  if (noCompression) await context.addInitScript(() => { delete window.CompressionStream; });
  const page = await context.newPage();
  const errors = [];
  page.on('pageerror', (e) => errors.push(e));
  page.on('console', (m) => { if (m.type() === 'error') errors.push(new Error(m.text())); });
  page.on('dialog', (d) => d.accept());
  await page.clock.setFixedTime(new Date(T0));
  await page.goto(base + 'index.html');
  await page.evaluate(([d, keys]) => {
    localStorage.clear();
    for (const [k, key] of Object.entries(keys)) localStorage.setItem(key, JSON.stringify(d[k]));
  }, [data, LS_KEYS]);
  await page.reload();
  await page.waitForSelector('#app nav.tabs');
  const sheet = page.locator('.sheet');
  await sheet.waitFor({ state: 'visible' });
  const changelog = await sheet.innerText();
  assert.match(changelog, /L'application vient d'être mise à jour/);
  assert.match(changelog, new RegExp(`version ${APP_BUILD}\\s+Nouveau\\s+Transfert vers Kalisto, la nouvelle appli Android`));
  await page.clock.setFixedTime(new Date(T1)); // l'appli ignore un clic juste après l'ouverture d'une fiche
  await sheet.getByRole('button', { name: "C'est noté" }).click();
  await sheet.waitFor({ state: 'detached' });
  // Données relues sans réparation : ce qui est stocké = injecté + tenue du premier lancement.
  const stored = await page.evaluate((keys) => Object.fromEntries(Object.entries(keys).map(([k, key]) => [k, JSON.parse(localStorage.getItem(key))])), LS_KEYS);
  assert.deepEqual(stored, afterStartup(data, native), 'données injectées relues telles quelles');
  return { context, page, errors, stored, changelog };
}
const storage = (page) => page.evaluate(() => Object.fromEntries(Object.keys(localStorage).sort().map((k) => [k, localStorage.getItem(k)])));

/** Capture les navigations demandées par la page (kalisto://, intent://, qui n'aboutissent pas). */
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
const setVisibility = (page, v) => page.evaluate((state) => {
  window.__visibility = state;
  document.dispatchEvent(new Event('visibilitychange'));
  if (state === 'hidden') window.dispatchEvent(new Event('blur'));
}, v);

let link;
try {
  // ----- a, b, c : appli Capacitor -----
  console.log('a. Appli material-design (Capacitor) : lien kalisto://');
  {
    const { context, page, errors, stored } = await openWith(realistic, { native: true, userAgent: UA.webview, ...MOBILE });
    ok(`journal des nouveautés de la version ${APP_BUILD} affiché à l'ouverture (« Transfert vers Kalisto… »), fermé`);
    const calls = await page.evaluate(() => window.__nativeCalls);
    assert.ok(calls.includes('AppUpdater.checkForUpdate') && calls.includes('MaterialColors.getDynamicColors'), 'plugins du démarrage : ' + calls);
    const card = page.locator('[data-kalisto="offer"]');
    await card.waitFor({ state: 'visible' });
    assert.match(await card.innerText(), /^📲 Kalisto arrive : la nouvelle appli\n/);
    const firstCard = await page.evaluate(() => document.querySelector('#app .header').nextElementSibling.getAttribute('data-kalisto'));
    assert.equal(firstCard, 'offer', 'carte en haut de l\'onglet Séances');
    ok(`carte en haut de l'onglet Séances (plugins factices appelés : ${[...new Set(calls)].join(', ')})`);

    const before = await storage(page);
    const urls = await navigations(context, page);
    await card.getByRole('button', { name: 'Transférer mes données' }).click();
    await waitFor(() => urls.length > 0, 'navigation kalisto://');
    const m = NATIVE_RE.exec(urls[0]);
    assert.ok(m, 'forme du lien : ' + urls[0].slice(0, 200));
    assert.ok(m[1].length <= LINK_MAX);
    const payload = unpack(m[1]);
    assertExport(payload, stored, 'charge du lien');
    for (const k of ['sessions', 'customExos', 'equipment', 'logs']) assert.deepEqual(payload[k], fixture[k], `section ${k} = md_export.json`);
    ok(`clic → ${urls[0].slice(0, 36)}… (${urls[0].length} car., base64url sans padding), charge = gatherAllData = données injectées`);
    link = urls[0];
    await page.getByRole('button', { name: 'Ouverture de Kalisto…' }).waitFor();
    assert.ok(await page.getByRole('button', { name: 'Ouverture de Kalisto…' }).isDisabled());

    console.log('b. Kalisto absente : la page reste visible');
    const note = page.locator('[data-kalisto-note="notOpened"]');
    await note.waitFor({ timeout: 5000 });
    assert.equal((await note.innerText()).trim(), "Kalisto ne s'est pas ouverte ? Installe-la d'abord : github.com/Karelisio/Kalisto/releases/latest");
    assert.equal(await note.locator('a').getAttribute('href'), RELEASE);
    assert.deepEqual(await storage(page), before, 'rien noté tant que Kalisto ne s\'est pas ouverte');
    ok('« Kalisto ne s\'est pas ouverte ? Installe-la d\'abord : » + lien de la Release + Réessayer ; localStorage strictement inchangé');

    console.log('c. Réessayer, Kalisto s\'ouvre (page masquée)');
    await page.getByRole('button', { name: 'Réessayer' }).click();
    await waitFor(() => urls.length > 1, 'navigation Réessayer');
    await setVisibility(page, 'hidden');
    assert.equal(urls[1], urls[0], 'Réessayer relance le même lien');
    await page.locator('[data-kalisto="done"]').waitFor({ timeout: 5000 });
    await setVisibility(page, 'visible');
    const after = await storage(page);
    assert.equal(after[KEY_TRANSFER], new Date(T1).toISOString());
    delete after[KEY_TRANSFER];
    assert.deepEqual(after, before, 'localStorage inchangé hors ' + KEY_TRANSFER);
    await page.reload();
    const done = page.locator('[data-kalisto="done"]');
    await done.waitFor({ state: 'visible' });
    assert.equal(await page.locator('.sheet').count(), 0, 'journal pas rouvert');
    assert.equal((await done.innerText()).replace(/\s+/g, ' ').trim(), '📲 Données transférées le 7 décembre 2026 · Renvoyer');
    assert.equal(await page.locator('[data-kalisto="offer"]').count(), 0);
    const reloaded = await storage(page);
    delete reloaded[KEY_TRANSFER];
    assert.deepEqual(reloaded, before, 'localStorage inchangé après rechargement');
    assert.deepEqual(errors, []);
    ok('même lien, date notée (seule clé ajoutée : ' + KEY_TRANSFER + '), carte réduite après rechargement : « Données transférées le 7 décembre 2026 · Renvoyer »');
    await context.close();
  }

  // ----- d : repli presse-papiers -----
  console.log('d. Repli presse-papiers');
  const big = bigData();
  for (const [label, data, extra] of [[`charge > ${LINK_MAX} car.`, big, {}], ['sans CompressionStream', realistic, { noCompression: true }]]) {
    const { context, page, errors, stored } = await openWith(data, { native: true, userAgent: UA.webview, ...MOBILE, permissions: ['clipboard-read', 'clipboard-write'], ...extra });
    let size = 0;
    if (data === big) {
      size = await page.evaluate(async (keys) => {
        const text = JSON.stringify(Object.fromEntries(Object.values(keys).map((k) => [k, JSON.parse(localStorage.getItem(k))])));
        const s = new Blob([text]).stream().pipeThrough(new CompressionStream('gzip'));
        return Math.ceil(new Uint8Array(await new Response(s).arrayBuffer()).length * 4 / 3);
      }, LS_KEYS);
      assert.ok(size > LINK_MAX, `charge compressée > ${LINK_MAX} : ${size}`);
    }
    const before = await storage(page);
    const urls = await navigations(context, page);
    await page.getByRole('button', { name: 'Transférer mes données' }).click();
    const note = page.locator('[data-kalisto-note="copied"]');
    await note.waitFor({ timeout: 10000 });
    const clip = await page.evaluate(() => navigator.clipboard.readText());
    const obj = data === big ? unpack(clip) : JSON.parse(clip);
    if (data === big) assert.match(clip, /^H4sI[A-Za-z0-9_-]+$/, 'charge compressée (Kalisto la reconnaît : H4sI…)');
    else assert.equal(clip.trim()[0], '{', 'JSON non compressé');
    assertExport(obj, stored, 'presse-papiers');
    assert.deepEqual(urls, [], 'aucune navigation');
    assert.equal((await note.innerText()).trim(),
      "Données copiées. Ouvre Kalisto → Réglages → Importer des données → Coller depuis le presse-papiers.\nKalisto n'est pas encore installée ? github.com/Karelisio/Kalisto/releases/latest");
    assert.equal(await note.locator('a').getAttribute('href'), RELEASE);
    assert.equal(await page.locator('[data-kalisto="done"]').count(), 1, 'carte réduite');
    const after = await storage(page);
    assert.equal(after[KEY_TRANSFER], new Date(T1).toISOString());
    delete after[KEY_TRANSFER];
    assert.deepEqual(after, before, 'localStorage inchangé hors ' + KEY_TRANSFER);
    assert.deepEqual(errors, []);
    ok(`${label}${size ? ` (${size} car.)` : ''} : presse-papiers ${(clip.length / 1024).toFixed(0)} Ko = gatherAllData${data === big ? ' (base64url(gzip))' : ' (JSON)'}, consigne + lien, aucune navigation, seule ${KEY_TRANSFER} ajoutée`);
    await context.close();
  }

  // ----- e : navigateurs sans Capacitor -----
  console.log('e. Navigateurs sans Capacitor');
  {
    const { context, page, errors, stored } = await openWith(realistic, { userAgent: UA.chrome, ...MOBILE });
    const urls = await navigations(context, page);
    await page.getByRole('button', { name: 'Transférer mes données' }).click();
    await waitFor(() => urls.length > 0, 'navigation intent://');
    const m = INTENT_RE.exec(urls[0]);
    assert.ok(m, 'forme du lien : ' + urls[0].slice(0, 200));
    assertExport(unpack(m[1]), stored, 'charge intent://');
    await page.locator('[data-kalisto="done"]').waitFor();
    assert.deepEqual(errors, []);
    ok('Chrome Android : lien intent:// (package, scheme, browser_fallback_url encodé), charge = gatherAllData, carte réduite');
    await context.close();
  }
  {
    const { context, page, errors } = await openWith(realistic, { userAgent: UA.iphone, ...MOBILE });
    assert.equal(await page.locator('[data-kalisto]').count(), 0, 'aucune carte Kalisto');
    assert.equal(await page.getByText('Transférer mes données').count(), 0);
    assert.equal(await page.evaluate(() => typeof window.Capacitor), 'undefined');
    assert.deepEqual(errors, []);
    ok('iPhone sans Capacitor : aucune carte');
    await context.close();
  }

  // ----- f : fixture pour le test Kotlin -----
  writeFileSync(path.join(FIXTURES, 'md_transfer_link.txt'), link + '\n');
  console.log(`f. fixtures/md_transfer_link.txt (${link.length} car.)`);
  console.log('OK');
} finally {
  await browser.close();
  server.close();
}
