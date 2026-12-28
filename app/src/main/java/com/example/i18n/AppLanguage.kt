package com.example.i18n

enum class AppLanguage(val code: String, val nativeLabel: String, val shortLabel: String) {
    ENGLISH("en", "English", "EN"),
    HINDI("hi", "हिंदी", "हिं"),
    MARATHI("mr", "मराठी", "मरा"),
    ;

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
