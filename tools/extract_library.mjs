// Extrait la bibliothèque intégrée de la PWA vers app/src/main/assets/library.json.
// Référence : version material-design (appli Android des utilisateurs actuels), lue par
// `git show origin/material-design:index.html` (MD_REF pour une autre révision).
// Usage : node tools/extract_library.mjs [--source=md|main]   (PWA_DIR=… si besoin)
//   --source=main : ancienne bibliothèque de la PWA web (38 exercices, sans échauffement).
import { writeFileSync } from 'node:fs';
import path from 'node:path';
import {
  DATA_START, REPO_ROOT, STORAGE_MARK, VALIDATION_MARK, evalInVm, readIndexHtml, sliceBetween,
} from './pwa_source.mjs';

const source = (process.argv.find((a) => a.startsWith('--source=')) || '--source=md').split('=')[1];
const fail = (msg) => { throw new Error(`extract_library : ${msg}`); };
// Repasse par JSON pour sortir des objets du contexte vm (ordre des clés conservé).
const plain = (v) => JSON.parse(JSON.stringify(v));

/** EXO_LIB de la PWA web (main) : ses ids doivent tous rester résolubles. */
function mainLibrary() {
  return plain(evalInVm(sliceBetween(readIndexHtml('main'), DATA_START, VALIDATION_MARK), `{
    exoLib: EXO_LIB,
    genericTips: GENERIC_TIPS,
    equipmentLabels: EQUIPMENT_LABELS,
    equipmentNotes: EQUIPMENT_NOTES,
    defaultSessions: defaultSessions(),
  }`));
}

function mdLibrary() {
  const src = readIndexHtml('md');
  const lib = plain(evalInVm(sliceBetween(src, DATA_START, STORAGE_MARK), `{
    exoLib: EXO_LIB,
    warmupCats: WARMUP_CATS,
    warmupLib: WARMUP_LIB,
    stretchCats: STRETCH_CATS,
    stretchLib: STRETCH_LIB,
    flexPlan: FLEX_PLAN,
    flexRest: FLEX_REST,
    sideSwitchSec: SIDE_SWITCH_SEC,
    flexSessionDefaults: FLEX_SESSION_DEFAULTS,
    flexDefaultReps: FLEX_DEFAULT_REPS,
    muscleOptions: MUSCLE_OPTIONS,
    customCatOptions: CUSTOM_CAT_OPTIONS,
    feelingLabels: FEELING_LABELS,
    genericTips: GENERIC_TIPS,
    equipmentLabels: EQUIPMENT_LABELS,
    equipmentNotes: EQUIPMENT_NOTES,
    defaultSessions: defaultSessions(),
  }`));
  // SOUND_PROFILES est déclaré plus loin (bloc AUDIO) : évalué à part.
  const soundProfiles = plain(evalInVm(sliceBetween(src, 'const SOUND_PROFILES', 'function soundProfile'), 'SOUND_PROFILES'));
  const { defaultSessions, ...rest } = lib;
  return { ...rest, soundProfiles, defaultSessions };
}

function checkCount(list, expected, label) {
  if (!Array.isArray(list) || list.length !== expected) fail(`${label} contient ${list?.length} entrées, ${expected} attendues`);
}

const out = source === 'main' ? mainLibrary() : source === 'md' ? mdLibrary() : fail(`source inconnue : ${source}`);
if (source === 'md') {
  checkCount(out.exoLib, 43, 'EXO_LIB');
  checkCount(out.warmupLib, 30, 'WARMUP_LIB');
  checkCount(out.stretchLib, 20, 'STRETCH_LIB');
  // Les libId enregistrés par la PWA web doivent rester résolubles.
  const mdIds = new Set(out.exoLib.map((e) => e.id));
  const missing = mainLibrary().exoLib.map((e) => e.id).filter((id) => !mdIds.has(id));
  if (missing.length) fail(`ids d'EXO_LIB de main absents de material-design : ${missing.join(', ')}`);
  for (const e of out.warmupLib) if (!(e.cat in out.warmupCats)) fail(`catégorie d'échauffement inconnue : ${e.id}`);
  for (const e of out.stretchLib) if (!(e.cat in out.stretchCats)) fail(`catégorie d'étirement inconnue : ${e.id}`);
} else {
  checkCount(out.exoLib, 38, 'EXO_LIB');
}
const all = [...out.exoLib, ...(out.warmupLib || []), ...(out.stretchLib || [])].map((e) => e.id);
if (new Set(all).size !== all.length) fail('ids en double entre EXO_LIB, WARMUP_LIB et STRETCH_LIB');
for (const s of out.defaultSessions) {
  for (const e of s.exos) if (!all.includes(e.libId)) fail(`séance par défaut ${s.id} : libId inconnu ${e.libId}`);
}

const target = path.join(REPO_ROOT, 'app', 'src', 'main', 'assets', 'library.json');
writeFileSync(target, JSON.stringify(out, null, 2) + '\n');
console.log(`${path.relative(REPO_ROOT, target)} (${source}) : ${out.exoLib.length} exercices, `
  + `${out.warmupLib?.length ?? 0} échauffements, ${out.stretchLib?.length ?? 0} étirements, ${out.defaultSessions.length} séances par défaut`);
