package com.expensemanager.domain

@JvmInline
value class Money(val minor: Long) {
    operator fun plus(o: Money) = Money(minor + o.minor)
    operator fun minus(o: Money) = Money(minor - o.minor)
    operator fun times(f: Double) = Money(Math.round(minor * f))
    operator fun unaryMinus() = Money(-minor)
    fun isNegative() = minor < 0
    fun format(symbol: String = "₹", hidden: Boolean = false): String {
        if (hidden) return "••••••"
        val neg = minor < 0
        val abs = Math.abs(minor)
        val whole = abs / 100
        val frac = abs % 100
        val grouped = whole.toString()
            .reversed().chunked(3).joinToString(",").reversed()
        return "${if (neg) "-" else ""}$symbol$grouped.${frac.toString().padStart(2, '0')}"
    }
    companion object {
        val ZERO = Money(0)
        fun ofMajor(v: Double) = Money(Math.round(v * 100))
        fun parse(s: String): Money? {
            val cleaned = s.replace(",", "").trim()
            if (cleaned.isEmpty()) return null
            val d = cleaned.toDoubleOrNull() ?: return null
            return ofMajor(d)
        }
    }
}