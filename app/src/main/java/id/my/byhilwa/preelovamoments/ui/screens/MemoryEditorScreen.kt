package id.my.byhilwa.preelovamoments.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.my.byhilwa.preelovamoments.data.Memory
import id.my.byhilwa.preelovamoments.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MemoryEditorScreen(
    existing: Memory?,
    onSave: (title: String, date: String, story: String, photoUri: String?, category: String) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }

    val defaultDate = remember {
        if (existing != null && existing.date.isNotBlank()) existing.date
        else LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault()))
    }
    var date by remember(existing?.id) { mutableStateOf(defaultDate) }
    var story by remember(existing?.id) { mutableStateOf(existing?.story.orEmpty()) }
    var selectedPhoto by remember(existing?.id) { mutableStateOf<String?>(null) }
    var selectedCategory by remember(existing?.id) {
        mutableStateOf(existing?.category?.ifBlank { Memory.CATEGORY_LAINNYA } ?: Memory.CATEGORY_LAINNYA)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selectedPhoto = uri?.toString()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(CloudCream)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancel, modifier = Modifier.background(White, RoundedCornerShape(12.dp))) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SunsetBrown)
            }
            Text(
                if (existing == null) "Add a Memory" else "Edit Memory",
                style = MaterialTheme.typography.titleLarge,
                color = SunsetBrown,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.size(48.dp)) // balance layout
        }

        // Photo Picker Section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Memory Photo", color = SunsetBrown, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SoftPink.copy(alpha = 0.6f))
                    .clickable {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                val photoToShow = selectedPhoto ?: existing?.photoPath
                if (!photoToShow.isNullOrBlank()) {
                    AsyncImage(
                        model = photoToShow,
                        contentDescription = "Selected memory photo",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            Modifier.size(64.dp).clip(CircleShape).background(White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Tap to choose a photo", color = SunsetBrown, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        Text("Capture your special moment ♡", color = MutedBrown, fontSize = 12.sp)
                    }
                }
            }
            if (!(selectedPhoto.isNullOrBlank() && existing?.photoPath.isNullOrBlank())) {
                TextButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Change Photo", color = SunsetPink, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Category Section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Kategori Kenangan", color = SunsetBrown, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Memory.ALL_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontWeight = FontWeight.Medium, fontSize = 13.sp) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SunsetPink,
                            selectedLabelColor = White,
                            containerColor = White,
                            labelColor = SunsetBrown
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == cat,
                            borderColor = SoftPeach,
                            selectedBorderColor = SunsetPink
                        )
                    )
                }
            }
        }

        // Title Section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Memory Title", color = SunsetBrown, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Give this moment a title", color = MutedBrown.copy(alpha = 0.7f)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SunsetPink,
                    unfocusedBorderColor = SoftPeach,
                    focusedContainerColor = White,
                    unfocusedContainerColor = White
                )
            )
        }

        // Date Section with Automatic Material 3 DatePickerDialog
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Date", color = SunsetBrown, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Surface(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = White,
                border = BorderStroke(1.dp, SoftPeach)
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = SunsetPink, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(date.ifBlank { "Select date" }, color = SunsetBrown, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                    Text("Change", color = SunsetPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Story Section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Your Story", color = SunsetBrown, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = story,
                onValueChange = { story = it },
                placeholder = { Text("Tell the story behind this moment...", color = MutedBrown.copy(alpha = 0.7f)) },
                modifier = Modifier.fillMaxWidth().height(160.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SunsetPink,
                    unfocusedBorderColor = SoftPeach,
                    focusedContainerColor = White,
                    unfocusedContainerColor = White
                )
            )
        }

        Spacer(Modifier.height(8.dp))

        // Action Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SoftPeach),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SunsetBrown)
            ) {
                Text("Cancel", fontWeight = FontWeight.Medium)
            }
            Button(
                onClick = { onSave(title, date, story, selectedPhoto, selectedCategory) },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SunsetPink, contentColor = White)
            ) {
                Text("Save Memory", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    // Material 3 DatePickerDialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    datePickerState.selectedDateMillis?.let { millis ->
                        val localDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault())
                        date = localDate.format(formatter)
                    }
                }) {
                    Text("OK", color = SunsetBrown, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = MutedBrown)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = CloudCream)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = CloudCream,
                    selectedDayContainerColor = SunsetPink,
                    selectedDayContentColor = White,
                    todayContentColor = SunsetPink,
                    todayDateBorderColor = SunsetPink
                )
            )
        }
    }
}
