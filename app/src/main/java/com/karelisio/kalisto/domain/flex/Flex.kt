package com.karelisio.kalisto.domain.flex

import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.domain.owns
import kotlin.math.max

/** Mouvement d'échauffement (`WARMUP_LIB`) ou étirement (`STRETCH_LIB`) : durée de référence [value] s. */
data class FlexEntry(
    val id: String,
    val name: String,
    val icon: String,
    val cat: String,
    val value: Int,
    val muscles: List<String> = emptyList(),
    val sides: Boolean = false,
    val lunge: Boolean = false,
    val equip: String? = null,
)

/** Nombre de mouvements retenus par mode (`FLEX_PLAN`). */
data class FlexCounts(val raise: Int, val mobilise: Int, val potentiate: Int, val stretches: Int)

/**
 * Ce dont l'échauffement et les étirements automatiques ont besoin, tiré de la bibliothèque :
 * mouvements, `FLEX_PLAN` court / long et `FLEX_REST` (transition entre deux mouvements).
 */
data class FlexCatalog(
    val warmup: List<FlexEntry>,
    val stretches: List<FlexEntry>,
    val short: FlexCounts = FlexCounts(raise = 1, mobilise = 4, potentiate = 0, stretches = 4),
    val long: FlexCounts = FlexCounts(raise = 2, mobilise = 7, potentiate = 2, stretches = 8),
    val warmupRest: Int = 12,
    val stretchRest: Int = 15,
) {
    fun plan(mode: WarmupMode): FlexCounts = if (mode == WarmupMode.LONG) long else short
}

/**
 * Échauffement et étirements automatiques de la version material-design, port fidèle de
 * `getSessionMuscleWeights`, `flexScore`, `pickFlexItems`, `buildWarmupExos`,
 * `buildStretchExos` et `estimateFlexSeconds` (index.html l. 756-866 et 1198-1208).
 *
 * Pur : le hasard est injecté ([random] renvoie un réel dans [0, 1), comme `Math.random`) et
 * consommé dans le même ordre que la PWA, ce qui permet de comparer au code JS à graine fixe.
 */
object Flex {

    /** Poids d'un muscle secondaire (le premier muscle listé d'un exercice est le principal). */
    const val SECONDARY_MUSCLE_WEIGHT = 0.45

    private const val NOISE_MIN = 0.85
    private const val NOISE_SPAN = 0.3

    /**
     * `getSessionMuscleWeights` : séries qui sollicitent chaque muscle, 1 pour le muscle principal,
     * 0,45 pour les secondaires. Ordre d'insertion conservé (même ordre d'addition qu'en JS).
     */
    fun muscleWeights(session: Session, lookup: (String) -> Exercise?): LinkedHashMap<String, Double> {
        val weights = LinkedHashMap<String, Double>()
        session.exos.forEach { e ->
            val muscles = lookup(e.libId)?.muscles.orEmpty()
            val sets = max(1, e.sets)
            muscles.forEachIndexed { idx, m ->
                weights[m] = (weights[m] ?: 0.0) + sets * (if (idx == 0) 1.0 else SECONDARY_MUSCLE_WEIGHT)
            }
        }
        return weights
    }

    /** `flexScore` : somme des poids des muscles de la séance couverts (par préfixe, dans les deux sens). */
    fun score(entry: FlexEntry, weights: Map<String, Double>): Double {
        var score = 0.0
        entry.muscles.forEachIndexed { idx, em ->
            val share = if (idx == 0) 1.0 else SECONDARY_MUSCLE_WEIGHT
            weights.forEach { (m, w) -> if (m.startsWith(em) || em.startsWith(m)) score += w * share }
        }
        return score
    }

    /** `hasEquipment` et `isLungeBlocked`. */
    fun available(entry: FlexEntry, equipment: Equipment, avoidLunges: Boolean): Boolean =
        (entry.equip == null || equipment.owns(entry.equip)) && !(avoidLunges && entry.lunge)

    /**
     * `pickFlexItems` : jusqu'à [count] mouvements, les plus pertinents d'abord (score × aléa
     * 0,85–1,15), puis les autres dans un ordre aléatoire (`shuffled`, Fisher-Yates).
     */
    fun pick(
        pool: List<FlexEntry>,
        weights: Map<String, Double>,
        count: Int,
        equipment: Equipment,
        avoidLunges: Boolean,
        random: () -> Double,
    ): List<FlexEntry> {
        if (count <= 0) return emptyList()
        val available = pool.filter { available(it, equipment, avoidLunges) }
        val scored = available.map { it to score(it, weights) * (NOISE_MIN + NOISE_SPAN * random()) }
        val matched = scored.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }
        val rest = shuffled(available.filter { e -> matched.none { it === e } }, random)
        return (matched + rest).take(count)
    }

    /** `shuffled` de la PWA (mêmes tirages, même ordre). */
    fun <T> shuffled(list: List<T>, random: () -> Double): List<T> {
        val a = list.toMutableList()
        for (i in a.lastIndex downTo 1) {
            val j = kotlin.math.floor(random() * (i + 1)).toInt()
            val t = a[i]
            a[i] = a[j]
            a[j] = t
        }
        return a
    }

    /** `toFlexExo` : une série chronométrée de la durée de référence, repos = transition. */
    fun toSessionExo(entry: FlexEntry, kind: FlexKind, rest: Int) = SessionExo(
        libId = entry.id, name = entry.name, icon = entry.icon, type = ExoType.TIME, sets = 1,
        value = entry.value, rest = rest, sides = entry.sides, meta = kind,
    )

    /** `buildWarmupExos` : élévation cardio, puis mobilité + activation, puis préparation spécifique. */
    fun warmup(
        session: Session,
        catalog: FlexCatalog,
        mode: WarmupMode,
        equipment: Equipment,
        avoidLunges: Boolean,
        lookup: (String) -> Exercise?,
        random: () -> Double,
    ): List<SessionExo> {
        val plan = catalog.plan(mode)
        val weights = muscleWeights(session, lookup)
        val used = session.exos.mapTo(HashSet()) { it.libId }
        fun byCat(cat: String) = catalog.warmup.filter { it.cat == cat && it.id !in used }
        val picked = pick(byCat(RAISE), weights, plan.raise, equipment, avoidLunges, random) +
            pick(byCat(MOBILISE) + byCat(ACTIVATE), weights, plan.mobilise, equipment, avoidLunges, random) +
            pick(byCat(POTENTIATE), weights, plan.potentiate, equipment, avoidLunges, random)
        return picked.map { toSessionExo(it, FlexKind.WARMUP, catalog.warmupRest) }
    }

    /** `buildStretchExos`. */
    fun stretches(
        session: Session,
        catalog: FlexCatalog,
        mode: WarmupMode,
        equipment: Equipment,
        avoidLunges: Boolean,
        lookup: (String) -> Exercise?,
        random: () -> Double,
    ): List<SessionExo> {
        val plan = catalog.plan(mode)
        val weights = muscleWeights(session, lookup)
        val used = session.exos.mapTo(HashSet()) { it.libId }
        return pick(catalog.stretches.filter { it.id !in used }, weights, plan.stretches, equipment, avoidLunges, random)
            .map { toSessionExo(it, FlexKind.STRETCH, catalog.stretchRest) }
    }

    /**
     * Séance jouée (`startSession`) : échauffement + séance + étirements si [Settings.warmup],
     * calculés sur une COPIE ; la séance enregistrée n'est jamais modifiée. Sinon [session] telle quelle.
     */
    fun withFlex(
        session: Session,
        catalog: FlexCatalog,
        settings: Settings,
        equipment: Equipment,
        lookup: (String) -> Exercise?,
        random: () -> Double,
    ): Session {
        if (!settings.warmup || session.exos.isEmpty()) return session
        val main = session.copy(exos = session.exos.toList())
        val warm = warmup(main, catalog, settings.warmupMode, equipment, settings.avoidLunges, lookup, random)
        val cool = stretches(main, catalog, settings.warmupMode, equipment, settings.avoidLunges, lookup, random)
        return session.copy(exos = warm + session.exos + cool)
    }

    private fun avg(list: List<FlexEntry>): Double = if (list.isEmpty()) 0.0 else list.sumOf { it.value.toDouble() } / list.size

    /**
     * `estimateFlexSeconds` : ce que l'échauffement et les étirements ajoutent (nombre prévu par
     * le mode × (durée moyenne de la catégorie + transition)), arrondi comme `Math.round`.
     */
    fun estimateSeconds(catalog: FlexCatalog, warmup: Boolean, mode: WarmupMode): Int {
        if (!warmup) return 0
        val plan = catalog.plan(mode)
        fun byCat(cat: String) = catalog.warmup.filter { it.cat == cat }
        val rest = catalog.warmupRest
        val warm = plan.raise * (avg(byCat(RAISE)) + rest) +
            plan.mobilise * (avg(byCat(MOBILISE) + byCat(ACTIVATE)) + rest) +
            plan.potentiate * (avg(byCat(POTENTIATE)) + rest)
        val stretch = plan.stretches * (avg(catalog.stretches) + catalog.stretchRest)
        return kotlin.math.floor(warm + stretch + 0.5).toInt()
    }

    const val RAISE = "raise"
    const val MOBILISE = "mobilise"
    const val ACTIVATE = "activate"
    const val POTENTIATE = "potentiate"
}
