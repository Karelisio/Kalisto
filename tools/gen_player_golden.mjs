// Golden du lecteur : exécute le VRAI code du lecteur de la PWA (bloc PLAYER d'index.html,
// évalué dans node:vm avec une horloge et des minuteurs simulés) sur les 6 séances par défaut
// et écrit les traces attendues dans app/src/test/resources/golden/player_traces.json.
// PlayerGoldenTest rejoue les mêmes scénarios sur le moteur Kotlin (player/engine).
// Usage : node tools/gen_player_golden.mjs
import { writeFileSync } from 'node:fs';
import path from 'node:path';
import { DATA_START, REPO_ROOT, STORAGE_MARK, evalInVm, readIndexHtml, sliceBetween } from './pwa_source.mjs';

const PLAYER_MARK = '/* ---------------- PLAYER';
const HELPERS_MARK = '/* ---------------- HELPERS';
const OUT = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'golden', 'player_traces.json');

const html = readIndexHtml();
const code = sliceBetween(html, DATA_START, STORAGE_MARK) + '\n' + sliceBetween(html, PLAYER_MARK, HELPERS_MARK);

// Environnement simulé : horloge pilotée, setInterval/clearInterval manuels, sons et
// vibrations enregistrés dans la trace, rendu et wake lock neutralisés.
const PRELUDE = `
let __now = 0;
// new Date() et Date.now() suivent l'horloge simulée (saveReview : id et dateISO).
const __RealDate = Date;
Date = class extends __RealDate { constructor(...a){ if(a.length) super(...a); else super(__now); } static now(){ return __now; } };
let __timers = [], __timerId = 1, __trace = [];
function setInterval(fn, ms){ const id = __timerId++; __timers.push({ id, fn, ms, next: __now + ms }); return id; }
function clearInterval(id){ __timers = __timers.filter(t => t.id !== id); }
function setTimeout(fn){ fn(); return 0; }
function beep(freq, dur){ __trace.push({ t: __now, kind: 'beep', freq, dur }); }
function vibrate(pattern){ __trace.push({ t: __now, kind: 'vibrate', pattern: [].concat(pattern) }); }
function render(){}
const document = { getElementById: () => null };
function toast(){}
function requestWakeLock(){}
function releaseWakeLock(){}
function saveLogs(){}
let player = null, view = 'home', logs = [], sessions = [];
function findSession(id){ return sessions.find(s => s.id === id); }
`;

const TAIL = `({
  defaultSessions,
  get player(){ return player; },
  get logs(){ return logs; },
  setNow(t){ __now = t; },
  setSessions(list){ sessions = list; },
  reset(){ __now = 0; __timers = []; __trace = []; player = null; view = 'home'; },
  trace(){ return __trace; },
  now(){ return __now; },
  // Avance l'horloge en exécutant les minuteurs échus, dans l'ordre.
  advance(ms){
    const end = __now + ms;
    for(;;){
      const t = __timers.slice().sort((a, b) => a.next - b.next || a.id - b.id)[0];
      if(!t || t.next > end) break;
      __now = t.next; t.next += t.ms; t.fn();
    }
    __now = end;
  },
  saveReview, startSession, pausePlayer, resumePlayer, skipCurrent, completeRepsSet, adjustRest, resetPlayerPhase,
})`;

const pwa = evalInVm(code, TAIL, PRELUDE);
const sessions = pwa.defaultSessions();
pwa.setSessions(sessions);

/** Ajoute une entrée « enter » quand l'étape ou la phase change. */
function makeRecorder() {
  let last = null;
  return () => {
    const p = pwa.player;
    if (!p) return;
    const key = p.phase + ':' + p.stepIdx;
    if (key === last) return;
    last = key;
    const st = p.steps[p.stepIdx];
    pwa.trace().push(p.phase === 'review'
      ? { t: pwa.now(), kind: 'enter', phase: 'review' }
      : { t: pwa.now(), kind: 'enter', phase: p.phase, step: p.stepIdx, exo: st.exoIndex, set: st.setIndex, remaining: p.remaining, running: p.running });
  };
}

/** Avance par pas de 200 ms (période du minuteur de la PWA) en enregistrant les transitions. */
function advanceRecording(record, ms) {
  for (let done = 0; done < ms; done += 200) { pwa.advance(200); record(); }
}

// Scénario 1 : la séance jouée en entier sans rien toucher (« Série terminée » dès qu'une série
// à répétitions s'affiche, « Reprendre » sur le premier minuteur qui attend).
function autoRun(id) {
  pwa.reset();
  const record = makeRecorder();
  pwa.startSession(id); record();
  for (let guard = 0; guard < 100000; guard++) {
    const p = pwa.player;
    if (p.phase === 'review') return pwa.trace().slice();
    const st = p.steps[p.stepIdx];
    if (p.phase === 'work' && st.exo.type !== 'time') { pwa.completeRepsSet(); record(); }
    else if (!p.running) { pwa.resumePlayer(); record(); }
    else advanceRecording(record, 200);
  }
  throw new Error('séance sans fin : ' + id);
}

// Scénario 2 : « Passer » à chaque étape, sans laisser passer le temps.
function skipAll(id) {
  pwa.reset();
  const record = makeRecorder();
  pwa.startSession(id); record();
  while (pwa.player.phase !== 'review') { pwa.skipCurrent(); record(); }
  return pwa.trace().slice();
}

// Scénario 3 : réglage du premier repos (−15 s / +15 s, arrondi, plancher) à des instants variés.
function restAdjust(id) {
  pwa.reset();
  pwa.startSession(id);
  pwa.skipCurrent(); // première série passée → premier repos, minuteur lancé
  const out = [];
  const step = (label, f) => { f(); out.push({ action: label, t: pwa.now(), remaining: pwa.player.remaining, running: pwa.player.running }); };
  step('advance1300', () => pwa.advance(1300));
  step('minus', () => pwa.adjustRest(-15));
  step('advance600', () => pwa.advance(600));
  step('plus', () => pwa.adjustRest(15));
  step('minus', () => pwa.adjustRest(-15));
  step('minus', () => pwa.adjustRest(-15));
  step('minus', () => pwa.adjustRest(-15));
  step('minus', () => pwa.adjustRest(-15));
  step('plus', () => pwa.adjustRest(15));
  step('advance2400', () => pwa.advance(2400));
  step('plus', () => pwa.adjustRest(15));
  return out;
}

// Scénario 4 : bilan enregistré (saveReview) avec des saisies variées, date fixée.
function review(id, answers, at) {
  pwa.reset();
  pwa.startSession(id);
  while (pwa.player.phase !== 'review') pwa.skipCurrent();
  answers.forEach((a, i) => Object.assign(pwa.player.review[i], a));
  pwa.setNow(at);
  pwa.logs.length = 0;
  pwa.saveReview();
  return { at, answers, log: JSON.parse(JSON.stringify(pwa.logs[0])) };
}

const REVIEW_ANSWERS = [
  { completed: true, actualSets: '1', actualVal: '1' },
  { completed: false, actualSets: '2', actualVal: '25' },
  { completed: false, actualSets: '', actualVal: 'abc' },
  { completed: false, actualSets: '12abc', actualVal: '-3' },
  { completed: false, actualSets: ' 4 ', actualVal: '3.9' },
  { completed: false, actualSets: '0x1A', actualVal: '+7' },
];

const result = {
  generatedBy: 'tools/gen_player_golden.mjs',
  sessions: sessions.map((s) => ({ id: s.id, autoRun: autoRun(s.id), skipAll: skipAll(s.id), restAdjust: restAdjust(s.id) })),
  review: review('s_full', REVIEW_ANSWERS, 1796634303007),
};
writeFileSync(OUT, JSON.stringify(result, null, 1) + '\n');
console.log('écrit', path.relative(REPO_ROOT, OUT), result.sessions.map((s) => `${s.id}:${s.autoRun.length}`).join(' '));
