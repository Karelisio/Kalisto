// Extrait la bibliothèque intégrée de la PWA vers app/src/main/assets/library.json.
// Usage : node tools/extract_library.mjs   (PWA_DIR=/chemin/vers/Calisthenie-Maison si besoin)
import { writeFileSync } from 'node:fs';
import path from 'node:path';
import { DATA_START, REPO_ROOT, VALIDATION_MARK, evalInVm, readIndexHtml, sliceBetween } from './pwa_source.mjs';

const EXPECTED_EXOS = 38;

const block = sliceBetween(readIndexHtml(), DATA_START, VALIDATION_MARK);
const lib = evalInVm(block, `{
  exoLib: EXO_LIB,
  genericTips: GENERIC_TIPS,
  equipmentLabels: EQUIPMENT_LABELS,
  equipmentNotes: EQUIPMENT_NOTES,
  defaultSessions: defaultSessions(),
}`);

// Repasse par JSON pour sortir des objets du contexte vm (ordre des clés conservé).
const out = JSON.parse(JSON.stringify(lib));
if (!Array.isArray(out.exoLib) || out.exoLib.length !== EXPECTED_EXOS) {
  throw new Error(`EXO_LIB contient ${out.exoLib?.length} exercices, ${EXPECTED_EXOS} attendus`);
}
const ids = new Set(out.exoLib.map((e) => e.id));
if (ids.size !== out.exoLib.length) throw new Error('ids EXO_LIB en double');

const target = path.join(REPO_ROOT, 'app', 'src', 'main', 'assets', 'library.json');
writeFileSync(target, JSON.stringify(out, null, 2) + '\n');
console.log(`${path.relative(REPO_ROOT, target)} : ${out.exoLib.length} exercices, ${out.defaultSessions.length} séances par défaut`);
