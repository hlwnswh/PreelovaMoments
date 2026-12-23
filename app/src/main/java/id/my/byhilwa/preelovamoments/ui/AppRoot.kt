package id.my.byhilwa.preelovamoments.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import id.my.byhilwa.preelovamoments.ui.screens.*
import id.my.byhilwa.preelovamoments.ui.theme.*
import id.my.byhilwa.preelovamoments.viewmodel.MemoryViewModel

private enum class Page { HOME, ADD, DETAIL, EDIT, SURPRISE_BOX, RANDOM_QUESTION }
private enum class Tab { BERANDA, ARSIP, WISHLIST, RAPOR }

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
    var currentTab by remember { mutableStateOf(Tab.BERANDA) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    if (!welcomeDone) {
        WelcomeScreen(onGetStarted = viewModel::finishWelcome)
        return
    }

    Scaffold(
        bottomBar = {
            if (page == Page.HOME) {
                NavigationBar(
                    containerColor = White,
                    contentColor = SunsetBrown
                ) {
                    NavigationBarItem(
                        selected = currentTab == Tab.BERANDA,
                        onClick = { currentTab = Tab.BERANDA },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                        label = { Text("Beranda") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SunsetPink,
                            selectedTextColor = SunsetBrown,
                            unselectedIconColor = MutedBrown,
                            unselectedTextColor = MutedBrown,
                            indicatorColor = SoftPink
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == Tab.ARSIP,
                        onClick = { currentTab = Tab.ARSIP },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Arsip") },
                        label = { Text("Arsip") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SunsetPink,
                            selectedTextColor = SunsetBrown,
                            unselectedIconColor = MutedBrown,
                            unselectedTextColor = MutedBrown,
                            indicatorColor = SoftPink
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == Tab.WISHLIST,
                        onClick = { currentTab = Tab.WISHLIST },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Wishlist") },
                        label = { Text("Wishlist") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SunsetPink,
                            selectedTextColor = SunsetBrown,
                            unselectedIconColor = MutedBrown,
                            unselectedTextColor = MutedBrown,
                            indicatorColor = SoftPink
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == Tab.RAPOR,
                        onClick = { currentTab = Tab.RAPOR },
                        icon = { Icon(Icons.Default.Assessment, contentDescription = "Rapor Moments") },
                        label = { Text("Rapor") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SunsetPink,
                            selectedTextColor = SunsetBrown,
                            unselectedIconColor = MutedBrown,
                            unselectedTextColor = MutedBrown,
                            indicatorColor = SoftPink
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            when (page) {
                Page.HOME -> {
                    when (currentTab) {
                        Tab.BERANDA -> HomeScreen(
                            memories = memories,
                            onAdd = { page = Page.ADD },
                            onOpen = {
                                selectedId = it
                                page = Page.DETAIL
                            },
                            onOpenSurpriseBox = { page = Page.SURPRISE_BOX },
                            onOpenRandomQuestion = { page = Page.RANDOM_QUESTION }
                        )
                        Tab.ARSIP -> ArchiveScreen(memories, onOpen = {
                            selectedId = it
                            page = Page.DETAIL
                        })
                        Tab.WISHLIST -> WishlistScreen(viewModel)
                        Tab.RAPOR -> RaporMomentsScreen(memories)
                    }
                }
                Page.ADD -> MemoryEditorScreen(
                    existing = null,
                    onSave = { title, date, story, photo, category ->
                        viewModel.addMemory(title, date, story, photo, category)
                        page = Page.HOME
                    },
                    onCancel = { page = Page.HOME }
                )
                Page.DETAIL -> {
                    val sel = memories.firstOrNull { it.id == selectedId }
                    if (sel != null) {
                        MemoryDetailScreen(
                            sel,
                            onBack = { page = Page.HOME },
                            onEdit = { page = Page.EDIT },
                            onDelete = { showDelete = true }
                        )
                    } else {
                        page = Page.HOME
                    }
                }
                Page.EDIT -> {
                    val sel = memories.firstOrNull { it.id == selectedId }
                    if (sel != null) {
                        MemoryEditorScreen(
                            existing = sel,
                            onSave = { title, date, story, photo, category ->
                                viewModel.updateMemory(sel.id, title, date, story, photo, category)
                                page = Page.DETAIL
                            },
                            onCancel = { page = Page.DETAIL }
                        )
                    } else {
                        page = Page.HOME
                    }
                }
                Page.SURPRISE_BOX -> SurpriseBoxScreen(
                    memories = memories,
                    onBack = { page = Page.HOME },
                    onAddMemory = { page = Page.ADD },
                    onOpenDetail = {
                        selectedId = it
                        page = Page.DETAIL
                    }
                )
                Page.RANDOM_QUESTION -> RandomQuestionBoxScreen(
                    viewModel = viewModel,
                    onBack = { page = Page.HOME }
                )
            }
        }
    }

    if (showDelete && selectedId != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete this memory?") },
            text = { Text("This memory and its saved photo will be deleted if no longer used.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMemory(selectedId!!)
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
