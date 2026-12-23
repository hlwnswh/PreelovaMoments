package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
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
import id.my.byhilwa.preelovamoments.data.DailyAnswer
import id.my.byhilwa.preelovamoments.ui.theme.*
import id.my.byhilwa.preelovamoments.viewmodel.MemoryViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val DEFAULT_QUESTIONS = listOf(
    "Apa momen paling lucu minggu ini?",
    "Hal sederhana apa yang membuatmu bahagia hari ini?",
    "Apa kenangan yang ingin kamu ulang?",
    "Siapa yang membuat harimu lebih menyenangkan?",
    "Apa hal baru yang kamu pelajari minggu ini?",
    "Momen apa yang paling ingin kamu simpan selamanya?",
    "Apa lagu atau makanan yang mengingatkanmu pada momen manis?",
    "Pelajaran berharga apa yang kamu dapatkan hari ini?",
    "Tempat mana yang paling ingin kamu kunjungi lagi?",
    "Apa kebaikan kecil yang kamu lakukan atau terima hari ini?"
)

@Composable
fun RandomQuestionBoxScreen(
    viewModel: MemoryViewModel,
    onBack: () -> Unit
) {
    val dailyAnswers by viewModel.dailyAnswers.collectAsState()

    var currentQuestion by remember { mutableStateOf(DEFAULT_QUESTIONS.random()) }
    var answerText by remember { mutableStateOf("") }
    var showSavedSnackbar by remember { mutableStateOf(false) }

    val todayDate = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault()))
    }

    fun pickNewQuestion() {
        val available = DEFAULT_QUESTIONS.filterNot { it == currentQuestion }
        currentQuestion = available.random()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudCream)
            .padding(20.dp)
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
                "Random Question Box ♡",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SunsetBrown
            )
            Spacer(Modifier.size(48.dp))
        }

        Spacer(Modifier.height(16.dp))

        // Main content list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                // Question Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftPink
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Pertanyaan Hari Ini • $todayDate",
                                        color = SunsetPink,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            TextButton(onClick = { pickNewQuestion() }) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ganti", color = SunsetPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Question Prompt
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(listOf(SoftPink.copy(alpha = 0.5f), SoftPeach.copy(alpha = 0.3f))))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = currentQuestion,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = SunsetBrown,
                                lineHeight = 24.sp
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // Answer Input Field
                        OutlinedTextField(
                            value = answerText,
                            onValueChange = { answerText = it },
                            placeholder = { Text("Tuliskan cerita atau jawabanmu di sini...", color = MutedBrown.copy(alpha = 0.7f)) },
                            modifier = Modifier.fillMaxWidth().height(130.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SunsetPink,
                                unfocusedBorderColor = SoftPeach,
                                focusedContainerColor = CloudCream.copy(alpha = 0.5f),
                                unfocusedContainerColor = CloudCream.copy(alpha = 0.5f)
                            )
                        )

                        Spacer(Modifier.height(16.dp))

                        // Save Answer Button
                        Button(
                            onClick = {
                                if (answerText.isNotBlank()) {
                                    viewModel.saveDailyAnswer(currentQuestion, answerText, todayDate)
                                    answerText = ""
                                    showSavedSnackbar = true
                                }
                            },
                            enabled = answerText.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetPink, contentColor = White)
                        ) {
                            Text("Simpan Jawaban ♡", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        if (showSavedSnackbar) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SoftPink
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Jawabanmu berhasil disimpan! ♡", color = SunsetBrown, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Jawaban Tersimpan (${dailyAnswers.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SunsetBrown
                    )
                }
            }

            if (dailyAnswers.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("♡", fontSize = 36.sp, color = SunsetPink)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Belum ada jawaban tersimpan",
                                fontWeight = FontWeight.SemiBold,
                                color = SunsetBrown,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Jawab pertanyaan di atas untuk mulai mengabadikan ceritamu.",
                                color = MutedBrown,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(dailyAnswers, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.date,
                                    color = SunsetPink,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.question,
                                fontWeight = FontWeight.Bold,
                                color = SunsetBrown,
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.answer,
                                color = MutedBrown,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
