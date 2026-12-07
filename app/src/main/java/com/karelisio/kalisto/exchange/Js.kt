package com.karelisio.kalisto.exchange

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.floor

/**
 * Sémantique JavaScript nécessaire pour reproduire à l'identique la validation de la PWA :
 * `String.prototype.trim`, `Number(string)`, `String(number)` et `Math.round`.
 * Les chaînes Kotlin sont en UTF-16 comme en JS : longueurs et découpes coïncident.
 */
internal object Js {

    /** Espaces retirés par `String.prototype.trim` (WhiteSpace + LineTerminator d'ECMAScript). */
    private fun isJsWhitespace(c: Char): Boolean = when (c.code) {
        0x09, 0x0B, 0x0C, 0x20, 0xA0, 0xFEFF, // WhiteSpace
        0x0A, 0x0D, 0x2028, 0x2029, // LineTerminator
        0x1680, 0x202F, 0x205F, 0x3000, // catégorie Zs
        in 0x2000..0x200A, -> true // catégorie Zs
        else -> false
    }

    fun trim(s: String): String {
        var start = 0
        var end = s.length
        while (start < end && isJsWhitespace(s[start])) start++
        while (end > start && isJsWhitespace(s[end - 1])) end--
        return s.substring(start, end)
    }

    /**
     * `parseInt(s)` sans base : espaces de tête ignorés, signe, préfixe `0x` (base 16), puis
     * chiffres jusqu'au premier caractère invalide. NaN s'il n'y a aucun chiffre.
     */
    fun parseInt(s: String): Double {
        var t = trim(s)
        var sign = 1.0
        if (t.startsWith("-") || t.startsWith("+")) {
            if (t[0] == '-') sign = -1.0
            t = t.substring(1)
        }
        var radix = 10
        if (t.length >= 2 && t[0] == '0' && (t[1] == 'x' || t[1] == 'X')) {
            radix = 16
            t = t.substring(2)
        }
        val digits = t.takeWhile { Character.digit(it, radix) >= 0 && it.code < 128 }
        if (digits.isEmpty()) return Double.NaN
        return sign * BigInteger(digits, radix).toDouble()
    }

    /** `s.slice(0, max)` : découpe en unités UTF-16, comme JS. */
    fun slice(s: String, max: Int): String = if (s.length > max) s.substring(0, max) else s

    private val DECIMAL = Regex("""[+-]?(?:Infinity|(?:[0-9]+\.?[0-9]*|\.[0-9]+)(?:[eE][+-]?[0-9]+)?)""")
    private val HEX = Regex("""0[xX][0-9a-fA-F]+""")
    private val OCTAL = Regex("""0[oO][0-7]+""")
    private val BINARY = Regex("""0[bB][01]+""")

    /** `Number(s)` (StringToNumber d'ECMAScript), NaN si la chaîne n'est pas un nombre. */
    fun stringToNumber(s: String): Double {
        val t = trim(s)
        return when {
            t.isEmpty() -> 0.0
            DECIMAL.matches(t) -> when {
                t.endsWith("Infinity") -> if (t.startsWith("-")) Double.NEGATIVE_INFINITY else Double.POSITIVE_INFINITY
                else -> t.toDouble() // arrondi correct au double le plus proche, comme JS
            }
            HEX.matches(t) -> BigInteger(t.substring(2), 16).toDouble()
            OCTAL.matches(t) -> BigInteger(t.substring(2), 8).toDouble()
            BINARY.matches(t) -> BigInteger(t.substring(2), 2).toDouble()
            else -> Double.NaN
        }
    }

    /** `Math.round` : entier le plus proche, les demis vers +∞ (2.5 → 3, -2.5 → -2). */
    fun round(x: Double): Double {
        if (!x.isFinite()) return x
        val f = floor(x)
        return if (x - f >= 0.5) f + 1 else f
    }

    /** `String(number)` (Number::toString d'ECMAScript) : 12 → "12", 1.5 → "1.5", 1e21 → "1e+21". */
    fun numberToString(d: Double): String {
        if (d.isNaN()) return "NaN"
        if (d == 0.0) return "0" // +0 et -0
        if (d.isInfinite()) return if (d > 0) "Infinity" else "-Infinity"
        if (d < 0) return "-" + numberToString(-d)
        val (digits, n) = shortestDigits(d)
        val k = digits.length
        return when {
            n in k..21 -> digits + "0".repeat(n - k)
            n in 1..21 -> digits.substring(0, n) + "." + digits.substring(n)
            n in -5..0 -> "0." + "0".repeat(-n) + digits
            else -> {
                val e = n - 1
                val mantissa = if (k == 1) digits else digits[0] + "." + digits.substring(1)
                mantissa + "e" + (if (e >= 0) "+" else "-") + abs(e)
            }
        }
    }

    /**
     * Plus courte suite de chiffres s (et exposant n, valeur = 0.s × 10^n) qui redonne
     * exactement [d] ; à longueur égale, la plus proche de [d]. Indépendant de
     * `Double.toString` (dont l'algorithme varie selon la JVM / ART).
     */
    private fun shortestDigits(d: Double): Pair<String, Int> {
        val exact = BigDecimal(d)
        for (p in 1..17) {
            val r = exact.round(MathContext(p, RoundingMode.HALF_EVEN))
            val ulp = r.ulp()
            val best = listOf(r, r.subtract(ulp), r.add(ulp))
                .filter { it.signum() > 0 && it.toDouble() == d }
                .minByOrNull { it.subtract(exact).abs() }
            if (best != null) {
                val stripped = best.stripTrailingZeros()
                val digits = stripped.unscaledValue().toString()
                return digits to (digits.length - stripped.scale())
            }
        }
        error("impossible : 17 chiffres suffisent toujours")
    }
}
