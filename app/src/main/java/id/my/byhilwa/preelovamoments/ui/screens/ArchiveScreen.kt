package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.my.byhilwa.preelovamoments.data.Memory
import id.my.byhilwa.preelovamoments.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

fun matchesDate(memoryDate: String, targetDate: LocalDate): Boolean {
    val dayStr = targetDate.dayOfMonth.toString()
    val yearStr = targetDate.year.toString()
    val mLower = memoryDate.lowercase()
    
    val hasDay = mLower.contains(Regex("\\b$dayStr\\b"))
    val hasYear = mLower.contains(yearStr)
    
    val monthFullEn = targetDate.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH).lowercase()
    val monthFullId = targetDate.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.forLanguageTag("id")).lowercase()
    val monthShortEn = targetDate.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH).lowercase()
    val monthNum = targetDate.monthValue.toString()
    
    val hasMonth = mLower.contains(monthFullEn) || mLower.contains(monthFullId) || mLower.contains(monthShortEn) || mLower.contains(Regex("\\b$monthNum\\b"))
    
    return hasDay && hasYear && hasMonth
}

@Composable
fun ArchiveScreen(memories: List<Memory>, onOpen: (String) -> Unit) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDateMemories by remember { mutableStateOf<List<Memory>?>(null) }
    var selectedDateTitle by remember { mutableStateOf("") }

    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfWeek = (currentMonth.atDay(1).dayOfWeek.value - 1 + 7) % 7

    Column(
        Modifier
            .fillMaxSize()
            .background(CloudCream)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("Memory Archive", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
        Text("Your calendar of cherished moments ♡", fontSize = 14.sp, color = MutedBrown)
        Spacer(Modifier.height(20.dp))

        // Calendar Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                // Month Header
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                        Text("← Prev", color = SunsetPink, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                        fontWeight = FontWeight.Bold,
                        color = SunsetBrown,
                        fontSize = 17.sp
                    )
                    TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                        Text("Next →", color = SunsetPink, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(12.dp))

                // Day headers (Monday to Sunday)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                        Text(day, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MutedBrown)
                    }
                }
                Spacer(Modifier.height(12.dp))

                // Calendar Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(firstDayOfWeek) {
                        Spacer(Modifier.size(42.dp))
                    }
                    items(daysInMonth) { dayIndex ->
                        val day = dayIndex + 1
                        val dateObj = currentMonth.atDay(day)
                        val formattedDate = dateObj.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault()))
                        
                        val matchingMemories = memories.filter { m ->
                            matchesDate(m.date, dateObj)
                        }
                        val firstPhoto = matchingMemories.firstOrNull { it.photoPath.isNotBlank() }?.photoPath

                        if (matchingMemories.isNotEmpty() && !firstPhoto.isNullOrBlank()) {
                            // Full circle photo with date number in exact center
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        selectedDateMemories = matchingMemories
                                        selectedDateTitle = formattedDate
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = firstPhoto,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                // Subtle dark overlay for text readability
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.3f))
                                )
                                Text(
                                    text = "$day",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else if (matchingMemories.isNotEmpty()) {
                            // Memory exists but no photo: solid pink circle with white text
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(SunsetPink)
                                    .clickable {
                                        selectedDateMemories = matchingMemories
                                        selectedDateTitle = formattedDate
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$day",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            // No memory: regular date number only, no background/circle
                            Box(
                                modifier = Modifier.size(42.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$day",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = SunsetBrown,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog when tapping a date with memories
    if (selectedDateMemories != null) {
        AlertDialog(
            onDismissRequest = { selectedDateMemories = null },
            title = { Text(selectedDateTitle, color = SunsetBrown, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    selectedDateMemories!!.forEach { memory ->
                        Card(
                            onClick = {
                                val id = memory.id
                                selectedDateMemories = null
                                onOpen(id)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CloudCream)
                        ) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (memory.photoPath.isNotBlank()) {
                                    AsyncImage(
                                        model = memory.photoPath,
                                        contentDescription = null,
                                        modifier = Modifier.size(45.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(memory.title, fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 14.sp)
                                    Text(memory.story.ifBlank { "View memory details..." }, color = MutedBrown, fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDateMemories = null }) {
                    Text("Close", color = SunsetPink, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
