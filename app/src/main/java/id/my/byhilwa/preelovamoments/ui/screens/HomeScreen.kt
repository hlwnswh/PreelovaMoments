package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.byhilwa.preelovamoments.data.Memory
import id.my.byhilwa.preelovamoments.ui.components.MemoryCard
import id.my.byhilwa.preelovamoments.ui.components.PLHeartLogo
import id.my.byhilwa.preelovamoments.ui.theme.*

@Composable
fun HomeScreen(
    memories: List<Memory>,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onOpenSurpriseBox: () -> Unit,
    onOpenRandomQuestion: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(CloudCream)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Spacer(Modifier.height(24.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Hello, beautiful day ♡", color = MutedBrown, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        Text("Your Memories", color = SunsetBrown, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SoftPink),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(24.dp))
                    }
                }
            }

            // Hero Banner
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(SunsetPink, SoftPeach, LavenderSky)))
                        .padding(24.dp)
                ) {
                    Column(
                        Modifier.align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Collect Moments,", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Keep Them Forever.", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Every little moment matters ♡", color = White.copy(alpha = 0.9f), fontSize = 13.sp)
                    }
                    PLHeartLogo(
                        modifier = Modifier.size(75.dp).align(Alignment.TopEnd)
                    )
                }
            }

            // Add Memory Button
            item {
                Button(
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetPink, contentColor = White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add New Memory", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }

            // Feature Cards: Surprise Box & Random Question Box
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Surprise Box Card
                    Card(
                        onClick = onOpenSurpriseBox,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftPink),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Surprise Box", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 15.sp)
                            Spacer(Modifier.height(2.dp))
                            Text("Buka kejutan kenangan acak ♡", color = MutedBrown, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }

                    // Random Question Box Card
                    Card(
                        onClick = onOpenRandomQuestion,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftPeach.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Question Box", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 15.sp)
                            Spacer(Modifier.height(2.dp))
                            Text("Jawab pertanyaan & abadikan cerita ♡", color = MutedBrown, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Moments", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
                    Text("${memories.size} memories", fontSize = 13.sp, color = MutedBrown)
                }
            }

            if (memories.isEmpty()) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 35.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(SoftPink),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("♡", fontSize = 42.sp, color = SunsetPink)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Your story starts here ♡", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 18.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("You haven't saved any memories yet.", color = MutedBrown, fontSize = 13.sp)
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onAdd,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SoftPeach, contentColor = SunsetBrown)
                        ) {
                            Text("Add Your First Memory", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                items(memories, key = { it.id }) { memory ->
                    MemoryCard(memory = memory) { onOpen(memory.id) }
                }
            }

            item {
                Spacer(Modifier.height(10.dp))
                Text("Made with love ♡", Modifier.fillMaxWidth(), color = MutedBrown, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
