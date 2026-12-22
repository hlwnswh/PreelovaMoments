package id.my.byhilwa.preelovamoments.viewmodel

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.my.byhilwa.preelovamoments.data.Memory
import id.my.byhilwa.preelovamoments.data.MemoryStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MemoryViewModel(
    application: Application,
    private val prefs: SharedPreferences
) : AndroidViewModel(application) {
    private val storage = MemoryStorage(application)
    private val _memories = kotlinx.coroutines.flow.MutableStateFlow(storage.load())
    val memories = _memories

    private val _welcomeDone = kotlinx.coroutines.flow.MutableStateFlow(
        prefs.getBoolean("welcome_done", false)
    )
    val welcomeDone = _welcomeDone

    private val _error = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val error = _error

    fun finishWelcome() {
        prefs.edit().putBoolean("welcome_done", true).apply()
        _welcomeDone.value = true
    }

    fun clearError() { _error.value = null }

    fun addMemory(title: String, date: String, story: String, photoUri: String?) {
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
                        story.trim(), photo, System.currentTimeMillis()
                    )
                    val updated = listOf(item) + _memories.value
                    storage.saveAll(updated)
                    updated
                }
            }.onSuccess { _memories.value = it }
                .onFailure { _error.value = "Gagal menyimpan kenangan: ${it.message}" }
        }
    }

    fun updateMemory(id: String, title: String, date: String, story: String, photoUri: String?) {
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
                            story = story.trim(), photoPath = newPhoto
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
