package com.example.gjcookbook.data.model

object TagCatalog {
    fun allAvailable(customTags: List<String>): List<String> {
        val customs = customTags.filter { it.isNotBlank() && it !in PresetTags.ALL }
        return PresetTags.ALL + customs.distinct()
    }

    fun orderSelected(selected: Set<String>, customTags: List<String>): List<String> {
        val available = allAvailable(customTags)
        return available.filter { it in selected } +
            selected.filter { it !in available }.sorted()
    }

    fun isPreset(name: String): Boolean = name in PresetTags.ALL
}
