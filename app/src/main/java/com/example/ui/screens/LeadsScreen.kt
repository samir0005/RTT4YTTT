package com.example.ui.screens

import android.widget.Space
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LeadsScreen(
    leads: List<Lead>,
    properties: List<Property>,
    activities: List<ActivityLog>,
    callLogs: List<CallLog>,
    onAddLead: (fullName: String, phone: String, email: String, source: String, propertyType: String, budgetMin: Long, budgetMax: Long, preferredLocation: String, notes: String) -> Unit,
    onSimulateWebhook: (fullName: String, phone: String, email: String, source: String, propertyType: String, budgetMin: Long, budgetMax: Long, preferredLocation: String, notes: String) -> Unit,
    isWebhookRunning: Boolean,
    webhookMessage: String?,
    onResetWebhookLog: () -> Unit,
    onUpdateStatus: (Lead, String) -> Unit,
    onAddNote: (Lead, String) -> Unit,
    onTriggerCallBridge: (Lead) -> Unit,
    onSendFollowUp: (Lead, String, String) -> Unit,
    onShareProperty: (Lead, Property, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var tempFilter by remember { mutableStateOf("All") }
    var sourceFilter by remember { mutableStateOf("All") }

    var expandedFilters by remember { mutableStateOf(false) }
    var showAddLeadDialog by remember { mutableStateOf(false) }
    var showWebhookDialog by remember { mutableStateOf(false) }
    var selectedLeadDetail by remember { mutableStateOf<Lead?>(null) }

    // Math/Listing Triaging
    val sourcesList = listOf("36 Acre", "MagicBricks", "Housing", "Facebook", "Instagram", "Website", "Referral", "Manual", "Other")
    val temperatures = listOf("Hot", "Warm", "Cold")
    val statuses = listOf("New", "Contacted", "Interested", "Site Visit Scheduled", "Negotiation", "Won", "Lost", "Not Responding")

    val filteredLeads = leads.filter { lead ->
        val matchesSearch = lead.fullName.contains(searchQuery, ignoreCase = true) || 
                            lead.preferredLocation.contains(searchQuery, ignoreCase = true) ||
                            lead.notes.contains(searchQuery, ignoreCase = true) ||
                            lead.phone.contains(searchQuery)
        val matchesStatus = statusFilter == "All" || lead.status == statusFilter
        val matchesTemp = tempFilter == "All" || lead.temperature == tempFilter
        val matchesSource = sourceFilter == "All" || lead.source == sourceFilter

        matchesSearch && matchesStatus && matchesTemp && matchesSource
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Search & Control Header Row
        Card(
            shape = RoundedCornerShape(0.dp, 0.dp, 24.dp, 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name, loc, notes...", fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    IconButton(
                        onClick = { expandedFilters = !expandedFilters },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (expandedFilters) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Icon(imageVector = Icons.Default.FilterList, contentDescription = "Filters")
                    }
                }

                AnimatedVisibility(visible = expandedFilters) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .fillMaxWidth()
                    ) {
                        // Temp Filter
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Priority:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(64.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(
                                    selected = tempFilter == "All",
                                    onClick = { tempFilter = "All" },
                                    label = { Text("All", fontSize = 11.sp) }
                                )
                                temperatures.forEach { temp ->
                                    FilterChip(
                                        selected = tempFilter == temp,
                                        onClick = { tempFilter = temp },
                                        label = { Text(temp, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }

                        // Status Filter
                        Column {
                            Text("Status:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                FilterChip(
                                    selected = statusFilter == "All",
                                    onClick = { statusFilter = "All" },
                                    label = { Text("All", fontSize = 11.sp) }
                                )
                                statuses.forEach { stat ->
                                    FilterChip(
                                        selected = statusFilter == stat,
                                        onClick = { statusFilter = stat },
                                        label = { Text(stat, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }

                        // Source Filter
                        Column {
                            Text("Ad Channel:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                FilterChip(
                                    selected = sourceFilter == "All",
                                    onClick = { sourceFilter = "All" },
                                    label = { Text("All", fontSize = 11.sp) }
                                )
                                sourcesList.forEach { src ->
                                    FilterChip(
                                        selected = sourceFilter == src,
                                        onClick = { sourceFilter = src },
                                        label = { Text(src, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }

                        // Reset button
                        TextButton(
                            onClick = {
                                statusFilter = "All"
                                tempFilter = "All"
                                sourceFilter = "All"
                                searchQuery = ""
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Reset Filters")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Manual & Webhook short launches
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { showAddLeadDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Manual", style = MaterialTheme.typography.titleSmall)
                    }

                    Button(
                        onClick = { showWebhookDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC026D3)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Web Inbound", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }

        // Leads list container
        if (filteredLeads.isEmpty()) {
            EmptyStateView(
                title = "No leads matching criteria",
                subtitle = "Expand search filters, add manual records, or trigger webhook simulation.",
                icon = Icons.Default.PeopleOutline,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredLeads) { lead ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLeadDetail = lead },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Side Initials Avatar
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (lead.temperature) {
                                            "Hot" -> Color(0xFFFEE2E2)
                                            "Warm" -> Color(0xFFFEF3C7)
                                            else -> Color(0xFFDBEAFE)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lead.fullName.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (lead.temperature) {
                                        "Hot" -> Color(0xFFEF4444)
                                        "Warm" -> Color(0xFFF59E0B)
                                        else -> Color(0xFF3B82F6)
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = lead.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    TemperatureBadge(lead.temperature)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SourceBadge(lead.source)
                                    Text(
                                        text = lead.preferredLocation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = lead.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    StatusBadge(lead.status)
                                    Text(
                                        text = "Agent: ${lead.assignedAgentName ?: "Unassigned"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Detail Sheet
    if (selectedLeadDetail != null) {
        val lead = selectedLeadDetail!!
        
        // Find Recommended Properties (Match criteria: budget covers & type matches)
        val recommendedProperties = properties.filter { prop ->
            prop.propertyType == lead.propertyType && prop.price <= lead.budgetMax
        }

        // Timeline events
        val leadActivities = activities.filter { it.leadId == lead.id }
        val leadCalls = callLogs.filter { it.leadId == lead.id }

        AlertDialog(
            onDismissRequest = { selectedLeadDetail = null },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedLeadDetail = null }) {
                    Text("Close Panel")
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Lead Profile: ${lead.fullName}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    TemperatureBadge(lead.temperature)
                }
            },
            text = {
                var notesInput by remember { mutableStateOf("") }
                var activeTimelineTab by remember { mutableStateOf("Timeline") } // Timeline, Operations, Recommended

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(500.dp)
                ) {
                    // Lead Core details block
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Phone: ${lead.phone}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Icon(Icons.Default.Email, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Email: ${lead.email}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccountBalanceWallet, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val formattedMin = "%.1f L".format(lead.budgetMin.toDouble() / 100000.0)
                                    val formattedMax = "%.1f L".format(lead.budgetMax.toDouble() / 100000.0)
                                    Text("Req: ${lead.propertyType} at ${lead.preferredLocation} [Budget: $formattedMin - $formattedMax]", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    // Direct action panels
                    item {
                        Column {
                            Text("Bridging Operations", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Twilio Call
                                Button(
                                    onClick = { 
                                        onTriggerCallBridge(lead)
                                        selectedLeadDetail = null // Dismiss sheet to reveal bridge animation!
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Dial Call", fontSize = 11.sp)
                                }

                                // Quick WA
                                Button(
                                    onClick = {
                                        val tmpl = "Hi ${lead.fullName}, just checking if you had a chance to review properties in ${lead.preferredLocation}?"
                                        onSendFollowUp(lead, "WhatsApp", tmpl)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Message, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", fontSize = 11.sp)
                                }

                                // Quick SMS
                                Button(
                                    onClick = {
                                        val tmpl = "Hi ${lead.fullName}, are you available for a quick call today?"
                                        onSendFollowUp(lead, "SMS", tmpl)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Sms, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SMS", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // Status editor & Note Adder
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Updates Control", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            
                            // Change lead Status
                            var showStatusSelector by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { showStatusSelector = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Change Status (Current: ${lead.status})")
                                }
                                DropdownMenu(
                                    expanded = showStatusSelector,
                                    onDismissRequest = { showStatusSelector = false }
                                ) {
                                    statuses.forEach { stat ->
                                        DropdownMenuItem(
                                            text = { Text(stat) },
                                            onClick = {
                                                onUpdateStatus(lead, stat)
                                                selectedLeadDetail = lead.copy(status = stat)
                                                showStatusSelector = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Add Note note input field
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = notesInput,
                                    onValueChange = { notesInput = it },
                                    placeholder = { Text("Type custom interaction notes...", fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (notesInput.isNotEmpty()) {
                                            onAddNote(lead, notesInput)
                                            notesInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Save")
                                }
                            }
                        }
                    }

                    // TabLayout for Detail tabs
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("Timeline", "Recommended Match").forEach { tab ->
                                OutlinedButton(
                                    onClick = { activeTimelineTab = tab },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (activeTimelineTab == tab) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(tab, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (activeTimelineTab == "Timeline") {
                        // Merged timelines
                        if (leadActivities.isEmpty() && leadCalls.isEmpty()) {
                            item {
                                Text("No operations recorded for ${lead.fullName}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        } else {
                            items(leadActivities) { act ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.5.dp, Color.LightGray),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text(act.actionType, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(android.text.format.DateFormat.format("hh:mm a, MMM dd", act.timestamp).toString(), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(act.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    } else {
                        // Recommended match listings
                        if (recommendedProperties.isEmpty()) {
                            item {
                                Text("No properties fit the budget and type requirement of ${lead.fullName} currently.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        } else {
                            items(recommendedProperties) { prop ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.5.dp, Color.LightGray),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        AsyncImage(
                                            model = prop.imageUrls.split("|").firstOrNull(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prop.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            val lakhs = prop.price.toDouble() / 100000.0
                                            Text("Price: %.1f L | Location: ${prop.location}".format(lakhs), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Column {
                                            IconButton(
                                                onClick = { onShareProperty(lead, prop, "WhatsApp") }
                                            ) {
                                                Icon(Icons.Default.Share, null, tint = Color(0xFF0D9488), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    // Manual Lead Addition Dialog
    if (showAddLeadDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("Manual") }
        var type by remember { mutableStateOf("Apartment") }
        var budgetMax by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddLeadDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotEmpty() && phone.isNotEmpty()) {
                            val max = budgetMax.toLongOrNull() ?: 12000000L
                            onAddLead(name, phone, email, source, type, max / 2, max, location, notes)
                            showAddLeadDialog = false
                        }
                    }
                ) {
                    Text("Add Lead")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLeadDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Add Manual Lead") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            var exp by remember { mutableStateOf(false) }
                            OutlinedButton(onClick = { exp = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Source: $source", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            DropdownMenu(expanded = exp, onDismissRequest = { exp = false }) {
                                sourcesList.forEach { src ->
                                    DropdownMenuItem(text = { Text(src) }, onClick = { source = src; exp = false })
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            var exp by remember { mutableStateOf(false) }
                            OutlinedButton(onClick = { exp = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Type: $type", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            DropdownMenu(expanded = exp, onDismissRequest = { exp = false }) {
                                listOf("Apartment", "Villa", "Plot", "Commercial", "Rental").forEach { tp ->
                                    DropdownMenuItem(text = { Text(tp) }, onClick = { type = tp; exp = false })
                                }
                            }
                        }
                    }

                    OutlinedTextField(value = budgetMax, onValueChange = { budgetMax = it }, label = { Text("Price Cap Range (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Preferred Location Sector") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Requirement Description") }, modifier = Modifier.fillMaxWidth())
                }
            }
        )
    }

    // Webhook simulation Dialog
    if (showWebhookDialog) {
        var whName by remember { mutableStateOf("Rahul Sharma") }
        var whPhone by remember { mutableStateOf("+919812739218") }
        var whEmail by remember { mutableStateOf("rahul@example.com") }
        var whSource by remember { mutableStateOf("36 Acre") }
        var whPropertyType by remember { mutableStateOf("Apartment") }
        var whBudgetMin by remember { mutableStateOf("7500000") }
        var whBudgetMax by remember { mutableStateOf("12000000") }
        var whLocation by remember { mutableStateOf("Gurgaon") }
        var whNotes by remember { mutableStateOf("Looking for 3BHK near Golf Course Road") }

        AlertDialog(
            onDismissRequest = { 
                showWebhookDialog = false
                onResetWebhookLog()
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSimulateWebhook(
                            whName,
                            whPhone,
                            whEmail,
                            whSource,
                            whPropertyType,
                            whBudgetMin.toLongOrNull() ?: 7500000L,
                            whBudgetMax.toLongOrNull() ?: 12000000L,
                            whLocation,
                            whNotes
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC026D3)),
                    enabled = !isWebhookRunning
                ) {
                    if (isWebhookRunning) Text("Injecting...") else Text("Inject Ingest POST")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showWebhookDialog = false
                        onResetWebhookLog()
                    },
                    enabled = !isWebhookRunning
                ) {
                    Text("Close")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Code, null, tint = Color(0xFFC026D3))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("API Inbound Endpoint Simulator")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Endpoint: POST /api/webhooks/leads", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    
                    if (webhookMessage != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = webhookMessage!!,
                                color = Color(0xFF22C55E),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    OutlinedTextField(value = whName, onValueChange = { whName = it }, label = { Text("payload.fullName") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = whPhone, onValueChange = { whPhone = it }, label = { Text("payload.phone") }, modifier = Modifier.fillMaxWidth())
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = whSource, onValueChange = { whSource = it }, label = { Text("payload.source") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = whPropertyType, onValueChange = { whPropertyType = it }, label = { Text("payload.propertyType") }, modifier = Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = whBudgetMin, onValueChange = { whBudgetMin = it }, label = { Text("payload.budgetMin") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = whBudgetMax, onValueChange = { whBudgetMax = it }, label = { Text("payload.budgetMax") }, modifier = Modifier.weight(1f))
                    }

                    OutlinedTextField(value = whLocation, onValueChange = { whLocation = it }, label = { Text("payload.preferredLocation") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = whNotes, onValueChange = { whNotes = it }, label = { Text("payload.notes") }, modifier = Modifier.fillMaxWidth())
                }
            }
        )
    }
}
