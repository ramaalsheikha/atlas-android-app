package com.atlas.app.domain.model

enum class Governorate(val displayName: String) {
    AMMAN("Amman"),
    IRBID("Irbid"),
    ZARQA("Zarqa"),
    BALQA("Balqa"),
    MADABA("Madaba"),
    KARAK("Karak"),
    TAFILAH("Tafilah"),
    MAAN("Ma'an"),
    AQABA("Aqaba"),
    JERASH("Jerash"),
    AJLOUN("Ajloun"),
    MAFRAQ("Mafraq");

    val apiValue: Int get() = ordinal + 1
}
