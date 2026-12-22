package id.my.byhilwa.preelovamoments.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import id.my.byhilwa.preelovamoments.ui.screens.*
import id.my.byhilwa.preelovamoments.viewmodel.MemoryViewModel

private enum class Page { HOME, ADD, DETAIL, EDIT }

@Composable
fun AppRoot(viewModel: MemoryViewModel) {
    val memories by viewModel.memories.collectAsState()
    val welcomeDone by viewModel.welcomeDone.collectAsState()
    val error by viewModel.error.collectAsState()
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1400)
        showSplash = false
    }
    if (showSplash) {
        SplashScreen()
        return
    }

    var page by remember { mutableStateOf(Page.HOME) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    if (!welcomeDone) {
        WelcomeScreen(onGetStarted = viewModel::finishWelcome)
        return
    }

    val selected = memories.firstOrNull { it.id == selectedId }

    when (page) {
        Page.HOME -> HomeScreen(memories, onAdd = { page = Page.ADD }, onOpen = {
            selectedId = it
            page = Page.DETAIL
        })
        Page.ADD -> MemoryEditorScreen(
            existing = null,
            onSave = { title, date, story, photo ->
                viewModel.addMemory(title, date, story, photo)
                page = Page.HOME
            },
            onCancel = { page = Page.HOME }
        )
        Page.DETAIL -> if (selected != null) MemoryDetailScreen(
            selected,
            onBack = { page = Page.HOME },
            onEdit = { page = Page.EDIT },
            onDelete = { showDelete = true }
        ) else page = Page.HOME
        Page.EDIT -> if (selected != null) MemoryEditorScreen(
            existing = selected,
            onSave = { title, date, story, photo ->
                viewModel.updateMemory(selected.id, title, date, story, photo)
                page = Page.DETAIL
            },
            onCancel = { page = Page.DETAIL }
        ) else page = Page.HOME
    }

    if (showDelete && selected != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete this memory?") },
            text = { Text("This memory and its saved photo will be deleted if no longer used.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMemory(selected.id)
                    showDelete = false
                    selectedId = null
                    page = Page.HOME
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Cancel") }
            }
        )
    }

    if (error != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { Text("Something went wrong") },
            text = { Text(error.orEmpty()) },
            confirmButton = { TextButton(onClick = viewModel::clearError) { Text("OK") } }
        )
    }
}
