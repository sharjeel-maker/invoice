package com.invoicechat.app.util

import kotlin.math.roundToLong

object NumberToWords {

    private val units = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    )

    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    fun convert(amount: Double, currencyCode: String = "AED"): String {
        if (amount == 0.0) return "$currencyCode Zero Only"

        val wholePart = amount.toLong()
        val centsPart = ((amount - wholePart) * 100).roundToLong()

        val wholeWords = convertNumber(wholePart)
        val centsWords = if (centsPart > 0) convertNumber(centsPart) else ""

        val result = StringBuilder()
        result.append(currencyCode).append(" ").append(wholeWords)

        if (centsPart > 0) {
            result.append(" and ").append(centsWords).append(" Fils")
        }

        result.append(" Only")
        return result.toString().trim()
    }

    private fun convertNumber(number: Long): String {
        if (number == 0L) return "Zero"
        if (number < 0) return "Minus " + convertNumber(-number)

        if (number < 20) {
            return units[number.toInt()]
        }

        if (number < 100) {
            val ten = tens[(number / 10).toInt()]
            val unit = units[(number % 10).toInt()]
            return if (unit.isNotEmpty()) "$ten $unit" else ten
        }

        if (number < 1000) {
            val hundred = units[(number / 100).toInt()] + " Hundred"
            val remainder = number % 100
            return if (remainder > 0) "$hundred " + convertNumber(remainder) else hundred
        }

        if (number < 1000000) {
            val thousand = convertNumber(number / 1000) + " Thousand"
            val remainder = number % 1000
            return if (remainder > 0) "$thousand " + convertNumber(remainder) else thousand
        }

        if (number < 1000000000) {
            val million = convertNumber(number / 1000000) + " Million"
            val remainder = number % 1000000
            return if (remainder > 0) "$million " + convertNumber(remainder) else million
        }

        return number.toString()
    }
}
