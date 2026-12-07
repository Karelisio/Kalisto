// Fixture « export réel de la PWA » : sert la PWA en local, la pilote avec Playwright
// (Chromium), y crée des données réalistes puis récupère l'export par le vrai bouton
// « 📤 Export » de l'appli. Écrit dans app/src/test/resources/fixtures/ :
//   pwa_export.json      texte exact affiché par la PWA (JSON.stringify(gatherAllData(), null, 2))
//   pwa_export.b64gz.txt même texte en base64url(gzip) sans padding, compressé dans le
//                        navigateur par CompressionStream (forme de partage compacte)
// Déterministe : horloge figée (page.clock) et Math.random à graine fixe.
// Usage : node tools/gen_pwa_fixture.mjs
import { readFileSync, writeFileSync } from 'node:fs';
import { createServer } from 'node:http';
import path from 'node:path';
import { createRequire } from 'node:module';
import { REPO_ROOT, pwaDir } from './pwa_source.mjs';

// Playwright installé globalement (NODE_PATH) ou localement : `npm i playwright`.
const { chromium } = createRequire(import.meta.url)('playwright');

const FIXTURES = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'fixtures');
const T0 = Date.parse('2026-11-30T18:45:12.345Z');

// ---------- Serveur statique minimal ----------
const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.json': 'application/json', '.png': 'image/png' };
const root = pwaDir();
const server = createServer((req, res) => {
  const rel = decodeURIComponent(new URL(req.url, 'http://x').pathname).replace(/^\/+/, '') || 'index.html';
  const file = path.join(root, rel);
  if (!file.startsWith(root)) { res.writeHead(403).end(); return; }
  try {
    const body = readFileSync(file);
    res.writeHead(200, { 'content-type': TYPES[path.extname(file)] || 'application/octet-stream' }).end(body);
  } catch { res.writeHead(404).end(); }
});
await new Promise((r) => server.listen(0, '127.0.0.1', r));
const base = `http://127.0.0.1:${server.address().port}/`;

// ---------- Données injectées (format localStorage de la PWA) ----------
// Repassent par loadList (nettoyage non strict + réparation) au rechargement.
function injectedData(defaults) {
  const byId = Object.fromEntries(defaults.map((s) => [s.id, s]));
  const sessions = [
    ...defaults,
    // Séance des premières versions : restBetween et nombres en texte.
    { id: 's_legacy01', name: 'Routine du matin (v1)', restBetween: 30, exos: [
      { libId: 'pushup', name: 'Pompes', icon: '💪', type: 'reps', sets: '3', val: '10', rest: 60 },
      { libId: 'plank', name: 'Gainage', icon: '🧱', type: 'time', sets: 2, val: 45, rest: 30 },
      { libId: '', name: '  Étirements  ', type: 'time', sets: 1, val: 120, rest: 0 },
    ] },
    null, // reste d'un ancien bug : ignoré au chargement
    // Copie modifiée qui réutilise l'id d'une séance par défaut : id régénéré par uniqueIds.
    { ...byId.s_push, name: 'Push (version longue)', exos: byId.s_push.exos.map((e) => ({ ...e, sets: e.sets + 1 })) },
    { id: 's_maison', name: 'Circuit salon 🛋️', restBetween: 1.5, exos: [
      { libId: 'squat', name: 'Squats', icon: '🦵', type: 'reps', sets: 4, val: 15, rest: 45 },
      { libId: 'custom_1700000000000', name: 'Pompes archer', icon: '🏹', type: 'reps', sets: 3, val: 6, rest: 90 },
      { libId: 'custom_1700000500000', name: 'Gainage dynamique', icon: '⭐', type: 'time', sets: 3, val: 40, rest: 20 },
    ] },
  ];
  const customExos = [
    { id: 'custom_1700000000000', name: 'Pompes archer', cat: 'Haut du corps – Push', type: 'reps', icon: '🏹', sets: 3, val: 6, rest: 90, custom: true,
      equip: 'pullupBar', level: 'Avancé', bandTip: 'Passe un élastique sous la poitrine pour t\'aider.', muscles: ['Pectoraux', 'Triceps', 'Épaules'],
      tips: ['Un bras tendu sur le côté, l\'autre fléchi.', 'Alterne les côtés à chaque répétition.'] },
    { id: 'custom_1700000500000', name: 'Gainage dynamique', cat: 'Abdos / Core', type: 'time', icon: '⭐', sets: 3, val: 40, rest: 20, custom: true },
  ];
  // 40 entrées de suivi sur quelques mois (dates et réussites variées).
  const names = ['Full Body Débutant', 'Push (Poussée)', 'Jambes', 'Abdos Express', 'Routine du matin (v1)'];
  const logs = Array.from({ length: 40 }, (_, i) => {
    const t = T0 - (40 - i) * 2.5 * 86400000 + i * 3600000;
    const session = sessions.find((s) => s && s.name === names[i % names.length]);
    return {
      id: 'log_' + t,
      sessionName: names[i % names.length],
      dateISO: new Date(t).toISOString(),
      exercises: session.exos.map((e, k) => {
        const ok = (i + k) % 4 !== 0;
        const sets = Number(e.sets), val = Number(e.val);
        return { name: e.name.trim(), icon: e.icon || '⭐', type: e.type, plannedSets: sets, plannedVal: val, completed: ok,
          actualSets: ok ? sets : Math.max(0, sets - 1), actualVal: ok ? val : Math.max(0, val - 3) };
      }),
    };
  });
  logs[3].id = ''; // très anciennes entrées : id vide
  logs[7].id = logs[6].id; // id dupliqué (deux séances dans la même milliseconde)
  logs[12].dateISO = '2026-02-14T07:30:00Z'; // date sans millisecondes
  logs[20].exercises = []; // séance enregistrée sans exercice
  return { sessions, customExos, logs };
}

// ---------- Pilotage ----------
const browser = await chromium.launch();
try {
  const context = await browser.newContext({ locale: 'fr-FR', timezoneId: 'Europe/Paris', serviceWorkers: 'block' });
  await context.addInitScript(() => {
    let seed = 0x2545f491; // mulberry32 : ids uid() reproductibles
    Math.random = () => {
      seed |= 0; seed = (seed + 0x6d2b79f5) | 0;
      let t = Math.imul(seed ^ (seed >>> 15), 1 | seed);
      t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  });
  const page = await context.newPage();
  page.on('pageerror', (e) => { throw e; });
  page.on('dialog', (d) => d.accept());
  await page.clock.setFixedTime(new Date(T0 - 86400000));

  await page.goto(base + 'index.html');
  // Premier lancement : la PWA sème ses séances par défaut dans localStorage.
  const defaults = await page.evaluate(() => JSON.parse(localStorage.getItem('cal_sessions_v1')));
  if (defaults.length !== 6) throw new Error('séances par défaut inattendues');
  const data = injectedData(defaults);
  await page.evaluate((d) => {
    localStorage.setItem('cal_sessions_v1', JSON.stringify(d.sessions));
    localStorage.setItem('cal_custom_exos_v1', JSON.stringify(d.customExos));
    localStorage.setItem('cal_logs_v1', JSON.stringify(d.logs));
  }, data);
  await page.reload(); // loadList : nettoyage et réparation

  // Réglages et équipement par l'interface.
  await page.click('[data-toggle="sound"]');
  await page.click('[data-action="openEquipment"]');
  await page.click('[data-toggle-equip="pullupBar"]');
  await page.click('[data-toggle-equip="bands"]');
  await page.click('.sheet [data-action="closeSheet"]');

  // Exercice personnalisé créé par l'interface.
  await page.click('[data-nav="library"]');
  await page.click('[data-action="openCustomExo"]');
  await page.fill('#customName', 'Chaise murale unijambe');
  await page.selectOption('#customType', 'time');
  await page.selectOption('#customCat', 'Bas du corps');
  await page.click('[data-action="saveCustomExo"]');

  // Deux séances jouées dans le lecteur (Passer jusqu'au bilan) puis enregistrées au suivi.
  for (const [sessionId, at, missed] of [['s_abs', T0 - 3600000, 1], ['s_legacy01', T0, 0]]) {
    await page.clock.setFixedTime(new Date(at));
    await page.click('[data-nav="home"]');
    await page.click(`[data-start-session="${sessionId}"]`);
    for (let n = 0; n < 200 && !(await page.isVisible('[data-action="saveReview"]')); n++) {
      await page.click('[data-action="skip"]');
    }
    await page.click(`[data-review-done="${missed}"][data-val="0"]`);
    await page.fill(`[data-review-field="sets"][data-i="${missed}"]`, '2');
    await page.fill(`[data-review-field="val"][data-i="${missed}"]`, '7');
    await page.click('[data-action="saveReview"]');
  }

  // Export par le vrai bouton de l'appli.
  await page.clock.setFixedTime(new Date(T0 + 60000));
  await page.click('[data-nav="home"]');
  await page.click('[data-action="openExport"]');
  const exported = await page.inputValue('#exportArea');
  const parsed = JSON.parse(exported);
  console.log(`export PWA : ${parsed.sessions.length} séances, ${parsed.customExos.length} exercices perso, ${parsed.logs.length} entrées de suivi`);

  // Forme compacte : gzip (CompressionStream) puis base64url sans padding, dans le navigateur.
  const packed = await page.evaluate(async (text) => {
    const stream = new Blob([new TextEncoder().encode(text)]).stream().pipeThrough(new CompressionStream('gzip'));
    const bytes = new Uint8Array(await new Response(stream).arrayBuffer());
    let bin = '';
    bytes.forEach((b) => { bin += String.fromCharCode(b); });
    return btoa(bin).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  }, exported);

  writeFileSync(path.join(FIXTURES, 'pwa_export.json'), exported);
  writeFileSync(path.join(FIXTURES, 'pwa_export.b64gz.txt'), packed + '\n');
  console.log('fixtures/pwa_export.json, fixtures/pwa_export.b64gz.txt');
} finally {
  await browser.close();
  server.close();
}
