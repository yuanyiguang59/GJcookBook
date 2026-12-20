package com.example.gjcookbook.data.pack

import com.example.gjcookbook.data.model.Recipe
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object RecipePackCodec {

    fun write(pack: RecipePack, dest: File) {
        dest.parentFile?.mkdirs()
        ZipOutputStream(dest.outputStream().buffered()).use { zip ->
            val jsonRecipes = JSONArray()
            pack.recipes.forEachIndexed { recipeIndex, packed ->
                val imageNames = mutableListOf<String>()
                packed.imageBytes.forEachIndexed { imageIndex, bytes ->
                    val name = "${RecipePack.IMAGE_DIR}${recipeIndex}_$imageIndex.jpg"
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(bytes)
                    zip.closeEntry()
                    imageNames += name
                }
                jsonRecipes.put(recipeToJson(packed.recipe, imageNames))
            }
            val root = JSONObject()
                .put("format", pack.format)
                .put("version", pack.version)
                .put("exportedAt", pack.exportedAt)
                .put("exporter", pack.exporter)
                .put("recipes", jsonRecipes)
            zip.putNextEntry(ZipEntry(RecipePack.JSON_ENTRY))
            zip.write(root.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
    }

    fun read(source: File): RecipePack = source.inputStream().use { read(it) }

    fun read(input: InputStream): RecipePack {
        val images = mutableMapOf<String, ByteArray>()
        var jsonText: String? = null
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val name = sanitizeEntry(entry.name) ?: continue
                val bytes = zip.readBytesCapped()
                if (name == RecipePack.JSON_ENTRY) {
                    jsonText = bytes.toString(Charsets.UTF_8)
                } else if (name.startsWith(RecipePack.IMAGE_DIR) && !entry.isDirectory) {
                    images[name] = bytes
                }
                zip.closeEntry()
            }
        }
        val root = JSONObject(jsonText ?: error("菜谱包缺少 recipes.json"))
        val format = root.optString("format")
        if (format != RecipePack.FORMAT) error("不是 GJ 菜谱包")
        val exporter = root.optString("exporter").trim()
        if (exporter.isEmpty()) error("菜谱包缺少导出账号")
        val array = root.optJSONArray("recipes") ?: JSONArray()
        val recipes = buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val imageNames = obj.optJSONArray("images").toStringList()
                val imageBytes = imageNames.mapNotNull { images[it] }
                add(
                    PackedRecipe(
                        recipe = jsonToRecipe(obj, imageNames),
                        imageBytes = imageBytes,
                    ),
                )
            }
        }
        return RecipePack(
            format = format,
            version = root.optInt("version", 1),
            exportedAt = root.optLong("exportedAt"),
            exporter = exporter,
            recipes = recipes,
        )
    }

    fun recipeToJson(recipe: Recipe, imageNames: List<String>): JSONObject =
        JSONObject()
            .put("id", recipe.id)
            .put("title", recipe.title)
            .put("cookTimeMinutes", recipe.cookTimeMinutes)
            .put("tags", JSONArray(recipe.tags))
            .put("ingredients", JSONArray(recipe.ingredients))
            .put("steps", JSONArray(recipe.steps))
            .put("coverColor", recipe.coverColor)
            .put("createdAt", recipe.createdAt)
            .put("updatedAt", recipe.updatedAt)
            .put("ownerId", recipe.ownerId)
            .put("isUserCreated", recipe.isUserCreated)
            .put("images", JSONArray(imageNames))

    fun jsonToRecipe(obj: JSONObject, imageNames: List<String>): Recipe =
        Recipe(
            id = obj.getString("id"),
            title = obj.getString("title"),
            cookTimeMinutes = obj.optInt("cookTimeMinutes"),
            tags = obj.optJSONArray("tags").toStringList(),
            imageRefs = imageNames,
            ingredients = obj.optJSONArray("ingredients").toStringList(),
            steps = obj.optJSONArray("steps").toStringList(),
            isFavorite = false,
            isUserCreated = obj.optBoolean("isUserCreated", true),
            coverColor = obj.optLong("coverColor", 0xFFD7CCC8),
            createdAt = obj.optLong("createdAt"),
            updatedAt = obj.optLong("updatedAt"),
            ownerId = obj.optString("ownerId"),
        )

    private fun sanitizeEntry(raw: String): String? {
        val name = raw.replace('\\', '/').trimStart('/')
        if (name.isEmpty() || name.contains("..")) return null
        return name
    }

    private fun ZipInputStream.readBytesCapped(maxBytes: Int = 12 * 1024 * 1024): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes) error("菜谱包文件过大")
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (i in 0 until length()) {
                add(optString(i))
            }
        }
    }
}
