// Fixture « export réel de la version material-design » (appli Android Capacitor, branche
// material-design du dépôt de la PWA, lue par `git show` sans toucher à sa copie de travail) :
// sert son index.html en local (mode web : pas de Capacitor), le pilote avec Playwright
// (Chromium), y place des données réalistes (anciennes entrées avec actualSets, exercices
// w_…/s_…, séances unilatérales, exercices perso avec muscles et sides), règle l'appli par son
// interface, joue deux séances jusqu'au bilan (répétitions par série, ressenti, note), puis
// récupère l'export par le vrai bouton « 📤 Export ». Écrit :
//   app/src/test/resources/fixtures/md_export.json  texte exact affiché par l'appli
// Déterministe : horloge figée (page.clock) et Math.random à graine fixe.
// Usage : node tools/gen_md_fixture.mjs (Playwright : NODE_PATH global ou `npm i playwright`)
import { mkdtempSync, rmSync, writeFileSync, readFileSync } from 'node:fs';
import { createServer } from 'node:http';
import { createRequire } from 'node:module';
import os from 'node:os';
import path from 'node:path';
import { DATA_START, MD_REF, REPO_ROOT, STORAGE_MARK, evalInVm, gitShow, sliceBetween } from './pwa_source.mjs';

const { chromium } = createRequire(import.meta.url)('playwright');

const FIXTURES = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'fixtures');
const T0 = Date.parse('2026-12-05T17:30:00.000Z');
const DAY = 86400000;

// ---------- Fichiers de la branche dans un dossier temporaire ----------
const root = mkdtempSync(path.join(os.tmpdir(), 'kalisto-md-'));
for (const f of ['index.html', 'manifest.json', 'icon-192.png']) writeFileSync(path.join(root, f), gitShow(MD_REF, f));
const html = readFileSync(path.join(root, 'index.html'), 'utf8');

// toSessionExo de l'appli : forme exacte d'un exercice ajouté à une séance depuis la bibliothèque.
const md = evalInVm(sliceBetween(html, DATA_START, STORAGE_MARK),
  '({ toSessionExo, byId: (id) => [...EXO_LIB, ...WARMUP_LIB, ...STRETCH_LIB].find((e) => e.id === id) })');
const libExo = (id, over = {}) => ({ ...md.toSessionExo(md.byId(id)), ...over });

// ---------- Serveur statique minimal ----------
const TYPES = { '.html': 'text/html; charset=utf-8', '.json': 'application/json', '.png': 'image/png' };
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

// ---------- Données placées dans localStorage (format de l'appli) ----------
const CUSTOM_UNI = 'custom_1796000500000';
function injectedData(defaults) {
  const sessions = [
    ...defaults,
    // Séance construite dans l'appli : échauffement et étirement ajoutés à la main, unilatéraux.
    { id: 's_md_uni01', name: 'Jambes unilatérales', exos: [
      libExo('w_ankles'),
      libExo('pistol_squat_assisted', { sets: 2 }),
      libExo('squat', { sets: 3, val: 15 }),
      { libId: CUSTOM_UNI, name: 'Gainage latéral sur genou', icon: '⭐', type: 'time', sets: 2, val: 20, rest: 20, sides: true },
      libExo('s_quads'),
    ] },
  ];
  const customExos = [
    { id: CUSTOM_UNI, name: 'Gainage latéral sur genou', cat: 'Abdos / Core', type: 'time', icon: '⭐', sets: 3, val: 30, rest: 45, custom: true,
      muscles: ['Obliques', 'Abdominaux', 'Épaules', 'Fessiers (moyen)', 'Hanches', 'Lombaires', 'Dos', 'Trapèzes', 'Avant-bras', 'Biceps',
        'Triceps', 'Pectoraux', 'Quadriceps', 'Mollets'], sides: true },
    { id: 'custom_1796000600000', name: 'Tractions australiennes', cat: 'Haut du corps – Pull', type: 'reps', icon: '⭐', sets: 3, val: 12, rest: 45, custom: true },
  ];
  // Suivi : anciennes entrées (actualSets/actualVal, avant le suivi série par série), puis
  // entrées au format série par série (reps, ressenti, note).
  const old = Array.from({ length: 10 }, (_, i) => {
    const t = T0 - (60 - i * 5) * DAY + i * 3600000;
    const s = defaults[i % defaults.length];
    return { id: 'log_' + t, sessionName: s.name, dateISO: new Date(t).toISOString(), exercises: s.exos.map((e, k) => {
      const ok = (i + k) % 3 !== 0;
      return { name: e.name, icon: e.icon, type: e.type, plannedSets: e.sets, plannedVal: e.val, completed: ok,
        actualSets: ok ? e.sets : Math.max(0, e.sets - 1), actualVal: ok ? e.val : Math.max(0, e.val - 4) };
    }) };
  });
  old[2].id = ''; // très ancienne entrée : id vide
  old[5].id = old[4].id; // id en double
  old[7].dateISO = '2026-10-20T07:15:00Z'; // date sans millisecondes
  const recent = [
    { id: 'log_' + (T0 - 6 * DAY), sessionName: 'Jambes unilatérales', dateISO: new Date(T0 - 6 * DAY).toISOString(), exercises: [
      { name: 'Rotations de chevilles', icon: '🦶', type: 'time', plannedSets: 3, plannedVal: 20, completed: true, reps: null },
      { name: 'Pistol Squat assisté', icon: '🤝', type: 'reps', plannedSets: 2, plannedVal: 6, completed: false, reps: [6, 4] },
      { name: 'Squats', icon: '🦵', type: 'reps', plannedSets: 3, plannedVal: 15, completed: true, reps: [15, 16, 15] },
    ], feeling: 'good', note: '' },
    { id: 'log_' + (T0 - 4 * DAY), sessionName: 'Abdos Express', dateISO: new Date(T0 - 4 * DAY).toISOString(), exercises:
      defaults[5].exos.map((e) => ({ name: e.name, icon: e.icon, type: e.type, plannedSets: e.sets, plannedVal: e.val, completed: true, reps: null })),
    feeling: null, note: '' },
    { id: 'log_' + (T0 - 2 * DAY), sessionName: 'Pull (Tirage)', dateISO: new Date(T0 - 2 * DAY).toISOString(), exercises: [
      { name: 'Rowing sous table', icon: '🪑', type: 'reps', plannedSets: 3, plannedVal: 12, completed: false, reps: [12, 10, 0] },
    ], feeling: 'easy', note: 'Dos 👍 « parfait »' },
  ];
  return { sessions, customExos, logs: [...old, ...recent] };
}

async function longPress(page, selector) {
  const box = await page.locator(selector).boundingBox();
  await page.mouse.move(box.x + box.width / 2, box.y + box.height / 2);
  await page.mouse.down();
  await page.waitForTimeout(800); // LONG_PRESS_MS = 500
  await page.mouse.up();
}

/** Indice `data-review-mode` de la carte du bilan dont le titre est « <emoji> [name] ». */
async function reviewIndex(page, name) {
  const i = await page.evaluate((n) => {
    const card = [...document.querySelectorAll('.card')].find((c) => c.querySelector('[data-review-mode]') && c.querySelector('b')?.textContent.endsWith(' ' + n));
    return card ? card.querySelector('[data-review-mode]').getAttribute('data-review-mode') : null;
  }, name);
  if (i == null) throw new Error(`exercice absent du bilan : ${name}`);
  return i;
}

/** Joue la séance n° [index] jusqu'au bilan ; [repMax] : séries ratées saisies en direct (« Rep max »). */
async function playToReview(page, index, repMax = {}) {
  await page.click('[data-nav="home"]');
  await page.click(`[data-start-session="${index}"]`);
  for (let n = 0; n < 400; n++) {
    if (await page.isVisible('[data-action="saveReview"]')) return;
    if (await page.isVisible('[data-action="confirmSideSwitch"]')) { await page.click('[data-action="confirmSideSwitch"]'); continue; }
    if (await page.isVisible('[data-action="skipSideBreak"]')) { await page.click('[data-action="skipSideBreak"]'); continue; }
    if (await page.isVisible('#liveRepInput')) {
      const key = `${await page.textContent('.exo-name')}|${await page.textContent('.set-count')}`;
      await page.fill('#liveRepInput', String(repMax[key]));
      await page.click('[data-action="confirmRepCount"]');
      continue;
    }
    if (await page.isVisible('[data-action="completeReps"]')) {
      const key = `${await page.textContent('.exo-name')}|${await page.textContent('.set-count')}`;
      await page.click(key in repMax ? '[data-action="skip"]' : '[data-action="completeReps"]');
      continue;
    }
    await page.click('[data-action="skip"]');
  }
  throw new Error('bilan jamais atteint');
}

// ---------- Pilotage ----------
const browser = await chromium.launch();
try {
  const context = await browser.newContext({ locale: 'fr-FR', timezoneId: 'Europe/Paris', serviceWorkers: 'block' });
  await context.addInitScript(() => {
    let seed = 0x5eed1234; // mulberry32 : échauffement automatique reproductible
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
  // Horloge figée, avancée à la main : l'appli ignore la fermeture d'une fiche dans les
  // instants qui suivent son ouverture (clic fantôme), mesurés avec Date.now().
  let now = 0;
  const at = async (t) => { now = t; await page.clock.setFixedTime(new Date(t)); };
  const closeSheet = async () => { await at(now + 2000); await page.click('.sheet [data-action="closeSheet"]'); };
  await at(T0 - DAY);

  await page.goto(base + 'index.html');
  // Premier lancement : séances par défaut semées, réglages enregistrés (journal des nouveautés vu).
  const defaults = await page.evaluate(() => JSON.parse(localStorage.getItem('cal_sessions_v1')));
  if (defaults.length !== 6) throw new Error('séances par défaut inattendues');
  const data = injectedData(defaults);
  await page.evaluate((d) => {
    localStorage.setItem('cal_sessions_v1', JSON.stringify(d.sessions));
    localStorage.setItem('cal_custom_exos_v1', JSON.stringify(d.customExos));
    localStorage.setItem('cal_logs_v1', JSON.stringify(d.logs));
  }, data);
  await page.reload();

  // Réglages par l'interface : son coupé, sonorité, vibration, thème sombre, échauffement long.
  await page.click('[data-sound-btn]');
  await longPress(page, '[data-sound-btn]');
  await page.click('[data-set-sound-profile="soft"]');
  await closeSheet();
  await page.click('[data-toggle="vibrate"]');
  await page.click('[data-action="cycleTheme"]');
  await page.click('[data-action="cycleTheme"]');
  await longPress(page, '[data-warmup-btn]');
  await page.click('[data-set-warmup-mode="long"]');
  // Équipement et « Éviter les fentes ».
  await page.click('[data-action="openEquipment"]');
  await page.click('[data-toggle-equip="chair"]');
  await page.click('[data-toggle-equip="bands"]');
  await page.click('[data-action="toggleAvoidLunges"]');
  await closeSheet();

  // Exercice perso créé par l'interface : durée, unilatéral, muscles choisis.
  await at(T0 - DAY + 600000);
  await page.click('[data-nav="library"]');
  await page.click('[data-action="openCustomExo"]');
  await page.fill('#customName', 'Chaise murale unijambe');
  await page.selectOption('#customType', 'time');
  await page.selectOption('#customCat', 'Bas du corps');
  for (const m of ['Quadriceps', 'Fessiers', 'Mollets']) await page.click(`[data-toggle-custom-muscle="${m}"]`);
  await page.click('[data-set-custom-unilateral="1"]');
  await page.click('[data-action="saveCustomExo"]');

  // Séance 1 : échauffement automatique (long) actif, une série ratée saisie en direct,
  // bilan détaillé série par série, ressenti et note.
  await at(T0 - 3600000);
  await playToReview(page, 6, { 'Pistol Squat assisté|Série 2 / 2': 3 });
  // Bilan : seuls les exercices de la séance sont listés (échauffement automatique exclu).
  const squats = await reviewIndex(page, 'Squats');
  await page.click(`[data-review-mode="${squats}"][data-val="detail"]`);
  await page.fill(`[data-review-rep="${squats}"][data-set="0"]`, '15');
  await page.fill(`[data-review-rep="${squats}"][data-set="1"]`, '12');
  await page.fill(`[data-review-rep="${squats}"][data-set="2"]`, '0');
  const plank = await reviewIndex(page, 'Gainage latéral sur genou');
  await page.click(`[data-review-mode="${plank}"][data-val="detail"]`);
  await page.fill(`[data-review-rep="${plank}"][data-set="0"]`, '25');
  await page.fill(`[data-review-rep="${plank}"][data-set="1"]`, '20');
  await page.click('[data-feeling="hard"]');
  await page.fill('#reviewNote', '  Genou gauche sensible 🦵\nÀ refaire avec plus de repos.  ');
  await page.click('[data-action="saveReview"]');

  // Séance 2 : échauffement coupé, tout comme prévu, ressenti seul.
  await at(T0);
  await page.click('[data-nav="home"]');
  await page.click('[data-warmup-btn]');
  await playToReview(page, 5);
  await page.click('[data-feeling="good"]');
  await page.click('[data-action="saveReview"]');

  // Export par le vrai bouton de l'appli.
  await at(T0 + 60000);
  await page.click('[data-nav="home"]');
  await page.click('[data-action="openExport"]');
  const exported = await page.inputValue('#exportArea');
  const parsed = JSON.parse(exported);
  const played = parsed.logs[parsed.logs.length - 2];
  if (played.feeling !== 'hard' || !played.exercises.some((e) => Array.isArray(e.reps))) throw new Error('bilan détaillé absent de l\'export');
  if (played.exercises.map((e) => e.name).join('|') !== parsed.sessions[6].exos.map((e) => e.name).join('|')) {
    throw new Error('l\'échauffement automatique ne devrait pas être enregistré');
  }
  writeFileSync(path.join(FIXTURES, 'md_export.json'), exported);
  console.log(`fixtures/md_export.json : ${parsed.sessions.length} séances, ${parsed.customExos.length} exercices perso, ${parsed.logs.length} entrées de suivi`);
  console.log('réglages :', JSON.stringify(parsed.settings));
} finally {
  await browser.close();
  server.close();
  rmSync(root, { recursive: true, force: true });
}
