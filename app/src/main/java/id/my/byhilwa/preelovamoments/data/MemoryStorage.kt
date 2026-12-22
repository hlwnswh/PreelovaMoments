package id.my.byhilwa.preelovamoments.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MemoryStorage(context: Context) {
    private val appContext = context.applicationContext
    private val jsonFile = File(appContext.filesDir, "memories.json")
    private val photoDir = File(appContext.filesDir, "memory_photos").apply { mkdirs() }

    fun load(): List<Memory> {
        if (!jsonFile.exists()) return emptyList()
        return try {
            val array = JSONArray(jsonFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    val path = o.optString("photoPath")
                    if (path.isBlank() || File(path).exists()) {
                        add(Memory(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            date = o.getString("date"),
                            story = o.getString("story"),
                            photoPath = path,
                            createdAt = o.optLong("createdAt")
                        ))
                    }
                }
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveAll(memories: List<Memory>) {
        val array = JSONArray()
        memories.forEach { m ->
            array.put(JSONObject().apply {
                put("id", m.id)
                put("title", m.title)
                put("date", m.date)
                put("story", m.story)
                put("photoPath", m.photoPath)
                put("createdAt", m.createdAt)
            })
        }
        val temp = File(appContext.filesDir, "memories.json.tmp")
        temp.writeText(array.toString(2))
        if (jsonFile.exists() && !jsonFile.delete()) {
            temp.delete()
            throw IllegalStateException("Tidak dapat mengganti file kenangan.")
        }
        if (!temp.renameTo(jsonFile)) {
            temp.copyTo(jsonFile, overwrite = true)
            temp.delete()
        }
    }

    fun copyPhotoFrom(uriString: String): String {
        val uri = android.net.Uri.parse(uriString)
        val name = "memory_${UUID.randomUUID()}.jpg"
        val destination = File(photoDir, name)
        appContext.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Foto tidak dapat dibuka." }
            FileOutputStream(destination).use { output -> input.copyTo(output) }
        }
        return destination.absolutePath
    }

    fun deletePhotoIfUnused(path: String, memories: List<Memory>) {
        if (path.isBlank() || memories.any { it.photoPath == path }) return
        runCatching { File(path).delete() }
    }
}
