package com.karelisio.kalisto.domain

/** Bornes et pas des réglages d'exercice : mêmes valeurs que `cleanExo` et les steppers de la PWA. */
object ExoBounds {
    val SETS = 1..99
    val VALUE = 1..9999
    val REST = 0..3600

    const val SETS_STEP = 1
    const val REST_STEP = 15

    /** Pas du stepper de valeur : 5 s (durée) ou 1 répétition. */
    fun valueStep(type: ExoType): Int = if (type == ExoType.TIME) 5 else 1

    /** Minimum atteint au stepper : 5 s (durée) ou 1 répétition (`data-stepper` de la PWA). */
    fun stepperMinValue(type: ExoType): Int = if (type == ExoType.TIME) 5 else 1

    /** Valeur par défaut d'un nouvel exercice perso (`saveCustomExo` de la PWA). */
    fun defaultValue(type: ExoType): Int = if (type == ExoType.TIME) 30 else 12

    /** Saisie directe de la valeur : minimum du stepper (5 s en durée) et maximum de `cleanExo`. */
    fun valueRange(type: ExoType): IntRange = stepperMinValue(type)..VALUE.last

    fun stepSets(sets: Int, delta: Int): Int = (sets + delta).coerceIn(SETS)
    fun stepRest(rest: Int, delta: Int): Int = (rest + delta).coerceIn(REST)
    fun stepValue(value: Int, delta: Int, type: ExoType): Int =
        (value + delta).coerceIn(stepperMinValue(type), VALUE.last)
}
