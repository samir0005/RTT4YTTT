package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.service.CRMSettings
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoreModulesScreen(
    currentUser: UserProfile?,
    profiles: List<UserProfile>,
    attendances: List<Attendance>,
    socialPosts: List<SocialPost>,
    settings: CRMSettings,
    onSaveSettings: (CRMSettings) -> Unit,
    onPunchIn: (latitude: Double, longitude: Double, notes: String) -> Unit,
    onPunchOut: (notes: String) -> Unit,
    onAddSocialPost: (postType: String, caption: String, date: Long, notes: String) -> Unit,
    onTriggerAICaption: (postType: String, propTitle: String, propLoc: String, onGenerated: (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf("Attendance") } // Attendance, Social API, Team List, API Settings
    val tabsList = listOf("Attendance", "Social API", "Team List", "API Settings")

    Column(modifier = modifier.fillMaxSize()) {
        // Flat segment tabs row
        Card(
            shape = RoundedCornerShape(0.dp, 0.dp, 12.dp, 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FlowRow(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                tabsList.forEach { tab ->
                    FilterChip(
                        selected = activeSubTab == tab,
                        onClick = { activeSubTab = tab },
                        label = { Text(tab, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Screen views switching
        when (activeSubTab) {
            "Attendance" -> AttendanceSubModule(currentUser, attendances, onPunchIn, onPunchOut)
            "Social API" -> SocialSubModule(socialPosts, onAddSocialPost, onTriggerAICaption)
            "Team List" -> TeamSubModule(profiles, attendances)
            "API Settings" -> SettingsSubModule(settings, onSaveSettings)
        }
    }
}

// ================== SECTION 1: ATTENDANCE TRACKER ==================
@Composable
fun AttendanceSubModule(
    currentUser: UserProfile?,
    records: List<Attendance>,
    onPunchIn: (Double, Double, String) -> Unit,
    onPunchOut: (String) -> Unit
) {
    // Check if currently punched in
    val activeRecord = records.firstOrNull { it.userId == currentUser?.id && it.checkOutTime == null }
    val isCheckedIn = activeRecord != null

    var notesTxt by remember { mutableStateOf("") }
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // User punching card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCheckedIn) Color(0xFFF0FDF4) else Color(0xFFFFF7ED)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isCheckedIn) "Currently Checked-In Duty" else "Punch Attendance Status",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCheckedIn) Color(0xFF15803D) else Color(0xFFC2410C)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isCheckedIn) {
                            "Logged At: ${android.text.format.DateFormat.format("hh:mm a", activeRecord!!.checkInTime)}\nGPS Location: Lat: ${activeRecord.checkInLatitude}, Long: ${activeRecord.checkInLongitude}"
                        } else {
                            "Punch in automatically tracks your GPS geolocation and logs your daily check-in logs for administrator approval."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = notesTxt,
                        onValueChange = { notesTxt = it },
                        placeholder = { Text("Add daily field notes (e.g., site visit to DLF C3)...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isCheckedIn) {
                        Button(
                            onClick = {
                                // Simulate play services GPS coordinates
                                val rLat = 28.4595 + (0.01 * (-1..1).random())
                                val rLong = 77.0266 + (0.01 * (-1..1).random())
                                onPunchIn(rLat, rLong, notesTxt)
                                notesTxt = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PinDrop, null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Punch In (GPS Capture)")
                        }
                    } else {
                        Button(
                            onClick = {
                                onPunchOut(notesTxt)
                                notesTxt = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ExitToApp, null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Punch Out (Complete Duty)")
                        }
                    }
                }
            }
        }

        // Historic log list
        item {
            Text("Duty Log Timeline", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        if (records.isEmpty()) {
            item {
                Text("No attendance sheets recorded.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        } else {
            items(records) { r ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, Color.LightGray)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(r.userName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (r.status == "Checked-In") Color(0xFFFEF3C7) else Color(0xFFD1FAE5)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(r.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val checkInStr = android.text.format.DateFormat.format("hh:mm a, MMM dd", r.checkInTime).toString()
                        val checkOutStr = if (r.checkOutTime != null) {
                            android.text.format.DateFormat.format("hh:mm a, MMM dd", r.checkOutTime).toString()
                        } else {
                            "Active session"
                        }
                        Text("In: $checkInStr | Out: $checkOutStr", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Location: Lat: ${r.checkInLatitude}, Long: ${r.checkInLongitude}", fontSize = 10.sp, color = Color.Gray)
                        if (r.notes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Notes: ${r.notes}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

// ================== SECTION 2: SOCIAL PLANNING ==================
@Composable
fun SocialSubModule(
    socials: List<SocialPost>,
    onAddSocialPost: (String, String, Long, String) -> Unit,
    onTriggerAICaption: (String, String, String, onGenerated: (String) -> Unit) -> Unit
) {
    var showComposer by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(
                onClick = { showComposer = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC026D3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddBox, null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Draft Planned Social Post")
            }
        }

        item {
            Text("Content Scheduling Calendar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        if (socials.isEmpty()) {
            item {
                Text("Calendar empty. Try drafting high impact real estate posts.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        } else {
            items(socials) { sp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, Color.LightGray)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(sp.postType, fontWeight = FontWeight.Bold, color = Color(0xFFC026D3))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (sp.status == "Published") Color(0xFFD1FAE5) else Color(0xFFEFF6FF)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(sp.status, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(sp.caption, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Scheduled: ${android.text.format.DateFormat.format("MMM dd, yyyy", sp.scheduledTime)}", fontSize = 10.sp, color = Color.Gray)
                            Text("Mgr: ${sp.assignedMemberName}", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showComposer) {
        var postType by remember { mutableStateOf("Instagram Post") }
        var caption by remember { mutableStateOf("") }
        var keywordTitle by remember { mutableStateOf("Eldorado Penthouse 3BHK") }
        var locationText by remember { mutableStateOf("Golf Course Road, Gurgaon") }
        var isAiLoading by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showComposer = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (caption.isNotEmpty()) {
                            onAddSocialPost(postType, caption, System.currentTimeMillis() + 86400000L, "AI-generated")
                            showComposer = false
                        }
                    }
                ) {
                    Text("Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showComposer = false }) {
                    Text("Close")
                }
            },
            title = { Text("Plan Post with AI Assistant") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        var exp by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { exp = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Format: $postType")
                            }
                            DropdownMenu(expanded = exp, onDismissRequest = { exp = false }) {
                                listOf("Instagram Reel", "Instagram Post", "Facebook Post", "LinkedIn Post", "Story").forEach { pt ->
                                    DropdownMenuItem(text = { Text(pt) }, onClick = { postType = pt; exp = false })
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Gemini Content Copymaker Prompt:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(value = keywordTitle, onValueChange = { keywordTitle = it }, label = { Text("Property Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = locationText, onValueChange = { locationText = it }, label = { Text("Sector Location") }, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        isAiLoading = true
                                        onTriggerAICaption(postType, keywordTitle, locationText) { text ->
                                            caption = text
                                            isAiLoading = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    enabled = !isAiLoading
                                ) {
                                    if (isAiLoading) Text("Contacting Gemini API...") else Text("Draft Caption via Gemini AI")
                                }
                            }
                        }
                    }

                    item {
                        Text("Draft Caption Content:", style = MaterialTheme.typography.labelSmall)
                        OutlinedTextField(
                            value = caption,
                            onValueChange = { caption = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        )
    }
}

// ================== SECTION 3: TEAM MEMBERS ==================
@Composable
fun TeamSubModule(
    profiles: List<UserProfile>,
    attendances: List<Attendance>
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(profiles) { profile ->
            val isStaffCheckedIn = attendances.any { it.userId == profile.id && it.checkOutTime == null }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (isStaffCheckedIn) Color(0xFF22C55E) else Color.LightGray)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        Text(profile.email, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    RoleBadge(profile.role)
                }
            }
        }
    }
}

// ================== SECTION 4: INTEGRATION SETTINGS ==================
@Composable
fun SettingsSubModule(
    currentSettings: CRMSettings,
    onSaveSettings: (CRMSettings) -> Unit
) {
    var sid by remember { mutableStateOf(currentSettings.twilioAccountSid) }
    var token by remember { mutableStateOf(currentSettings.twilioAuthToken) }
    var phone by remember { mutableStateOf(currentSettings.twilioPhoneNumber) }
    var wa by remember { mutableStateOf(currentSettings.whatsappSenderNumber) }
    var resend by remember { mutableStateOf(currentSettings.resendApiKey) }
    var sec by remember { mutableStateOf(currentSettings.leadWebhookSecret) }
    var gemini by remember { mutableStateOf(currentSettings.openaiApiKey) }
    var mode by remember { mutableStateOf(currentSettings.assignmentMode) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Twilio Outbound Voice Calls API", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = sid, onValueChange = { sid = it }, label = { Text("Account SID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = token, onValueChange = { token = it }, label = { Text("Auth Token") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Twilio Phone Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("WhatsApp Sender Profile No") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("AI Generative Foundation Options", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Gemini API Key is fetched directly from Secrets or configure below:", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = gemini, onValueChange = { gemini = it }, label = { Text("Custom API Key") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Lead Dispatcher Configuration", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Assignment Mode:", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChip(selected = mode == "Round Robin", onClick = { mode = "Round Robin" }, label = { Text("Round Robin") })
                            FilterChip(selected = mode == "Manual", onClick = { mode = "Manual" }, label = { Text("Manual Dispatch") })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = sec, onValueChange = { sec = it }, label = { Text("Lead Webhook Secret Token") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSaveSettings(
                        CRMSettings(
                            twilioAccountSid = sid,
                            twilioAuthToken = token,
                            twilioPhoneNumber = phone,
                            whatsappSenderNumber = wa,
                            resendApiKey = resend,
                            leadWebhookSecret = sec,
                            openaiApiKey = gemini,
                            assignmentMode = mode
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Integrations Keys")
            }
        }
    }
}
