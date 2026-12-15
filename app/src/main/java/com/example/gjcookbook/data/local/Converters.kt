package com.example.gjcookbook.data.local

import androidx.room.TypeConverter
import org.json.JSONArray

class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        val array = JSONArray()
        value.orEmpty().forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        val array = JSONArray(value)
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                add(array.optString(i))
            }
        }
    }
}
