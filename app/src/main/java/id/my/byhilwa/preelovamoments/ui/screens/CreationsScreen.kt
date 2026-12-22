package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.my.byhilwa.preelovamoments.data.Memory
import id.my.byhilwa.preelovamoments.ui.theme.*

@Composable
fun CreationsScreen(memories: List<Memory>, onOpen: (String) -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    var jarResult by remember { mutableStateOf<Memory?>(null) }
    var showJarDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(CloudCream)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("Memory Creations", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
        Text("Jar of memories, wall of polaroids & more ♡", fontSize = 14.sp, color = MutedBrown)
        Spacer(Modifier.height(16.dp))

        // Tabs
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                label = { Text("Memory Jar") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SunsetPink, selectedLabelColor = White)
            )
            FilterChip(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                label = { Text("Memory Wall") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SunsetPink, selectedLabelColor = White)
            )
            FilterChip(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                label = { Text("Photo Collage") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SunsetPink, selectedLabelColor = White)
            )
        }

        Spacer(Modifier.height(16.dp))

        when (selectedTab) {
            0 -> {
                Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(40.dp))
                            .background(Brush.verticalGradient(listOf(SunsetPink, SoftPeach, LavenderSky)))
                            .clickable {
                                if (memories.isNotEmpty()) {
                                    jarResult = memories.random()
                                    showJarDialog = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🏺", fontSize = 64.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("Tap to pick a memory", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("from your Memory Jar ♡", color = White.copy(alpha = 0.9f), fontSize = 12.sp)
                        }
                    }
                }
            }
            1 -> {
                if (memories.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No memories to show on wall yet. ♡", color = MutedBrown)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(memories, key = { it.id }) { memory ->
                            Card(
                                onClick = { onOpen(memory.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(3.dp)
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    if (memory.photoPath.isNotBlank()) {
                                        AsyncImage(
                                            model = memory.photoPath,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(8.dp))
                                        )
                                    } else {
                                        Box(
                                            Modifier.fillMaxWidth().height(130.dp).background(SoftPink, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("♡", fontSize = 32.sp, color = SunsetPink)
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(memory.title, fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 13.sp, maxLines = 1)
                                    Text(memory.date, color = SunsetPink, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("📷", fontSize = 52.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Photo Collage & Scrapbook", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 18.sp)
                    Text("Combine your favorite photos into beautiful layouts.", color = MutedBrown, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }

    if (showJarDialog && jarResult != null) {
        AlertDialog(
            onDismissRequest = { showJarDialog = false },
            title = { Text(jarResult!!.title, color = SunsetBrown, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(jarResult!!.date, color = SunsetPink, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(jarResult!!.story.ifBlank { "A beautiful memory unlocked from your jar. ♡" }, color = SunsetBrown)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val id = jarResult!!.id
                    showJarDialog = false
                    onOpen(id)
                }) { Text("View Memory", color = SunsetPink) }
            },
            dismissButton = {
                TextButton(onClick = { showJarDialog = false }) { Text("Close") }
            }
        )
    }
}
