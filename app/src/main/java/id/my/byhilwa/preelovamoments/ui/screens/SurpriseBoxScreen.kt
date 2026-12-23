package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.my.byhilwa.preelovamoments.data.Memory
import id.my.byhilwa.preelovamoments.ui.components.PLHeartLogo
import id.my.byhilwa.preelovamoments.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SurpriseBoxScreen(
    memories: List<Memory>,
    onBack: () -> Unit,
    onAddMemory: () -> Unit,
    onOpenDetail: (String) -> Unit
) {
    var isOpened by remember { mutableStateOf(false) }
    var currentMemory by remember { mutableStateOf<Memory?>(null) }
    var isOpeningAnimation by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun pickRandomMemory() {
        if (memories.isNotEmpty()) {
            val available = if (memories.size > 1 && currentMemory != null) {
                memories.filterNot { it.id == currentMemory?.id }
            } else {
                memories
            }
            currentMemory = available.random()
        }
    }

    val boxScale by animateFloatAsState(
        targetValue = if (isOpeningAnimation) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "BoxScaleAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudCream)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(White, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = SunsetBrown)
            }
            Text(
                "Surprise Box ♡",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SunsetBrown
            )
            Spacer(Modifier.size(48.dp))
        }

        Spacer(Modifier.height(20.dp))

        if (memories.isEmpty()) {
            // Empty State
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(SoftPink),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = SunsetPink,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Belum Ada Kenangan ♡",
                        fontWeight = FontWeight.Bold,
                        color = SunsetBrown,
                        fontSize = 20.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Kotak kejutan akan berisi kenangan acak dari koleksimu. Abadikan kenangan pertamamu sekarang!",
                        color = MutedBrown,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onAddMemory,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetPink, contentColor = White)
                    ) {
                        Text("Tambah Kenangan Pertama", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
            }
        } else {
            if (!isOpened) {
                // Box Unopened View
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(boxScale)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(SunsetPink, SoftPeach, LavenderSky)))
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PLHeartLogo(modifier = Modifier.size(90.dp))
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Kotak Kejutan Kenangan",
                            color = White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Buka kotak ini untuk membuka kembali momen indah manis yang terpilih secara acak dari koleksimu ♡",
                            color = White.copy(alpha = 0.95f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            isOpeningAnimation = true
                            delay(400)
                            pickRandomMemory()
                            isOpeningAnimation = false
                            isOpened = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetPink, contentColor = White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                ) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buka Kejutan ♡", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            } else {
                // Box Opened - Reveal Memory
                val memory = currentMemory
                if (memory != null) {
                    AnimatedVisibility(
                        visible = isOpened,
                        enter = fadeIn() + expandVertically()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Banner header
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Brush.horizontalGradient(listOf(SoftPink, SoftPeach.copy(alpha = 0.5f))))
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Favorite, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Kejutan Spesial Untukmu ♡",
                                        fontWeight = FontWeight.Bold,
                                        color = SunsetBrown,
                                        fontSize = 15.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Memory Card Reveal
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(3.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    // Category Badge & Date
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SoftPink
                                        ) {
                                            Text(
                                                text = memory.category.ifBlank { "Lainnya" },
                                                color = SunsetPink,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                        Text(
                                            text = memory.date,
                                            color = MutedBrown,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Spacer(Modifier.height(14.dp))

                                    // Photo
                                    if (memory.photoPath.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(200.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(CloudCream),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = memory.photoPath,
                                                contentDescription = memory.title,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        Spacer(Modifier.height(14.dp))
                                    }

                                    // Title
                                    Text(
                                        text = memory.title,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SunsetBrown
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    // Story
                                    Text(
                                        text = memory.story.ifBlank { "Kenangan manis tanpa catatan cerita. ♡" },
                                        fontSize = 14.sp,
                                        color = SunsetBrown,
                                        lineHeight = 22.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            if (memories.size == 1) {
                                Text(
                                    "Ini adalah 1 kenangan tersimpanmu saat ini ♡",
                                    color = MutedBrown,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            // Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            isOpeningAnimation = true
                                            delay(200)
                                            pickRandomMemory()
                                            isOpeningAnimation = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, SoftPeach),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SunsetBrown)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Coba Kejutan Lain", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }

                                Button(
                                    onClick = { onOpenDetail(memory.id) },
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SunsetPink, contentColor = White)
                                ) {
                                    Text("Lihat Detail", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
