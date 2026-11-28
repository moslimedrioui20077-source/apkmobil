package com.example.domain

import com.example.ui.strings.AppLanguage

enum class UnitCategory {
    LENGTH,
    WEIGHT,
    TEMPERATURE,
    DATA
}

data class ConversionUnit(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val symbol: String,
    val factorToBase: Double
) {
    fun label(language: AppLanguage): String =
        if (language == AppLanguage.ARABIC) "$labelAr ($symbol)" else "$labelEn ($symbol)"
}

object UnitConverterEngine {

    val lengthUnits = listOf(
        ConversionUnit("m", "متر", "Meter", "m", 1.0),
        ConversionUnit("km", "كيلومتر", "Kilometer", "km", 1000.0),
        ConversionUnit("cm", "سنتيمتر", "Centimeter", "cm", 0.01),
        ConversionUnit("mm", "مليمتر", "Millimeter", "mm", 0.001),
        ConversionUnit("mi", "ميل", "Mile", "mi", 1609.344),
        ConversionUnit("ft", "قدم", "Foot", "ft", 0.3048),
        ConversionUnit("in", "بوصة", "Inch", "in", 0.0254)
    )

    val weightUnits = listOf(
        ConversionUnit("kg", "كيلوجرام", "Kilogram", "kg", 1.0),
        ConversionUnit("g", "جرام", "Gram", "g", 0.001),
        ConversionUnit("mg", "مليجرام", "Milligram", "mg", 0.000001),
        ConversionUnit("lb", "رطل", "Pound", "lb", 0.45359237),
        ConversionUnit("oz", "أونصة", "Ounce", "oz", 0.0283495231)
    )

    val tempUnits = listOf(
        ConversionUnit("c", "مئوية", "Celsius", "°C", 1.0),
        ConversionUnit("f", "فهرنهايت", "Fahrenheit", "°F", 1.0),
        ConversionUnit("k", "كلفن", "Kelvin", "K", 1.0)
    )

    val dataUnits = listOf(
        ConversionUnit("mb", "ميجابايت", "Megabyte", "MB", 1.0),
        ConversionUnit("gb", "جيجابايت", "Gigabyte", "GB", 1024.0),
        ConversionUnit("tb", "تيرابايت", "Terabyte", "TB", 1048576.0),
        ConversionUnit("kb", "كيلوبايت", "Kilobyte", "KB", 1.0 / 1024.0)
    )

    fun unitsFor(category: UnitCategory): List<ConversionUnit> = when (category) {
        UnitCategory.LENGTH -> lengthUnits
        UnitCategory.WEIGHT -> weightUnits
        UnitCategory.TEMPERATURE -> tempUnits
        UnitCategory.DATA -> dataUnits
    }

    fun convert(
        value: Double,
        category: UnitCategory,
        from: ConversionUnit,
        to: ConversionUnit
    ): Double {
        if (from.id == to.id) return value
        return if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "f" -> (value - 32.0) * 5.0 / 9.0
                "k" -> value - 273.15
                else -> value
            }
            when (to.id) {
                "f" -> (celsius * 9.0 / 5.0) + 32.0
                "k" -> celsius + 273.15
                else -> celsius
            }
        } else {
            val inBase = value * from.factorToBase
            inBase / to.factorToBase
        }
    }
}
