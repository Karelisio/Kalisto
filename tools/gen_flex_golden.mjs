// Golden de l'échauffement / des étirements automatiques et de la durée estimée de la version
// material-design : exécute son VRAI code (index.html de la branche, lu par `git show`, évalué
// dans node:vm) avec Math.random remplacé par mulberry32 (même générateur que FlexGoldenTest)
// et écrit app/src/test/resources/golden/flex_golden.json :
//   cases     : buildWarmupExos + buildStretchExos (dans l'ordre de startSession) pour chaque
//               séance × court/long × avec/sans équipement × avoidLunges × graine ;
//   estimate  : estimateFlexSeconds (OFF, court, long) ;
//   cards     : sessionSeconds et minutes affichées sur la carte (`renderHome`) par mode.
// Usage : node tools/gen_flex_golden.mjs
import { writeFileSync } from 'node:fs';
import path from 'node:path';
import { DATA_START, REPO_ROOT, STORAGE_MARK, evalInVm, readMdIndexHtml, sliceBetween } from './pwa_source.mjs';

const GOLDEN_DIR = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'golden');
const html = readMdIndexHtml();

const code = [
  sliceBetween(html, DATA_START, STORAGE_MARK),
  sliceBetween(html, 'function avgVal(list)', 'function getTipsFor(id)'),
].join('\n');

// mulberry32 : générateur 32 bits déterministe, réimplémenté à l'identique en Kotlin.
const PRELUDE = `
function mulberry32(a){ return function(){ a |= 0; a = a + 0x6D2B79F5 | 0; let t = Math.imul(a ^ a >>> 15, 1 | a); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; }; }
let settings = { warmup:true, warmupMode:'short', avoidLunges:false };
let equipment = { pullupBar:false, dipBar:false, chair:false, bench:false, bands:false };
let customExos = [];
`;

const md = evalInVm(code, `({
  defaultSessions,
  WARMUP_LIB, STRETCH_LIB,
  flex(session, mode, allEquipment, avoidLunges, seed){
    settings = { warmup:true, warmupMode:mode, avoidLunges };
    for (const k of Object.keys(equipment)) equipment[k] = allEquipment;
    Math.random = mulberry32(seed);
    // startSession : mêmes appels, dans le même ordre (échauffement puis étirements).
    const mainExos = { exos: session.exos.slice() };
    const warmup = buildWarmupExos(mainExos);
    const stretch = buildStretchExos(mainExos);
    return JSON.parse(JSON.stringify({ warmup, stretch, weights: getSessionMuscleWeights(mainExos) }));
  },
  estimate(warmup, mode){ settings = { warmup, warmupMode:mode, avoidLunges:false }; return estimateFlexSeconds(); },
  sessionSeconds,
})`, PRELUDE);

// Séance supplémentaire : contient déjà des mouvements d'échauffement / étirement (exclus de la
// sélection auto), un exercice à matériel et un muscle « Fessiers (moyen) » (préfixes).
const extra = {
  id: 's_extra', name: 'Mixte (test)',
  exos: [
    { libId: 'w_jacks', name: 'Jumping jacks', icon: '⭐', type: 'time', sets: 3, val: 30, rest: 30 },
    { libId: 'pull_up', name: 'Tractions', icon: '⬆️', type: 'reps', sets: 4, val: 5, rest: 90 },
    { libId: 'hip_abduction', name: 'Abduction', icon: '🦵', type: 'reps', sets: 2, val: 15, rest: 30, sides: true },
    { libId: 's_chest', name: 'Étirement pectoraux', icon: '🙆', type: 'time', sets: 1, val: 30, rest: 15 },
    { libId: 'inconnu', name: 'Exercice supprimé', icon: '❓', type: 'reps', sets: 0, val: 10, rest: 30 },
  ],
};
const sessions = [...md.defaultSessions(), extra];
const seeds = [1, 42, 20261207];
const cases = [];
for (const session of sessions) {
  for (const mode of ['short', 'long']) {
    for (const allEquipment of [false, true]) {
      for (const avoidLunges of [false, true]) {
        for (const seed of seeds) {
          const out = md.flex(session, mode, allEquipment, avoidLunges, seed);
          cases.push({ session: session.id, mode, equipment: allEquipment, avoidLunges, seed, ...out });
        }
      }
    }
  }
}

const estimate = { off: md.estimate(false, 'short'), short: md.estimate(true, 'short'), long: md.estimate(true, 'long') };
const cards = sessions.map((s) => {
  const workSec = md.sessionSeconds(s);
  const byMode = {};
  for (const [k, flexSec] of Object.entries(estimate)) {
    byMode[k] = { estMin: Math.round((workSec + flexSec) / 60), flexMin: Math.round(flexSec / 60) };
  }
  return { session: s.id, workSec, ...byMode };
});

const out = { source: 'material-design index.html (buildWarmupExos, buildStretchExos, estimateFlexSeconds, sessionSeconds)', extra, seeds, estimate, cards, cases };
writeFileSync(path.join(GOLDEN_DIR, 'flex_golden.json'), JSON.stringify(out, null, 1) + '\n');
console.log(`golden/flex_golden.json : ${cases.length} cas, estimation ${JSON.stringify(estimate)}`);
