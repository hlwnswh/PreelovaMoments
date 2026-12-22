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
import id.my.byhilwa.preelovamoments.ui.theme.*
import id.my.byhilwa.preelovamoments.viewmodel.MemoryViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WishlistScreen(viewModel: MemoryViewModel) {
    val wishlists by viewModel.wishlists.collectAsState()
    var titleInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }

    val todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault()))

    Column(
        Modifier
            .fillMaxSize()
            .background(CloudCream)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("Life Wishlist", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
        Text("Goals, dreams & special targets ♡", fontSize = 14.sp, color = MutedBrown)
        Spacer(Modifier.height(20.dp))

        // Add Wishlist Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Add New Wishlist Goal", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    placeholder = { Text("What is your goal?", color = MutedBrown) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = descInput,
                    onValueChange = { descInput = it },
                    placeholder = { Text("Description or notes (optional)", color = MutedBrown) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (titleInput.isNotBlank()) {
                            viewModel.addWishlist(titleInput, descInput, todayDate)
                            titleInput = ""
                            descInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetPink),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Add Wishlist Goal", color = White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("My Goals (${wishlists.size})", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 18.sp)
        }
        Spacer(Modifier.height(10.dp))

        if (wishlists.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No wishlist goals yet. Add your dreams here. ♡", color = MutedBrown, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(wishlists, key = { it.id }) { wish ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    wish.title,
                                    fontWeight = FontWeight.Bold,
                                    color = SunsetBrown,
                                    fontSize = 16.sp,
                                    style = if (wish.isCompleted) LocalTextStyle.current.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else LocalTextStyle.current
                                )
                                if (wish.description.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(wish.description, color = MutedBrown, fontSize = 13.sp)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(wish.targetDate, color = SunsetPink, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = wish.isCompleted,
                                    onCheckedChange = { viewModel.toggleWishlist(wish.id) },
                                    colors = CheckboxDefaults.colors(checkedColor = SunsetPink)
                                )
                                IconButton(onClick = { viewModel.deleteWishlist(wish.id) }) {
                                    Text("✕", color = MutedBrown, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
