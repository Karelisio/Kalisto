// Lecture du code de la PWA « Calisthénie Maison » (index.html, en lecture seule)
// et évaluation isolée de ses blocs de données / validation dans node:vm.
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import vm from 'node:vm';

export const REPO_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

/** Dossier de la PWA : variable PWA_DIR, sinon le dépôt voisin ../Calisthenie-Maison. */
export function pwaDir() {
  return path.resolve(process.env.PWA_DIR || path.join(REPO_ROOT, '..', 'Calisthenie-Maison'));
}

export function readIndexHtml() {
  return readFileSync(path.join(pwaDir(), 'index.html'), 'utf8');
}

/** Extrait le texte compris entre deux marqueurs (début inclus, fin exclue). */
export function sliceBetween(src, startMarker, endMarker) {
  const start = src.indexOf(startMarker);
  if (start < 0) throw new Error(`marqueur introuvable : ${startMarker}`);
  const end = src.indexOf(endMarker, start);
  if (end < 0) throw new Error(`marqueur introuvable : ${endMarker}`);
  return src.slice(start, end);
}

export const DATA_START = 'const EXO_LIB';
export const VALIDATION_MARK = '/* ---------------- VALIDATION';
export const STORAGE_MARK = '/* ---------------- STORAGE';

/**
 * Évalue `code` (déclarations de la PWA) suivi de l'expression `tail` dans un
 * contexte vm neuf et renvoie la valeur de `tail`. `prelude` s'exécute avant.
 */
export function evalInVm(code, tail, prelude = '') {
  const context = vm.createContext({});
  return vm.runInContext(`"use strict";\n${prelude}\n${code}\n;(${tail})`, context, { filename: 'index.html' });
}
