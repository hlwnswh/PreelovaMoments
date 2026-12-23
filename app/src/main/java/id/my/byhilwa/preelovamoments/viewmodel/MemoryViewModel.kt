package id.my.byhilwa.preelovamoments.viewmodel

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.my.byhilwa.preelovamoments.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MemoryViewModel(
    application: Application,
    private val prefs: SharedPreferences
) : AndroidViewModel(application) {
    private val storage = MemoryStorage(application)

    private val _memories = MutableStateFlow(storage.load())
    val memories: StateFlow<List<Memory>> = _memories

    private val _moods = MutableStateFlow(storage.loadMoods())
    val moods: StateFlow<List<Mood>> = _moods

    private val _wishlists = MutableStateFlow(storage.loadWishlists())
    val wishlists: StateFlow<List<Wishlist>> = _wishlists

    private val _dailyAnswers = MutableStateFlow(storage.loadDailyAnswers())
    val dailyAnswers: StateFlow<List<DailyAnswer>> = _dailyAnswers

    private val _secretNotes = MutableStateFlow(storage.loadSecretNotes())
    val secretNotes: StateFlow<List<SecretNote>> = _secretNotes

    private val _letters = MutableStateFlow(storage.loadLetters())
    val letters: StateFlow<List<Letter>> = _letters

    private val _countdowns = MutableStateFlow(storage.loadCountdowns())
    val countdowns: StateFlow<List<Countdown>> = _countdowns

    private val _welcomeDone = MutableStateFlow(prefs.getBoolean("welcome_done", false))
    val welcomeDone: StateFlow<Boolean> = _welcomeDone

    private val _pinSet = MutableStateFlow(prefs.contains("secret_pin"))
    val pinSet: StateFlow<Boolean> = _pinSet

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun finishWelcome() {
        prefs.edit().putBoolean("welcome_done", true).apply()
        _welcomeDone.value = true
    }

    fun clearError() { _error.value = null }

    // PIN Management
    fun setPin(pin: String) {
        prefs.edit().putString("secret_pin", pin).apply()
        _pinSet.value = true
        _isUnlocked.value = true
    }

    fun verifyPin(pin: String): Boolean {
        val saved = prefs.getString("secret_pin", "")
        val success = pin == saved
        if (success) _isUnlocked.value = true
        return success
    }

    fun lockNotes() {
        _isUnlocked.value = false
    }

    // Memories
    fun addMemory(title: String, date: String, story: String, photoUri: String?, category: String = Memory.CATEGORY_LAINNYA) {
        if (title.isBlank() || date.isBlank()) {
            _error.value = "Judul dan tanggal wajib diisi."
            return
        }
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val photo = photoUri?.let { storage.copyPhotoFrom(it) }.orEmpty()
                    val item = Memory(
                        UUID.randomUUID().toString(), title.trim(), date.trim(),
                        story.trim(), photo, System.currentTimeMillis(), category.ifBlank { Memory.CATEGORY_LAINNYA }
                    )
                    val updated = listOf(item) + _memories.value
                    storage.saveAll(updated)
                    updated
                }
            }.onSuccess { _memories.value = it }
                .onFailure { _error.value = "Gagal menyimpan kenangan: ${it.message}" }
        }
    }

    fun updateMemory(id: String, title: String, date: String, story: String, photoUri: String?, category: String = Memory.CATEGORY_LAINNYA) {
        if (title.isBlank() || date.isBlank()) {
            _error.value = "Judul dan tanggal wajib diisi."
            return
        }
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val old = _memories.value.firstOrNull { it.id == id }
                        ?: error("Kenangan tidak ditemukan.")
                    val newPhoto = photoUri?.let { storage.copyPhotoFrom(it) } ?: old.photoPath
                    val updated = _memories.value.map {
                        if (it.id == id) old.copy(
                            title = title.trim(), date = date.trim(),
                            story = story.trim(), photoPath = newPhoto,
                            category = category.ifBlank { old.category }
                        ) else it
                    }
                    storage.saveAll(updated)
                    storage.deletePhotoIfUnused(old.photoPath, updated)
                    updated
                }
            }.onSuccess { _memories.value = it }
                .onFailure { _error.value = "Gagal memperbarui kenangan: ${it.message}" }
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val old = _memories.value.firstOrNull { it.id == id }
                    val updated = _memories.value.filterNot { it.id == id }
                    storage.saveAll(updated)
                    old?.let { storage.deletePhotoIfUnused(it.photoPath, updated) }
                    updated
                }
            }.onSuccess { _memories.value = it }
                .onFailure { _error.value = "Gagal menghapus kenangan: ${it.message}" }
        }
    }

    // Moods
    fun addMood(date: String, moodType: String, note: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val item = Mood(UUID.randomUUID().toString(), date, moodType, note, System.currentTimeMillis())
                val updated = listOf(item) + _moods.value
                storage.saveMoods(updated)
                _moods.value = updated
            }
        }
    }

    // Wishlists
    fun addWishlist(title: String, description: String, targetDate: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val item = Wishlist(UUID.randomUUID().toString(), title.trim(), description.trim(), targetDate, false, System.currentTimeMillis())
                val updated = listOf(item) + _wishlists.value
                storage.saveWishlists(updated)
                _wishlists.value = updated
            }
        }
    }

    fun toggleWishlist(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val updated = _wishlists.value.map {
                    if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it
                }
                storage.saveWishlists(updated)
                _wishlists.value = updated
            }
        }
    }

    fun deleteWishlist(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val updated = _wishlists.value.filterNot { it.id == id }
                storage.saveWishlists(updated)
                _wishlists.value = updated
            }
        }
    }

    // Daily Answers
    fun saveDailyAnswer(question: String, answer: String, date: String) {
        if (answer.isBlank()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val item = DailyAnswer(UUID.randomUUID().toString(), question, answer.trim(), date, System.currentTimeMillis())
                val updated = listOf(item) + _dailyAnswers.value
                storage.saveDailyAnswers(updated)
                _dailyAnswers.value = updated
            }
        }
    }

    // Secret Notes
    fun saveSecretNote(id: String?, title: String, content: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val notes = _secretNotes.value
                val updated = if (id == null) {
                    listOf(SecretNote(UUID.randomUUID().toString(), title.trim(), content.trim(), System.currentTimeMillis())) + notes
                } else {
                    notes.map { if (it.id == id) it.copy(title = title.trim(), content = content.trim(), updatedAt = System.currentTimeMillis()) else it }
                }
                storage.saveSecretNotes(updated)
                _secretNotes.value = updated
            }
        }
    }

    fun deleteSecretNote(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val updated = _secretNotes.value.filterNot { it.id == id }
                storage.saveSecretNotes(updated)
                _secretNotes.value = updated
            }
        }
    }

    // Letters
    fun saveLetter(title: String, content: String, openDate: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val item = Letter(UUID.randomUUID().toString(), title.trim(), content.trim(), openDate, false, System.currentTimeMillis())
                val updated = listOf(item) + _letters.value
                storage.saveLetters(updated)
                _letters.value = updated
            }
        }
    }

    fun deleteLetter(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val updated = _letters.value.filterNot { it.id == id }
                storage.saveLetters(updated)
                _letters.value = updated
            }
        }
    }

    // Countdowns
    fun addCountdown(title: String, targetDate: String, targetMillis: Long) {
        if (title.isBlank()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val item = Countdown(UUID.randomUUID().toString(), title.trim(), targetDate, targetMillis, System.currentTimeMillis())
                val updated = (_countdowns.value + item).sortedBy { it.targetMillis }
                storage.saveCountdowns(updated)
                _countdowns.value = updated
            }
        }
    }

    fun deleteCountdown(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val updated = _countdowns.value.filterNot { it.id == id }
                storage.saveCountdowns(updated)
                _countdowns.value = updated
            }
        }
    }

    companion object {
        fun factory(app: Application, prefs: SharedPreferences) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MemoryViewModel(app, prefs) as T
                }
            }
    }
}
