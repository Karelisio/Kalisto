// Goldens de compatibilité avec la version material-design (appli Android Capacitor) : exécute
// son VRAI code (index.html de la branche, lu par `git show`, évalué dans node:vm) et écrit
// app/src/test/resources/golden/md_golden.json :
//   review : entrées de suivi de `saveReview` pour quelques bilans (détaillé, comme prévu…) ;
//   import : golden/native_export.json (export Kotlin) passé à `isValidImportData` puis à
//            l'action `doImport`, et relu par `gatherAllData` (export material-design après import).
// MdCompatTest et SessionReviewTest relisent ces sorties sans node.
// Usage : node tools/gen_md_golden.mjs (après la mise à jour de golden/native_export.json)
import { readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { DATA_START, REPO_ROOT, STATE_MARK, STORAGE_MARK, evalInVm, readMdIndexHtml, sliceBetween } from './pwa_source.mjs';

const GOLDEN_DIR = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'golden');
const html = readMdIndexHtml();

// Date figée : new Date() et Date.now() suivent __now.
const CLOCK = `
let __now = 0;
const __RealDate = Date;
Date = class extends __RealDate { constructor(...a){ if(a.length) super(...a); else super(__now); } static now(){ return __now; } };
`;

// ---------- saveReview ----------
const reviewCode = sliceBetween(html, DATA_START, STORAGE_MARK) + '\n' + sliceBetween(html, 'function saveReview(){', 'function exitPlayer(){');
const md = evalInVm(reviewCode, `({
  defaultSessions,
  run(session, review, feeling, note, at){
    __now = at; logs = [];
    player = { session, review, feeling, note };
    saveReview();
    return logs[0];
  },
})`, CLOCK + `
let player = null, logs = [];
function saveLogs(){}
function exitPlayer(){ player = null; }
function toast(){}
`);

const fullBody = md.defaultSessions().find((s) => s.id === 's_full');
if (!fullBody || fullBody.exos.length !== 6) throw new Error('séance s_full inattendue');
const planned = (e) => ({ detailed: false, reps: Array.from({ length: Math.max(1, e.sets || 1) }, () => String(e.val)) });
const detail = (...reps) => ({ detailed: true, reps });

const scenarios = [
  ['detaille', 1796634303007, 'hard', '  Genou gauche sensible 🦵\nÀ refaire avec plus de repos.  \n', [
    detail('20', '22', 'abc'), // une série illisible : 0, objectif manqué
    detail(' 12', '0x1A', '+10'), // parseInt : espaces, hexadécimal, signe
    null, // comme prévu
    detail('-3', '', '15.9'),
    detail('45', '30', '1e3'), // gainage (secondes) : « 1e3 » vaut 1
    null,
  ]],
  ['comme_prevu', 1796634400000, null, '', [null, null, null, null, null, null]],
  ['ressenti_seul', 1796634500123, 'easy', '   ', [null, detail('10', '11', '10'), null, null, null, null]],
  ['parfait_note', 1796634600999, 'good', 'Séance du soir', [detail('0', '0', '0'), null, null, null, null, detail('30', '30', '30')]],
];
const review = scenarios.map(([name, at, feeling, note, answers]) => {
  const full = answers.map((a, i) => a || planned(fullBody.exos[i]));
  // Copie : saveReview ne modifie pas les réponses, mais on garde l'entrée intacte.
  const log = md.run(fullBody, JSON.parse(JSON.stringify(full)), feeling, note, at);
  return { name, session: 's_full', at, feeling, note, answers: full, log: JSON.parse(JSON.stringify(log)) };
});

// Séance jouée avec échauffement et étirements automatiques (exercices `meta`, `toFlexExo`) :
// ils ont une réponse dans player.review mais ne sont pas enregistrés ; « Rep max » sur une série.
const flex = (srcId, meta, name, icon, val, rest, sides) => ({ libId: null, srcId, meta, name, icon, type: 'time', sets: 1, val, rest, sides });
const played = {
  ...fullBody,
  exos: [
    flex('w_jacks', 'warmup', 'Jumping Jacks', '✖️', 30, 12, false),
    flex('w_ankles', 'warmup', 'Rotations de chevilles', '🦶', 20, 12, true),
    ...fullBody.exos,
    flex('s_quads', 'stretch', 'Étirement quadriceps', '🦵', 30, 15, true),
  ],
};
{
  const answers = played.exos.map((e) => planned(e));
  answers[2] = detail('20', '14', '20'); // Rep max sur la 2e série de squats
  answers[7] = detail('30', '30', '12'); // jumping jacks (durée) : 3e série écourtée
  const log = md.run(played, JSON.parse(JSON.stringify(answers)), 'good', ' Échauffement utile ', 1796634700456);
  review.push({ name: 'avec_echauffement', session: 's_full', played, at: 1796634700456, feeling: 'good', note: ' Échauffement utile ', answers, log: JSON.parse(JSON.stringify(log)) });
}

// ---------- Import d'un export Kotlin puis export material-design ----------
const nativeText = readFileSync(path.join(GOLDEN_DIR, 'native_export.json'), 'utf8');
const native = JSON.parse(nativeText);
const importCode = [
  sliceBetween(html, 'function gatherAllData(){', 'function isPlainObject'),
  sliceBetween(html, 'function isPlainObject', STATE_MARK),
  'const __actions = ({' + sliceBetween(html, 'doImport: ()=>{', 'closeSheet: ()=>closeSheet(),') + '});',
].join('\n');
const imported = evalInVm(importCode, `({
  run(text, at){
    __now = at; __area = { value: text };
    const valid = isValidImportData(JSON.parse(text));
    __actions.doImport();
    return JSON.parse(JSON.stringify({ valid, toasts: __toasts, confirms: __confirms, view, export: gatherAllData() }));
  },
})`, CLOCK + `
let __area = null, __toasts = [], __confirms = 0;
const document = { getElementById: (id) => id === 'importArea' ? __area : null };
function confirm(){ __confirms++; return true; }
function toast(m){ __toasts.push(m); }
function saveSessions(){} function saveCustomExos(){} function saveSettings(){} function saveEquipment(){} function saveLogs(){}
function applyTheme(){} function render(){}
// État d'une installation material-design neuve avant l'import (valeurs de loadSettings/loadEquipment).
let sessions = [], customExos = [], logs = [], sheet = { type: 'import' }, view = 'settings';
let settings = { sound:true, vibrate:true, soundProfile:'classic', theme:'system', warmup:true, warmupMode:'short', avoidLunges:false, lastSeenBuild:null, updateAvailable:false, updateCheckedAt:0 };
let equipment = { pullupBar:false, dipBar:false, chair:false, bench:false, bands:false };
`).run(nativeText, Date.parse(native.exportedAt));
if (!imported.valid || imported.view !== 'home') throw new Error(`export Kotlin refusé par material-design : ${imported.toasts.join(' / ')}`);

const out = { source: 'material-design index.html (saveReview, isValidImportData, doImport, gatherAllData)', review, import: imported };
writeFileSync(path.join(GOLDEN_DIR, 'md_golden.json'), JSON.stringify(out, null, 1) + '\n');
console.log(`golden/md_golden.json : ${review.length} bilans, import ${imported.valid ? 'accepté' : 'refusé'} (${imported.export.logs.length} entrées de suivi)`);
