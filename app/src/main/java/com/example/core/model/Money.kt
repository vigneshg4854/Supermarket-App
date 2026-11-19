package com.example.core.model

/**
 * Integer-paise Money value type.
 * All prices, subtotals, fees, and totals use integer paise exclusively — never floating point.
 * Business calculations belong only in the repository/server layer; UI only calls [formatRupees].
 */
@JvmInline
value class Money(val paise: Int) : Comparable<Money> {

    val isZero: Boolean get() = paise == 0
    val isPositive: Boolean get() = paise > 0

    override fun compareTo(other: Money): Int = paise.compareTo(other.paise)

    operator fun plus(other: Money): Money = Money(paise + other.paise)
    operator fun minus(other: Money): Money = Money(paise - other.paise)
    operator fun times(multiplier: Int): Money = Money(paise * multiplier)

    /**
     * Single canonical rupee formatter for the entire app.
     * Examples: 4500 -> "₹45", 4550 -> "₹45.50", 0 -> "₹0"
     */
    fun formatRupees(): String {
        val isNegative = paise < 0
        val absPaise = if (isNegative) -paise else paise
        val rupees = absPaise / 100
        val remPaise = absPaise % 100
        val prefix = if (isNegative) "-₹" else "₹"
        return if (remPaise == 0) {
            "$prefix${formatIndianGrouping(rupees)}"
        } else {
            val paiseStr = remPaise.toString().padStart(2, '0')
            "$prefix${formatIndianGrouping(rupees)}.$paiseStr"
        }
    }

    private fun formatIndianGrouping(value: Int): String {
        val str = value.toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        val remaining = str.dropLast(3)
        val grouped = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$grouped,$lastThree"
    }

    companion object {
        val ZERO = Money(0)
        fun fromRupees(rupees: Int): Money = Money(rupees * 100)
    }
}
