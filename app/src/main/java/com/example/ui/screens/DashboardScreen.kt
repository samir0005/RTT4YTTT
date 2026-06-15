package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    leads: List<Lead>,
    properties: List<Property>,
    callLogs: List<CallLog>,
    followUps: List<FollowUp>,
    attendances: List<Attendance>,
    activityLogs: List<ActivityLog>,
    profiles: List<UserProfile>,
    currentUser: UserProfile?,
    onSwitchRole: (UserProfile) -> Unit,
    onQuickAddLead: () -> Unit,
    onQuickWebhook: () -> Unit,
    onQuickAttendance: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Math indicators
    val todayMs = System.currentTimeMillis() - 86400000L // last 24 hrs
    val newLeadsToday = leads.count { it.createdDate >= todayMs && it.status == "New" }
    val totalCallsToday = callLogs.count { it.startedAt >= todayMs }
    val activeFollowUpsToday = followUps.count { it.status == "Pending" && it.scheduledTime <= System.currentTimeMillis() + 86400000L }
    val hotLeadsCount = leads.count { it.temperature == "Hot" }
    val siteVisitsDue = leads.count { it.status == "Site Visit Scheduled" }
    val inventoryCount = properties.count { it.availabilityStatus == "Available" }
    
    val checkedInStaff = attendances.filter { it.status == "Checked-In" }.map { it.userName }.distinct()
    val staffSummary = if (checkedInStaff.isEmpty()) "No staff active" else "${checkedInStaff.size} logged active"

    var showProfileSelector by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Core Identity Banner with Role Toggles
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome, ${currentUser?.name ?: "Guest User"}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoleBadge(currentUser?.role ?: "Sales Agent")
                            Text(
                                text = currentUser?.organizationName ?: "EstateFlow HQ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Button(
                        onClick = { showProfileSelector = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.SwitchAccount, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Switch", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Quick Actions Grid
        item {
            Text(
                text = "Quick Actions Panel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Add lead manual
                ElevatedAssistChip(
                    onClick = onQuickAddLead,
                    leadingIcon = { Icon(Icons.Default.PersonAdd, "Add Lead", tint = MaterialTheme.colorScheme.primary) },
                    label = { Text("Add Lead") },
                    shape = RoundedCornerShape(12.dp)
                )

                // Webhook trigger
                ElevatedAssistChip(
                    onClick = onQuickWebhook,
                    leadingIcon = { Icon(Icons.Default.CloudDownload, "Simulate Webhook", tint = Color(0xFFC026D3)) },
                    label = { Text("Trigger Webhook") },
                    shape = RoundedCornerShape(12.dp)
                )

                // Attendance quick click
                ElevatedAssistChip(
                    onClick = onQuickAttendance,
                    leadingIcon = { Icon(Icons.Default.PinDrop, "Punch Location", tint = Color(0xFFEA580C)) },
                    label = { Text("Punch Duty") },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // KPI Metric Cards Grid
        item {
            Text(
                text = "Performance Metrics Today",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "New Leads",
                        value = newLeadsToday.toString(),
                        subtitle = "Pending triage",
                        icon = Icons.Default.TrendingUp,
                        iconColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Calls Completed",
                        value = totalCallsToday.toString(),
                        subtitle = "Twilio bridged",
                        icon = Icons.Default.Phone,
                        iconColor = Color(0xFF2563EB),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Due Follow-ups",
                        value = activeFollowUpsToday.toString(),
                        subtitle = "Outbound triggers",
                        icon = Icons.Default.Alarm,
                        iconColor = Color(0xFFD97706),
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Hot Leads",
                        value = hotLeadsCount.toString(),
                        subtitle = "High conversion",
                        icon = Icons.Default.LocalFireDepartment,
                        iconColor = Color(0xFFEF4444),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Site Visits due",
                        value = siteVisitsDue.toString(),
                        subtitle = "Assigned executives",
                        icon = Icons.Default.DirectionsWalk,
                        iconColor = Color(0xFF65A30D),
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Checked-In Staff",
                        value = checkedInStaff.size.toString(),
                        subtitle = staffSummary,
                        icon = Icons.Default.CheckCircleOutline,
                        iconColor = Color(0xFF0D9488),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent CRM Activity Feed
        item {
            Text(
                text = "Recent CRM Operations",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (activityLogs.isEmpty()) {
            item {
                EmptyStateView(
                    title = "All quiet in the log feed",
                    subtitle = "New operations will post logs in real-time.",
                    icon = Icons.Default.Timeline
                )
            }
        } else {
            items(activityLogs.take(15)) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (log.actionType) {
                                        "LEAD_CREATED" -> Color(0xFFECFDF5)
                                        "STATUS_CHANGED" -> Color(0xFFEFF6FF)
                                        "CALL_BRIDGED" -> Color(0xFFFDF2F8)
                                        "PROPERTY_SHARED" -> Color(0xFFFFFBEB)
                                        "ATTENDANCE_CHECK_IN" -> Color(0xFFF2F4F7)
                                        else -> Color(0xFFF3F4F6)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (log.actionType) {
                                    "LEAD_CREATED" -> Icons.Default.PersonAdd
                                    "STATUS_CHANGED" -> Icons.Default.Edit
                                    "CALL_BRIDGED" -> Icons.Default.CallMade
                                    "PROPERTY_SHARED" -> Icons.Default.Share
                                    "ATTENDANCE_CHECK_IN" -> Icons.Default.LocationOn
                                    else -> Icons.Default.Info
                                },
                                contentDescription = null,
                                tint = when (log.actionType) {
                                    "LEAD_CREATED" -> Color(0xFF047857)
                                    "STATUS_CHANGED" -> Color(0xFF1D4ED8)
                                    "CALL_BRIDGED" -> Color(0xFFBE185D)
                                    "PROPERTY_SHARED" -> Color(0xFFB45309)
                                    "ATTENDANCE_CHECK_IN" -> Color(0xFF4B5563)
                                    else -> Color(0xFF374151)
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.description,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "By: ${log.userName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = android.text.format.DateFormat.format("hh:mm a, MMM dd", log.timestamp).toString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Role switcher dialog
    if (showProfileSelector) {
        AlertDialog(
            onDismissRequest = { showProfileSelector = false },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showProfileSelector = false }) {
                    Text("Close")
                }
            },
            title = { Text("Select Identity Profile") },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(profiles) { profile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSwitchRole(profile)
                                    showProfileSelector = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (profile.id == currentUser?.id) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = profile.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = profile.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                                RoleBadge(profile.role)
                            }
                        }
                    }
                }
            }
        )
    }
}
