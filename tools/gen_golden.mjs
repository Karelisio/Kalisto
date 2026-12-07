// Goldens différentiels JS ↔ Kotlin : passe une série d'entrées dans le VRAI cleanData de
// la PWA (bloc VALIDATION d'index.html évalué dans node:vm) et écrit les sorties attendues
// dans app/src/test/resources/golden/. Les tests Kotlin les relisent sans node.
// Usage : node tools/gen_golden.mjs
import { existsSync, readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { DATA_START, REPO_ROOT, STORAGE_MARK, evalInVm, readIndexHtml, sliceBetween } from './pwa_source.mjs';

const GOLDEN_DIR = path.join(REPO_ROOT, 'app', 'src', 'test', 'resources', 'golden');

// uid(prefix) devient déterministe : prefix + "-1" + "i". Ces ids régénérés sont remplacés
// dans les goldens par « @@regen:<prefix> » ; le test Kotlin vérifie préfixe et unicité.
const PRELUDE = 'Date.now = () => -1; Math.random = () => 0.5;';
const REGEN_SUFFIX = '-1i';
const REGEN_MARK = '@@regen:';

const code = sliceBetween(readIndexHtml(), DATA_START, STORAGE_MARK);
const pwa = evalInVm(code, '({ cleanData, cleanInt, cleanText, cleanIcon, EXO_LIB, defaultSessions })', PRELUDE);

const j = (v) => JSON.stringify(v);
const ex = (name, over = {}) => ({ libId: '', name, icon: '💪', type: 'reps', sets: 3, val: 12, rest: 45, ...over });
const okSession = (id, over = {}) => ({ id, name: `Séance ${id}`, exos: [ex('Pompes', { libId: 'pushup' })], ...over });
const logExo = (over = {}) => ({ name: 'Pompes', icon: '💪', type: 'reps', plannedSets: 3, plannedVal: 12, completed: true, actualSets: 3, actualVal: 12, ...over });
const okLog = (id, over = {}) => ({ id, sessionName: 'Full Body Débutant', dateISO: '2026-03-01T10:00:00.000Z', exercises: [logExo()], ...over });
const many = (n, f) => Array.from({ length: n }, (_, i) => f(i));

/** Cas de cleanData : texte JSON brut (pour garder -0, 1e400, clés en double…). */
const cases = [
  ['export_complet_valide', j({
    app: 'calisthenie-maison', version: 1, exportedAt: '2026-03-01T10:00:00.000Z',
    sessions: pwa.defaultSessions(),
    customExos: [{ id: 'custom_1', name: 'Pompes archer', cat: 'Haut du corps – Push', type: 'reps', icon: '🏹', sets: 3, val: 6, rest: 90, custom: true, equip: 'pullupBar', level: 'Avancé', bandTip: 'Élastique sous la poitrine.', muscles: ['Pectoraux', 'Triceps'], tips: ['Descends lentement.'] }],
    settings: { sound: false, vibrate: true },
    equipment: { pullupBar: true, dipBar: false, chair: true, bench: false, bands: true },
    logs: [okLog('log_1'), okLog('', { exercises: [] })],
  })],
  ['ordre_des_cles_de_sortie', j({ equipment: { bands: true }, logs: [], settings: {}, customExos: [], sessions: [okSession('s_a')] })],
  ['reglages_seuls', j({ settings: { sound: false } })],
  ['equipement_seul_types_faux', j({ equipment: { pullupBar: 'true', dipBar: 1, chair: true, bench: null, extra: true } })],
  ['racine_null', 'null'],
  ['racine_tableau', '[]'],
  ['racine_texte', '"texte"'],
  ['racine_nombre', '12'],
  ['objet_vide', '{}'],
  ['sections_null', j({ sessions: null, logs: null, customExos: null, settings: null, equipment: null })],
  ['sans_section_connue', j({ app: 'calisthenie-maison', version: 1 })],
  ['sessions_pas_liste', j({ sessions: 'x' })],
  ['sessions_objet_et_reglages', j({ sessions: { 0: okSession('s_a') }, settings: { vibrate: false } })],
  ['settings_tableau', j({ settings: [true] })],
  ['equipment_texte_avec_logs', j({ equipment: 'x', logs: [] })],
  ['bornes_et_conversions', j({ sessions: [{ id: 's_b', name: 'Bornes', exos: [
    ex('sets0', { sets: 0 }), ex('sets150', { sets: 150 }), ex('val"12"', { val: '12' }), ex('rest-5', { rest: -5 }),
    ex('rest2.5', { rest: 2.5 }), ex('sets1.5', { sets: 1.5 }), ex('val0', { val: 0 }), ex('val10000', { val: 10000 }),
    ex('rest3601', { rest: 3601 }), ex('rest0.4999', { rest: 0.49999999999999994 }), ex('sets"abc"', { sets: 'abc' }),
    ex('sets""', { sets: '' }), ex('setsTrue', { sets: true }), ex('rest"0x10"', { rest: '0x10' }), ex('val"1e2"', { val: '1e2' }),
    ex('val" 7 "', { val: ' 7 ' }), ex('setsNull', { sets: null }), ex('setsTableau', { sets: [5] }),
    ex('time', { type: 'time', val: null }), ex('TIME', { type: 'TIME', val: undefined }), ex('timeAbc', { type: 'time', val: 'abc' }),
    ex('rest-0.4', { rest: -0.4 }), ex('val"+5"', { val: '+5' }), ex('val"-0x10"', { val: '-0x10' }), ex('val"0b11"', { val: '0b11' }),
    ex('val"0o17"', { val: '0o17' }), ex('val"Infinity"', { val: 'Infinity' }), ex('val"1_000"', { val: '1_000' }),
    ex('val".5"', { val: '.5' }), ex('val"5."', { val: '5.' }), ex('rest"\u00a090\u3000"', { rest: '\u00a090\u3000' }),
  ] }] })],
  ['textes', j({ sessions: [{ id: 12, name: 1.5, exos: [
    ex(12), ex(1.5), ex(1e21), ex(1e-7), ex(0.000001), ex(123456789012345680000), ex(0.30000000000000004),
    ex('  Pompes  '), ex('\u00a0\ufeffPompes\u2028\u3000'), ex('\u001fPompes\u001f'), ex('\u0085Pompes\u0085'), ex('\u180ePompes\u200b'),
    ex('é'.repeat(250)), ex('a'.repeat(199) + '💪'), ex('Pompes', { libId: 'x'.repeat(150) }), ex('Pompes', { libId: 42 }),
  ] }] })],
  ['icones', j({ sessions: [{ id: 's_i', name: 'Icônes', exos: [
    ex('a', { icon: '👨‍👩‍👧‍👦' }), ex('b', { icon: '👨‍👩‍👧‍👦👨‍👩‍👧‍👦' }), ex('c', { icon: '🇫🇷' }), ex('d', { icon: ' 👍🏽 ' }),
    ex('e', { icon: 'abcdefghijklmnop' }), ex('f', { icon: 'abcdefghijklmnopq' }), ex('g', { icon: '' }), ex('h', { icon: '   ' }),
    ex('i', { icon: 5 }), ex('j', { icon: null }), ex('k', { icon: ['💪'] }), ex('l', { icon: '🏳️‍🌈🏳️‍🌈' }), ex('m', { icon: '🧑🏽‍🤝‍🧑🏻' }),
  ] }] })],
  ['seance_sans_liste_exos', j({ sessions: [okSession('s_a'), { id: 's_b', name: 'B' }] })],
  ['seance_exos_vide', j({ sessions: [okSession('s_a'), { id: 's_b', exos: [] }] })],
  ['seance_exos_tous_invalides', j({ sessions: [{ id: 's_c', exos: [null, {}, { name: '' }, { name: '  ' }] }] })],
  ['exo_nom_manquant_n3', j({ sessions: [okSession('s_a'), { id: 's_b', exos: [ex('A'), ex('B'), { name: null }] }] })],
  ['null_partout', j({
    sessions: [null, { id: null, name: null, restBetween: null, exos: [null, { name: 'A', libId: null, icon: null, type: null, sets: null, val: null, rest: null }] }],
    customExos: [null, { name: 'C', id: null, cat: null, equip: null, level: null, bandTip: null, muscles: null, tips: null }],
    logs: [null, { id: null, sessionName: null, dateISO: null, exercises: [null, { name: null, icon: null, type: null, plannedSets: null, completed: null }] }],
    settings: { sound: null, vibrate: null }, equipment: { bands: null },
  })],
  ['seance_200_exos', j({ sessions: [{ id: 's_200', exos: many(200, (i) => ex(`E${i}`)) }] })],
  ['seance_201_exos', j({ sessions: [{ id: 's_201', exos: many(201, (i) => ex(`E${i}`)) }] })],
  ['suivi_201_exos', j({ logs: [okLog('log_201', { exercises: many(201, () => logExo()) })] })],
  ['restBetween', '{"sessions":[' + [
    '{"id":"s_1","restBetween":30,"exos":[{"name":"A"}]}', '{"id":"s_2","restBetween":1.5,"exos":[{"name":"A"}]}',
    '{"id":"s_3","restBetween":"30","exos":[{"name":"A"}]}', '{"id":"s_4","restBetween":null,"exos":[{"name":"A"}]}',
    '{"id":"s_5","restBetween":1e400,"exos":[{"name":"A"}]}', '{"id":"s_6","restBetween":-0,"exos":[{"name":"A"}]}',
    '{"id":"s_7","restBetween":1e21,"exos":[{"name":"A"}]}', '{"id":"s_8","restBetween":true,"exos":[{"name":"A"}]}',
    '{"id":"s_9","restBetween":0,"exos":[{"name":"A"}]}', '{"id":"s_10","restBetween":30.0,"exos":[{"name":"A"}]}',
    '{"id":"s_11","exos":[{"name":"A"}],"restBetween":-12.75}',
  ].join(',') + ']}'],
  ['exos_perso_optionnels', j({ customExos: [
    { id: 'c1', name: 'Equip ok', equip: 'pullupBar', level: ' Débutant ', bandTip: '  Astuce  ', muscles: [1, '', '  Dos ', null, {}, 'x'.repeat(70)], tips: many(13, (i) => `Conseil ${i}`) },
    { id: 'c2', name: 'Equip toString', equip: 'toString', level: 3, muscles: 'Dos', tips: [] },
    { id: 'c3', name: 'Equip __proto__', equip: '__proto__', level: 'n'.repeat(41), bandTip: 7 },
    { id: 'c4', name: 'Equip majuscules', equip: 'PULLUPBAR', cat: '', custom: false, extra: 'ignoré' },
    { id: 'c5', name: 'Equip nombre', equip: 5, cat: '  Gainage  ', type: 'time', val: 'x' },
    { id: 'c6', name: 'Equip hasOwnProperty', equip: 'hasOwnProperty', muscles: many(14, (i) => `M${i}`) },
    { id: 'c7', name: 'Bands', equip: 'bands', bandTip: 'b'.repeat(1001), tips: ['t'.repeat(1001)] },
  ] })],
  ['exos_perso_ids', j({ customExos: [
    { id: 'pushup', name: 'Collision EXO_LIB' }, { id: 'custom_1', name: 'Un' }, { id: 'custom_1', name: 'Doublon' },
    { id: '', name: 'Vide' }, { name: 'Absent' }, { id: 42, name: 'Nombre' }, { id: '  custom_2  ', name: 'Espaces' }, { id: 'squat', name: 'Collision 2' },
  ] })],
  ['seances_ids', j({ sessions: [
    okSession('s_full'), okSession('s_full'), okSession(''), okSession(null), okSession(12), okSession('  s_x  '), okSession('s_x'), okSession('pushup'),
  ] })],
  ['suivi_divers', '{"logs":[' + [
    j(okLog('')), j(okLog('log_1')), j(okLog('log_1', { sessionName: '' })), j(okLog('log_2', { dateISO: 'x'.repeat(50) })),
    '{"id":"log_3","dateISO":1700000000000,"exercises":[]}', j(okLog(7, { exercises: [
      logExo({ completed: 'true' }), logExo({ completed: 1 }), logExo({ completed: false, actualSets: '2', actualVal: 2.5 }),
      logExo({ plannedSets: -3, plannedVal: 10000, type: 'time', name: '' }),
    ] })),
  ].join(',') + ']}'],
  ['suivi_sans_exercices', j({ logs: [okLog('a'), okLog('b'), { id: 'c' }] })],
  ['suivi_exercice_illisible', j({ logs: [okLog('a', { exercises: [logExo(), 'x'] })] })],
  ['suivi_entree_illisible', j({ logs: [okLog('a'), 5] })],
  ['exo_perso_nom_manquant', j({ customExos: [{}] })],
  ['exo_perso_illisible', j({ customExos: [{ name: 'ok' }, 'x'] })],
  ['trop_de_seances', j({ sessions: many(1001, () => ({ exos: [{ name: 'a' }] })) }), { lenient: false }],
  ['trop_exos_perso', j({ customExos: many(1001, () => ({ name: 'a' })) }), { lenient: false }],
  ['cles_en_double', '{"sessions":[{"exos":[{"name":"A","name":"A2"}]}],"settings":{"sound":false},"sessions":[{"id":"s_b","exos":[{"name":"B"}]}]}'],
  ['surrogates_isoles', '{"sessions":[{"id":"s_s","name":"\\ud83d seul","exos":[{"name":"x\\udc4d","icon":"\\ud83d"}]}]}'],
  ['nombres_json_speciaux', '{"sessions":[{"id":"s_n","exos":[{"name":1e21,"sets":1e400,"val":-1e400,"rest":1E2},{"name":5e-324,"sets":-0,"val":12.0,"rest":0.5},{"name":-0,"sets":2.5e0}]}]}'],
  ['espaces_autour', ' \n\t {"settings":{"sound":false}} \r\n '],
  // Textes que JSON.parse refuse : la PWA répond « texte illisible ».
  ['parse_vide', ''],
  ['parse_tronque', '{"sessions":['],
  ['parse_virgule_finale', '{"sessions":[],}'],
  ['parse_tableau_virgule_finale', '[1,]'],
  ['parse_apostrophes', "{'sessions':[]}"],
  ['parse_cle_sans_guillemets', '{sessions:[]}'],
  ['parse_nan', '{"a":NaN}'],
  ['parse_zero_initial', '{"a":01}'],
  ['parse_mot_nu', '{"a":abc}'],
  ['parse_point_initial', '{"a":.5}'],
  ['parse_plus', '{"a":+1}'],
  ['parse_point_final', '{"a":1.}'],
  ['parse_infinity', '{"a":Infinity}'],
  ['parse_undefined', '{"a":undefined}'],
  ['parse_commentaire', '// export\n{}'],
  ['parse_echappement_invalide', '{"a":"\\x41"}'],
  ['parse_deux_objets', '{} {}'],
  ['parse_true_majuscule', '{"a":True}'],
  ['parse_tru', '{"a":tru}'],
  ['parse_tabulation_brute', '{"settings":{},"x":"a\tb"}'],
  ['parse_retour_ligne_brut', '{"settings":{},"x":"a\nb"}'],
  ['echappements_valides', '{"settings":{"sound":false},"x":"a\\tb\\n\\"c\\\\"}'],
];

/** Remplace les ids régénérés (déterministes ici) par un marqueur neutre. */
function markRegenerated(out) {
  for (const [key, prefix] of [['sessions', 's_'], ['customExos', 'custom_']]) {
    (out[key] || []).forEach((x) => { if (x.id === prefix + REGEN_SUFFIX) x.id = REGEN_MARK + prefix; });
  }
  return out;
}

function run(input, strict) {
  let data;
  try { data = JSON.parse(input); } catch { return { parseError: true }; }
  try { return { ok: markRegenerated(JSON.parse(JSON.stringify(pwa.cleanData(data, strict)))) }; } catch (e) { return { error: e.message }; }
}

for (const [, input] of cases) {
  if (input.includes(REGEN_SUFFIX)) throw new Error('entrée contenant le suffixe réservé ' + REGEN_SUFFIX);
}

const cleanCases = cases.map(([name, input, opts = {}]) => ({
  name,
  input,
  strict: run(input, true),
  lenient: opts.lenient === false ? null : run(input, false),
}));

// Primitives : cleanInt (Number(), Math.round), cleanText (String(number), trim, slice), cleanIcon.
const intInputs = ['12', '12.5', '-2.5', '2.5', '-0.5', '0.5', '1.5', '-1.5', '0.49999999999999994', '-0.49999999999999994',
  '1e3', '1.5e1', '1e400', '-1e400', '-0', '999999.5', '-999999.5', '1e6', '123456789', '4503599627370495.5',
  '"12"', '" 12 "', '"\\t12\\n"', '"12abc"', '""', '"   "', '"0x1F"', '"0X1f"', '"-0x10"', '"0b101"', '"0B11"', '"0o17"', '"0O17"',
  '"0o8"', '"0x"', '"1e3"', '"1E-2"', '".5"', '"5."', '"."', '"+5"', '"-5"', '"+-5"', '"Infinity"', '"-Infinity"', '"+Infinity"',
  '"infinity"', '"NaN"', '"1_000"', '"1,5"', '"\\u00a012\\u3000"', '"\\ufeff7"', '"\\u200b7"', '"\\u180e7"', '"\\u00857"', '"\\u001f7"',
  '"\\u20287\\u2029"', '"1e1000"', '"00012"', '"012.50"', '"0.0000001"', '"-0"', '"0xFFFFFFFFFFFFFFFFFFFF"', '"1e"', '"e5"', '"--5"', '"5-"',
  '"\\u0660"', '"１２"', 'true', 'false', 'null', '[]', '[5]', '{}', '{"a":1}'];
const textInputs = ['0', '-0', '12', '1.5', '-1.5', '0.1', '1e21', '1e-7', '0.000001', '0.0000001', '123456789012345678901', '1e20',
  '100', '1.7976931348623157e308', '5e-324', '0.30000000000000004', '1e400', '-1e400', '123.456', '1.0', '1.50', '2e-5',
  '9007199254740993', '4.35', '0.1e-6', '1e+21', '999999999999999999999', '1234567890123456789012', '0.000123', '123e-20', '-1e-7',
  '1e-6', '1.2345678901234567e-7', '2.2250738585072014e-308', '4.9406564584124654e-324', '1.0000000000000002', '9.999999999999999e22',
  '1e23', '8.41e21', '5e-7', '1.5e-9', '"  a  "', '"\\u00a0a\\u2028"', '"\\u001fa\\u001f"', '"\\u0085a\\u0085"', '"\\ufeffa\\ufeff"',
  '"\\u180ea\\u180e"', '"\\u200ba\\u200b"', '"\\u1680\\u2000\\u200aa\\u202f\\u205f"', 'true', 'null', '{}', '[1]'];
const sliceInputs = [['"abcdefgh"', 5], ['"ab💪cd"', 3], ['"ab💪cd"', 4], ['123456', 3], ['1.5e-7', 4], ['"  abc  "', 2]];
const iconInputs = ['"💪"', '" 💪 "', '"👨‍👩‍👧‍👦"', '"👨‍👩‍👧‍👦👨‍👩‍👧‍👦"', '"🇫🇷"', '"👍🏽"', '"abcdefghijklmnop"', '"abcdefghijklmnopq"',
  '""', '"   "', '5', 'null', 'true', '["💪"]', '"🏳️‍🌈🏳️‍🌈"', '"🧑🏽‍🤝‍🧑🏻"', '"\\u00a0⭐\\u00a0"', '"\\ud83d"'];

const primitives = [
  ...intInputs.map((input) => ({ fn: 'cleanInt', input, def: -7, min: -1000000, max: 1000000, result: pwa.cleanInt(JSON.parse(input), -7, -1000000, 1000000) })),
  ...intInputs.map((input) => ({ fn: 'cleanInt', input, def: 45, min: 0, max: 3600, result: pwa.cleanInt(JSON.parse(input), 45, 0, 3600) })),
  ...textInputs.map((input) => ({ fn: 'cleanText', input, max: 1000, result: pwa.cleanText(JSON.parse(input), 1000) })),
  ...sliceInputs.map(([input, max]) => ({ fn: 'cleanText', input, max, result: pwa.cleanText(JSON.parse(input), max) })),
  ...iconInputs.map((input) => ({ fn: 'cleanIcon', input, result: pwa.cleanIcon(JSON.parse(input)) })),
];

function write(name, value) {
  writeFileSync(path.join(GOLDEN_DIR, name), JSON.stringify(value, null, 1) + '\n');
  console.log(`golden/${name}`);
}

/** Une ligne par cas : fichier compact et diffs lisibles. */
function writeCases(name, header, cases, extra = {}) {
  const head = JSON.stringify({ header, ...extra }).slice(0, -1);
  writeFileSync(path.join(GOLDEN_DIR, name), `${head},"cases":[\n${cases.map((c) => JSON.stringify(c)).join(',\n')}\n]}\n`);
  console.log(`golden/${name}`);
}

const header = 'Généré par tools/gen_golden.mjs depuis index.html de la PWA. Ne pas modifier à la main.';
writeCases('clean_cases.json', header, cleanCases, { regenMark: REGEN_MARK });
writeCases('primitives.json', header, primitives);

// Aller-retour export natif → import PWA : l'export Kotlin d'un jeu de données fixe
// (écrit par NativeExportRoundTripTest) repasse dans cleanData strict de la PWA.
const nativeExport = path.join(GOLDEN_DIR, 'native_export.json');
if (existsSync(nativeExport)) {
  const result = run(readFileSync(nativeExport, 'utf8'), true);
  if (!result.ok) throw new Error('la PWA refuse l\'export natif : ' + JSON.stringify(result));
  write('native_export_after_pwa_clean.json', result.ok);
} else {
  console.warn('golden/native_export.json absent : lancer d\'abord ./gradlew testDebugUnitTest -Pkalisto.updateGolden=true');
}
