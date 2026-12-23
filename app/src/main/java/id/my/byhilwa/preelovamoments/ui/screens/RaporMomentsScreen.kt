package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.byhilwa.preelovamoments.data.Memory
import id.my.byhilwa.preelovamoments.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class CategoryStat(
    val name: String,
    val count: Int,
    val color: Color
)

@Composable
fun RaporMomentsScreen(memories: List<Memory>) {
    val totalMemories = memories.size

    // Calculate 7-day weekly activity
    val today = remember { LocalDate.now() }
    val sevenDaysAgo = remember { today.minusDays(6) }

    val recentMemories = remember(memories) {
        memories.filter { m ->
            val memDate = if (m.createdAt > 0) {
                Instant.ofEpochMilli(m.createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
            } else {
                null
            }
            if (memDate != null) {
                !memDate.isBefore(sevenDaysAgo) && !memDate.isAfter(today)
            } else {
                // If createdAt is 0, check if date text matches
                true
            }
        }
    }

    val activeDaysThisWeek = remember(memories) {
        memories.mapNotNull { m ->
            if (m.createdAt > 0) {
                Instant.ofEpochMilli(m.createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
            } else null
        }.filter { !it.isBefore(sevenDaysAgo) && !it.isAfter(today) }
            .toSet()
            .size
    }

    // Clamp active days to max 7
    val safeActiveDays = activeDaysThisWeek.coerceAtMost(7)
    val activityPercentage = remember(safeActiveDays) {
        if (safeActiveDays > 0) ((safeActiveDays / 7.0) * 100).toInt() else 0
    }

    // Category breakdown
    val pasanganCount = memories.count { it.category == Memory.CATEGORY_PASANGAN }
    val temanCount = memories.count { it.category == Memory.CATEGORY_TEMAN }
    val keluargaCount = memories.count { it.category == Memory.CATEGORY_KELUARGA }
    val diriSendiriCount = memories.count { it.category == Memory.CATEGORY_DIRI_SENDIRI }
    val lainnyaCount = memories.count {
        it.category == Memory.CATEGORY_LAINNYA || it.category.isBlank() ||
                !Memory.ALL_CATEGORIES.contains(it.category)
    }

    val categoryStats = remember(memories) {
        listOf(
            CategoryStat(Memory.CATEGORY_PASANGAN, pasanganCount, SunsetPink),
            CategoryStat(Memory.CATEGORY_TEMAN, temanCount, SoftPeach),
            CategoryStat(Memory.CATEGORY_KELUARGA, keluargaCount, LavenderSky),
            CategoryStat(Memory.CATEGORY_DIRI_SENDIRI, diriSendiriCount, CloudBlue),
            CategoryStat(Memory.CATEGORY_LAINNYA, lainnyaCount, SunsetBrown)
        )
    }

    val togethernessCount = pasanganCount + temanCount + keluargaCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudCream)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Rapor Moments ♡", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
                Text("Rangkuman statistik & grafik kenanganmu", fontSize = 14.sp, color = MutedBrown)
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SoftPink),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Assessment, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(Modifier.height(18.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Weekly Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Rangkuman 7 Hari Terakhir",
                                fontWeight = FontWeight.Bold,
                                color = SunsetBrown,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Stat 1: Total Kenangan Minggu Ini
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftPink.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("${recentMemories.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SunsetPink)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Momen Baru", fontSize = 12.sp, color = SunsetBrown, fontWeight = FontWeight.Medium)
                                }
                            }

                            // Stat 2: Active Days
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftPeach.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("$safeActiveDays/7", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Hari Aktif", fontSize = 12.sp, color = SunsetBrown, fontWeight = FontWeight.Medium)
                                }
                            }

                            // Stat 3: Percentage
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CloudBlue.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("$activityPercentage%", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Aktivitas", fontSize = 12.sp, color = SunsetBrown, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Weekly text overview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CloudCream)
                                .padding(14.dp)
                        ) {
                            Column {
                                Text(
                                    text = if (safeActiveDays > 0)
                                        "Kamu mencatat kenangan pada $safeActiveDays dari 7 hari minggu ini ($activityPercentage%)."
                                    else
                                        "Belum ada kenangan baru minggu ini. Yuk catat momen bahagiamu!",
                                    fontSize = 13.sp,
                                    color = SunsetBrown,
                                    lineHeight = 18.sp
                                )

                                if (togethernessCount > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "♡ Terdapat $togethernessCount kenangan kebersamaan bersama orang tersayang.",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SunsetPink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Distribution Chart Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PieChart, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Grafik Kategori Kenangan",
                                fontWeight = FontWeight.Bold,
                                color = SunsetBrown,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Total $totalMemories kenangan tersimpan",
                            fontSize = 12.sp,
                            color = MutedBrown
                        )

                        Spacer(Modifier.height(16.dp))

                        if (totalMemories == 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Belum ada data kenangan untuk ditampilkan. ♡", color = MutedBrown, fontSize = 13.sp)
                            }
                        } else {
                            categoryStats.forEach { stat ->
                                val pct = if (totalMemories > 0) (stat.count.toFloat() / totalMemories.toFloat()) else 0f
                                val animatedProgress by animateFloatAsState(
                                    targetValue = pct,
                                    animationSpec = tween(durationMillis = 800),
                                    label = "CategoryProgress"
                                )

                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(stat.color)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = stat.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SunsetBrown
                                            )
                                        }
                                        Text(
                                            text = "${stat.count} momen (${(pct * 100).toInt()}%)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MutedBrown
                                        )
                                    }

                                    Spacer(Modifier.height(6.dp))

                                    // Custom Progress Bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(CloudCream)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(animatedProgress.coerceIn(0.02f, 1f))
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(stat.color)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Positive Message Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(SunsetPink, SoftPeach, LavenderSky)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Pesan Untukmu ♡",
                                color = White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Setiap momen yang kamu simpan—baik sendiri maupun bersama orang tersayang—adalah jejak kebahagiaan dalam hidupmu. Nikmati setiap langkah dan terus abadikan momen bahagiamu!",
                            color = White.copy(alpha = 0.95f),
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
