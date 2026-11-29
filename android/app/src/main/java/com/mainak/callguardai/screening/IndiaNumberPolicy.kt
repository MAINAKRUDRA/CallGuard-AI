package com.mainak.callguardai.screening

/**
 * India-specific guard for number series called out in the product/regulatory
 * blueprint. These prefixes are NOT spam verdicts. They must never be globally
 * tagged, filtered, or blocked by an automatic reputation rule.
 *
 * A user may still create an explicit, device-local rule for an individual
 * number where permitted. This guard only prevents the app from inventing a
 * spam label from the series itself.
 */
object IndiaNumberPolicy {
    private val designatedPrefixes = listOf("140", "1600", "1601")

    fun isDesignatedSeries(e164Number: String?, region: String): Boolean {
        if (!region.equals("IN", ignoreCase = true)) return false
        val number = e164Number ?: return false
        if (!number.startsWith("+91")) return false
        val nationalNumber = number.removePrefix("+91")
        return designatedPrefixes.any(nationalNumber::startsWith)
    }
}
