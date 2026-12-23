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
    private val moodsFile = File(appContext.filesDir, "moods.json")
    private val wishlistsFile = File(appContext.filesDir, "wishlists.json")
    private val dailyAnswersFile = File(appContext.filesDir, "daily_answers.json")
    private val secretNotesFile = File(appContext.filesDir, "secret_notes.json")
    private val lettersFile = File(appContext.filesDir, "letters.json")
    private val countdownsFile = File(appContext.filesDir, "countdowns.json")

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
                        val category = o.optString("category", Memory.CATEGORY_LAINNYA)
                        add(Memory(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            date = o.getString("date"),
                            story = o.getString("story"),
                            photoPath = path,
                            createdAt = o.optLong("createdAt"),
                            category = if (category.isBlank()) Memory.CATEGORY_LAINNYA else category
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
                put("category", m.category)
            })
        }
        writeSafely(jsonFile, array.toString(2))
    }

    fun loadMoods(): List<Mood> {
        if (!moodsFile.exists()) return emptyList()
        return try {
            val array = JSONArray(moodsFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(Mood(
                        o.getString("id"),
                        o.getString("date"),
                        o.getString("moodType"),
                        o.optString("note"),
                        o.optLong("timestamp")
                    ))
                }
            }.sortedByDescending { it.timestamp }
        } catch (_: Exception) { emptyList() }
    }

    @Synchronized
    fun saveMoods(moods: List<Mood>) {
        val array = JSONArray()
        moods.forEach { m ->
            array.put(JSONObject().apply {
                put("id", m.id)
                put("date", m.date)
                put("moodType", m.moodType)
                put("note", m.note)
                put("timestamp", m.timestamp)
            })
        }
        writeSafely(moodsFile, array.toString(2))
    }

    fun loadWishlists(): List<Wishlist> {
        if (!wishlistsFile.exists()) return emptyList()
        return try {
            val array = JSONArray(wishlistsFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(Wishlist(
                        o.getString("id"),
                        o.getString("title"),
                        o.getString("description"),
                        o.getString("targetDate"),
                        o.getBoolean("isCompleted"),
                        o.optLong("createdAt")
                    ))
                }
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) { emptyList() }
    }

    @Synchronized
    fun saveWishlists(wishlists: List<Wishlist>) {
        val array = JSONArray()
        wishlists.forEach { w ->
            array.put(JSONObject().apply {
                put("id", w.id)
                put("title", w.title)
                put("description", w.description)
                put("targetDate", w.targetDate)
                put("isCompleted", w.isCompleted)
                put("createdAt", w.createdAt)
            })
        }
        writeSafely(wishlistsFile, array.toString(2))
    }

    fun loadDailyAnswers(): List<DailyAnswer> {
        if (!dailyAnswersFile.exists()) return emptyList()
        return try {
            val array = JSONArray(dailyAnswersFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(DailyAnswer(
                        o.getString("id"),
                        o.getString("question"),
                        o.getString("answer"),
                        o.getString("date"),
                        o.optLong("timestamp")
                    ))
                }
            }.sortedByDescending { it.timestamp }
        } catch (_: Exception) { emptyList() }
    }

    @Synchronized
    fun saveDailyAnswers(answers: List<DailyAnswer>) {
        val array = JSONArray()
        answers.forEach { a ->
            array.put(JSONObject().apply {
                put("id", a.id)
                put("question", a.question)
                put("answer", a.answer)
                put("date", a.date)
                put("timestamp", a.timestamp)
            })
        }
        writeSafely(dailyAnswersFile, array.toString(2))
    }

    fun loadSecretNotes(): List<SecretNote> {
        if (!secretNotesFile.exists()) return emptyList()
        return try {
            val array = JSONArray(secretNotesFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(SecretNote(
                        o.getString("id"),
                        o.getString("title"),
                        o.getString("content"),
                        o.optLong("updatedAt")
                    ))
                }
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) { emptyList() }
    }

    @Synchronized
    fun saveSecretNotes(notes: List<SecretNote>) {
        val array = JSONArray()
        notes.forEach { n ->
            array.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("content", n.content)
                put("updatedAt", n.updatedAt)
            })
        }
        writeSafely(secretNotesFile, array.toString(2))
    }

    fun loadLetters(): List<Letter> {
        if (!lettersFile.exists()) return emptyList()
        return try {
            val array = JSONArray(lettersFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(Letter(
                        o.getString("id"),
                        o.getString("title"),
                        o.getString("content"),
                        o.getString("openDate"),
                        o.getBoolean("isOpened"),
                        o.optLong("createdAt")
                    ))
                }
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) { emptyList() }
    }

    @Synchronized
    fun saveLetters(letters: List<Letter>) {
        val array = JSONArray()
        letters.forEach { l ->
            array.put(JSONObject().apply {
                put("id", l.id)
                put("title", l.title)
                put("content", l.content)
                put("openDate", l.openDate)
                put("isOpened", l.isOpened)
                put("createdAt", l.createdAt)
            })
        }
        writeSafely(lettersFile, array.toString(2))
    }

    fun loadCountdowns(): List<Countdown> {
        if (!countdownsFile.exists()) return emptyList()
        return try {
            val array = JSONArray(countdownsFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(Countdown(
                        o.getString("id"),
                        o.getString("title"),
                        o.getString("targetDate"),
                        o.optLong("targetMillis"),
                        o.optLong("createdAt")
                    ))
                }
            }.sortedBy { it.targetMillis }
        } catch (_: Exception) { emptyList() }
    }

    @Synchronized
    fun saveCountdowns(countdowns: List<Countdown>) {
        val array = JSONArray()
        countdowns.forEach { c ->
            array.put(JSONObject().apply {
                put("id", c.id)
                put("title", c.title)
                put("targetDate", c.targetDate)
                put("targetMillis", c.targetMillis)
                put("createdAt", c.createdAt)
            })
        }
        writeSafely(countdownsFile, array.toString(2))
    }

    private fun writeSafely(file: File, content: String) {
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.writeText(content)
        if (file.exists() && !file.delete()) {
            temp.delete()
            throw IllegalStateException("Tidak dapat mengganti file.")
        }
        if (!temp.renameTo(file)) {
            temp.copyTo(file, overwrite = true)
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
