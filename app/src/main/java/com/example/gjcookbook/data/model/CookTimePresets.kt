package com.example.gjcookbook.data.model

object CookTimePresets {
    /** Minutes; last value means 120+ minutes. */
    val ALL: List<Int> = listOf(10, 15, 20, 30, 45, 60, 90, 120)

    fun label(minutes: Int): String =
        if (minutes >= 120) "120+ 分钟" else "$minutes 分钟"
}
