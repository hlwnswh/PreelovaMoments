package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.byhilwa.preelovamoments.data.Wishlist
import id.my.byhilwa.preelovamoments.ui.theme.*
import id.my.byhilwa.preelovamoments.viewmodel.MemoryViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DailyLifeScreen(viewModel: MemoryViewModel) {
    val wishlists by viewModel.wishlists.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Daily Q&A, 1: Wishlist, 2: Moods

    var newWishTitle by remember { mutableStateOf("") }
    var newWishDesc by remember { mutableStateOf("") }

    var dailyAnswerText by remember { mutableStateOf("") }
    val todayQuestion = "What made you smile today? ♡"
    val todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault()))

    Column(
        Modifier
            .fillMaxSize()
            .background(CloudCream)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("Daily Life & Journal", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
        Text("Reflections, moods & personal wishlist ♡", fontSize = 14.sp, color = MutedBrown)
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                label = { Text("Daily Q&A") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SunsetPink, selectedLabelColor = White)
            )
            FilterChip(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                label = { Text("Wishlist") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SunsetPink, selectedLabelColor = White)
            )
            FilterChip(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                label = { Text("Moods") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SunsetPink, selectedLabelColor = White)
            )
        }

        Spacer(Modifier.height(16.dp))

        when (selectedTab) {
            0 -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Daily Reflection • $todayDate", color = SunsetPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(todayQuestion, fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 17.sp)
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = dailyAnswerText,
                            onValueChange = { dailyAnswerText = it },
                            placeholder = { Text("Write your thoughts here...", color = MutedBrown) },
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SunsetPink, unfocusedBorderColor = SoftPeach)
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                viewModel.saveDailyAnswer(todayQuestion, dailyAnswerText, todayDate)
                                dailyAnswerText = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetPink),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Save Answer", color = White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            1 -> {
                Column(Modifier.fillMaxWidth().weight(1f)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Add Wishlist Goal", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 15.sp)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newWishTitle,
                                onValueChange = { newWishTitle = it },
                                placeholder = { Text("Goal title...") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    viewModel.addWishlist(newWishTitle, newWishDesc, todayDate)
                                    newWishTitle = ""
                                    newWishDesc = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = SunsetPink),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Add Wishlist", color = White)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("My Goals (${wishlists.size})", fontWeight = FontWeight.Bold, color = SunsetBrown)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(wishlists, key = { it.id }) { wish ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = White)
                            ) {
                                Row(
                                    Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(wish.title, fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 15.sp)
                                        Text(wish.targetDate, color = SunsetPink, fontSize = 11.sp)
                                    }
                                    Checkbox(
                                        checked = wish.isCompleted,
                                        onCheckedChange = { viewModel.toggleWishlist(wish.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = SunsetPink)
                                    )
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
                    Text("🌸", fontSize = 48.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Mood Journal", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 18.sp)
                    Text("Track your daily emotions and mood patterns.", color = MutedBrown, fontSize = 13.sp)
                }
            }
        }
    }
}
