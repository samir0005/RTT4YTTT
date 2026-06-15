package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.CRMViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    // Collect ViewModel statuses reactively
    val leads by viewModel.leads.collectAsStateWithLifecycle()
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val followUps by viewModel.followUps.collectAsStateWithLifecycle()
    val attendances by viewModel.attendances.collectAsStateWithLifecycle()
    val socialPosts by viewModel.socialPosts.collectAsStateWithLifecycle()
    val activityLogs by viewModel.activityLogs.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val inAppNotification by viewModel.inAppNotification.collectAsStateWithLifecycle()
    val isCallBridgeActive by viewModel.isCallBridgeActive.collectAsStateWithLifecycle()
    val currentCallSteps by viewModel.currentCallBridgeSteps.collectAsStateWithLifecycle()
    val activeCallLead by viewModel.activeCallLead.collectAsStateWithLifecycle()

    val isWebhookRunning by viewModel.isWebhookRunning.collectAsStateWithLifecycle()
    val webhookMessage by viewModel.webhookOutcomeMessage.collectAsStateWithLifecycle()

    // Screen tab select state
    var selectedTab by remember { mutableStateOf("Dashboard") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            val initials = remember(currentUser) {
                currentUser?.name?.split(" ")?.mapNotNull { it.firstOrNull() }?.take(2)?.joinToString("")?.uppercase() ?: "JD"
            }
            TopAppBar(
                title = {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = "EstateFlow",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            letterSpacing = (-0.5).sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "BUSINESS DASHBOARD",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Live badge
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF22C55E))
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(19.dp))
                                .background(if (androidx.compose.foundation.isSystemInDarkTheme()) Color(0xFF002244) else Color(0xFFD1E4FF))
                                .border(
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shape = RoundedCornerShape(19.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (androidx.compose.foundation.isSystemInDarkTheme()) Color(0xFFD1E4FF) else Color(0xFF001D36)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            // Respecting guidelines: bottom padding overlaying system navigation bars
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(0.dp)),
                containerColor = if (androidx.compose.foundation.isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else Color(0xFFF2F0F7),
                tonalElevation = 0.dp
            ) {
                listOf("Dashboard", "Leads", "Inventory", "Followups", "More").forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    "Dashboard" -> Icons.Default.Dashboard
                                    "Leads" -> Icons.Default.People
                                    "Inventory" -> Icons.Default.Home
                                    "Followups" -> Icons.Default.Alarm
                                    else -> Icons.Default.Menu
                                },
                                contentDescription = tab
                            )
                        },
                        label = { Text(tab, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
                    );
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Render screens
            when (selectedTab) {
                "Dashboard" -> DashboardScreen(
                    leads = leads,
                    properties = properties,
                    callLogs = callLogs,
                    followUps = followUps,
                    attendances = attendances,
                    activityLogs = activityLogs,
                    profiles = profiles,
                    currentUser = currentUser,
                    onSwitchRole = { profile -> viewModel.switchUserSession(profile) },
                    onQuickAddLead = { selectedTab = "Leads" },
                    onQuickWebhook = { selectedTab = "Leads" },
                    onQuickAttendance = { selectedTab = "More" }
                )
                "Leads" -> LeadsScreen(
                    leads = leads,
                    properties = properties,
                    activities = activityLogs,
                    callLogs = callLogs,
                    onAddLead = { n, p, e, s, t, min, max, l, nts -> viewModel.addManualLead(n, p, e, s, t, min, max, l, nts) },
                    onSimulateWebhook = { n, p, e, s, t, min, max, l, nts -> viewModel.simulateWebhookInboundPayload(n, p, e, s, t, min, max, l, nts) },
                    isWebhookRunning = isWebhookRunning,
                    webhookMessage = webhookMessage,
                    onResetWebhookLog = { viewModel.resetWebhookLog() },
                    onUpdateStatus = { lead, stat -> viewModel.updateLeadStatus(lead, stat) },
                    onAddNote = { lead, notesTxt -> viewModel.addLeadQuickNotes(lead, notesTxt) },
                    onTriggerCallBridge = { lead -> viewModel.triggerTwilioCallBridge(lead) },
                    onSendFollowUp = { lead, m, t -> viewModel.performOneClickFollowUpMessage(lead, m, t) },
                    onShareProperty = { lead, prop, m -> viewModel.sharePropertyDetails(lead, prop, m) }
                )
                "Inventory" -> PropertiesScreen(
                    properties = properties,
                    onAddProperty = { t, l, a, tp, p, s, bd, ba, fl, fn, dc, am, img ->
                        viewModel.addNewProperty(t, l, a, tp, p, s, bd, ba, fl, fn, dc, am, img)
                    }
                )
                "Followups" -> FollowUpsTabScreen(
                    followUps = followUps,
                    onComplete = { fw -> viewModel.performOneClickFollowUpMessage(viewModel.leads.value.first { it.id == fw.leadId }, fw.method, fw.templateText, fw) },
                    onSnooze = { fw -> viewModel.snoozeFollowUp(fw) }
                )
                "More" -> MoreModulesScreen(
                    currentUser = currentUser,
                    profiles = profiles,
                    attendances = attendances,
                    socialPosts = socialPosts,
                    settings = settings,
                    onSaveSettings = { set -> viewModel.saveSettings(set) },
                    onPunchIn = { lat, long, n -> viewModel.performEmployeeCheckIn(lat, long, n) },
                    onPunchOut = { n -> viewModel.performEmployeeCheckOut(n) },
                    onAddSocialPost = { type, cap, date, nts -> viewModel.addSocialPostItem(type, cap, date, nts) },
                    onTriggerAICaption = { type, t, loc, onGen -> viewModel.triggerAICaptionGeneration(type, t, loc, onGen) }
                )
            }

            // Floaty in-app alerts banner (sliding)
            AnimatedVisibility(
                visible = inAppNotification != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                if (inAppNotification != null) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        modifier = Modifier.fillMaxWidth(0.95f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.NotificationImportant, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = inAppNotification!!,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(onClick = { viewModel.clearInAppNotification() }) {
                                Icon(Icons.Default.Close, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Realtime Twilio voice checklist bridge simulated progress dialog
            if (isCallBridgeActive && activeCallLead != null) {
                val lead = activeCallLead!!
                AlertDialog(
                    onDismissRequest = {}, // Force interactive terminal view of the steps
                    confirmButton = {
                        val isComplete = currentCallSteps.any { it.title.contains("Session Concluded") }
                        if (isComplete) {
                            Button(onClick = { viewModel.dismissCallBridgePane() }) {
                                Text("Conclude Bridge")
                            }
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Twilio Call Bridge active...",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Live Outbound Connect: Agent -> Lead '${lead.fullName}'",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )

                            Divider()

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            ) {
                                items(currentCallSteps) { step ->
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (step.status == "success") Color(0xFFF0FDF4) else Color(0xFFF8FAFC)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (step.status == "success") Icons.Default.CheckCircle else Icons.Default.ContactPhone,
                                                contentDescription = null,
                                                tint = if (step.status == "success") Color(0xFF22C55E) else Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(step.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text(step.description, fontSize = 11.sp, color = Color.DarkGray)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

// Simple Follow ups tab screen helper
@Composable
fun FollowUpsTabScreen(
    followUps: List<FollowUp>,
    onComplete: (FollowUp) -> Unit,
    onSnooze: (FollowUp) -> Unit
) {
    val pending = followUps.filter { it.status == "Pending" || it.status == "Snoozed" }
    val completed = followUps.filter { it.status == "Completed" }

    var selectedSection by remember { mutableStateOf("Pending Tasks") }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = if (selectedSection == "Pending Tasks") 0 else 1) {
            Tab(selected = selectedSection == "Pending Tasks", onClick = { selectedSection = "Pending Tasks" }) {
                Text("Pending (${pending.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Tab(selected = selectedSection == "Completed Tasks", onClick = { selectedSection = "Completed Tasks" }) {
                Text("Completed (${completed.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        val listToDraw = if (selectedSection == "Pending Tasks") pending else completed

        if (listToDraw.isEmpty()) {
            EmptyStateView(
                title = "No follow-up tasks listed here",
                subtitle = "New checklist triggers generate items here automatically.",
                icon = Icons.Default.AlarmOff,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(listToDraw) { fw ->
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
                                Text(fw.leadName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (fw.method == "WhatsApp") Color(0xFFD1FAE5) else Color(0xFFEFF6FF))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(fw.method, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(fw.templateText, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            val dateStr = android.text.format.DateFormat.format("hh:mm a, MMM dd", fw.scheduledTime).toString()
                            Text("Scheduled At: $dateStr", fontSize = 10.sp, color = Color.Gray)
                            
                            if (selectedSection == "Pending Tasks") {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = { onComplete(fw) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Mark Complete", fontSize = 10.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onSnooze(fw) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Snooze, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Snooze (24h)", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
