// Lecture du code de la PWA « Calisthénie Maison » (index.html, en lecture seule)
// et évaluation isolée de ses blocs de données / validation dans node:vm.
//   - main : index.html du dépôt voisin (PWA web, utilisateurs iPhone) — goldens cleanData ;
//   - md   : branche `material-design` (appli Android Capacitor), lue par `git show` sans
//            toucher à la copie de travail — référence de la bibliothèque et du format.
import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import vm from 'node:vm';

export const REPO_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

/** Dossier de la PWA : variable PWA_DIR, sinon le dépôt voisin ../Calisthenie-Maison. */
export function pwaDir() {
  return path.resolve(process.env.PWA_DIR || path.join(REPO_ROOT, '..', 'Calisthenie-Maison'));
}

/** Référence git de la version material-design (variable MD_REF pour une autre branche/commit). */
export const MD_REF = process.env.MD_REF || 'origin/material-design';

/** Fichier d'une révision du dépôt de la PWA (`git show ref:file`), sans checkout. */
export function gitShow(ref, file) {
  try {
    return execFileSync('git', ['-C', pwaDir(), 'show', `${ref}:${file}`], { maxBuffer: 64 * 1024 * 1024 });
  } catch (e) {
    throw new Error(`git show ${ref}:${file} impossible (git -C ${pwaDir()} fetch origin material-design ?) : ${e.message}`);
  }
}

/** index.html de la PWA : `main` (copie de travail, par défaut) ou `md` (branche material-design). */
export function readIndexHtml(variant = 'main') {
  if (variant === 'md') return gitShow(MD_REF, 'index.html').toString('utf8');
  if (variant !== 'main') throw new Error(`variante inconnue : ${variant}`);
  return readFileSync(path.join(pwaDir(), 'index.html'), 'utf8');
}

/** index.html de la version material-design. */
export function readMdIndexHtml() {
  return readIndexHtml('md');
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
export const STATE_MARK = '/* ---------------- STATE';

/**
 * Évalue `code` (déclarations de la PWA) suivi de l'expression `tail` dans un
 * contexte vm neuf et renvoie la valeur de `tail`. `prelude` s'exécute avant.
 */
export function evalInVm(code, tail, prelude = '', globals = {}) {
  const context = vm.createContext({ ...globals });
  return vm.runInContext(`"use strict";\n${prelude}\n${code}\n;(${tail})`, context, { filename: 'index.html' });
}
