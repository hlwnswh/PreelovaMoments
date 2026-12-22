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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.byhilwa.preelovamoments.ui.theme.*
import id.my.byhilwa.preelovamoments.viewmodel.MemoryViewModel

@Composable
fun PrivateSpaceScreen(viewModel: MemoryViewModel) {
    val pinSet by viewModel.pinSet.collectAsState()
    val isUnlocked by viewModel.isUnlocked.collectAsState()
    val secretNotes by viewModel.secretNotes.collectAsState()

    var inputPin by remember { mutableStateOf("") }
    var setPinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    var newNoteTitle by remember { mutableStateOf("") }
    var newNoteContent by remember { mutableStateOf("") }
    var showAddNoteDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(CloudCream)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("Private Space & Notes", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SunsetBrown)
        Text("PIN protected secret journal & letters ♡", fontSize = 14.sp, color = MutedBrown)
        Spacer(Modifier.height(20.dp))

        if (!pinSet) {
            // Setup PIN
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔒", fontSize = 42.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Set Secret PIN", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 18.sp)
                    Text("Protect your private notes with a 4-digit PIN.", color = MutedBrown, fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = setPinInput,
                        onValueChange = { if (it.length <= 4) setPinInput = it },
                        placeholder = { Text("Enter 4-digit PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (setPinInput.length >= 4) {
                                viewModel.setPin(setPinInput)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetPink),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save PIN", color = White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else if (!isUnlocked) {
            // Enter PIN
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔐", fontSize = 42.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Enter Secret PIN", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 18.sp)
                    Text("Your private notes are locked.", color = MutedBrown, fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = inputPin,
                        onValueChange = { if (it.length <= 4) inputPin = it },
                        placeholder = { Text("Enter PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = pinError,
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (pinError) {
                        Spacer(Modifier.height(4.dp))
                        Text("Incorrect PIN. Try again.", color = Color.Red, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val ok = viewModel.verifyPin(inputPin)
                            if (!ok) pinError = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetPink),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Unlock", color = White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            // Unlocked Secret Notes
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Secret Notes (${secretNotes.size})", fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showAddNoteDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetPink)
                    ) {
                        Text("+ New Note", color = White)
                    }
                    OutlinedButton(onClick = { viewModel.lockNotes() }) {
                        Text("Lock", color = SunsetBrown)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            if (secretNotes.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No secret notes yet. Create one securely. ♡", color = MutedBrown, fontSize = 14.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(secretNotes, key = { it.id }) { note ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = White)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(note.title, fontWeight = FontWeight.Bold, color = SunsetBrown, fontSize = 16.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(note.content, color = MutedBrown, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddNoteDialog) {
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = { Text("New Secret Note", color = SunsetBrown, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newNoteTitle,
                        onValueChange = { newNoteTitle = it },
                        placeholder = { Text("Note title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newNoteContent,
                        onValueChange = { newNoteContent = it },
                        placeholder = { Text("Write private content...") },
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveSecretNote(null, newNoteTitle, newNoteContent)
                    newNoteTitle = ""
                    newNoteContent = ""
                    showAddNoteDialog = false
                }) { Text("Save", color = SunsetPink, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
