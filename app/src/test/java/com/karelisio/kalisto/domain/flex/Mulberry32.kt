package com.karelisio.kalisto.domain.flex

/**
 * mulberry32 : générateur 32 bits déterministe, identique à celui de `tools/gen_flex_golden.mjs`
 * (`Math.imul`, décalages non signés) ; renvoie un réel dans [0, 1) comme `Math.random`.
 */
class Mulberry32(seed: Int) : () -> Double {
    private var a = seed

    override fun invoke(): Double {
        a += 0x6D2B79F5
        var t = (a xor (a ushr 15)) * (1 or a)
        t = (t + (t xor (t ushr 7)) * (61 or t)) xor t
        return ((t xor (t ushr 14)).toLong() and 0xFFFFFFFFL) / 4294967296.0
    }
}
