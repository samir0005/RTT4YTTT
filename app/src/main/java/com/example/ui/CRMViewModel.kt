package com.example.ui

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class CRMViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.crmDao()

    // --- Core Database Flows ---
    val leads: StateFlow<List<Lead>> = dao.getAllLeadsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val properties: StateFlow<List<Property>> = dao.getAllPropertiesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callLogs: StateFlow<List<CallLog>> = dao.getAllCallLogsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followUps: StateFlow<List<FollowUp>> = dao.getAllFollowUpsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendances: StateFlow<List<Attendance>> = dao.getAllAttendancesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val socialPosts: StateFlow<List<SocialPost>> = dao.getAllSocialPostsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activityLogs: StateFlow<List<ActivityLog>> = dao.getAllActivityLogsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profiles: StateFlow<List<UserProfile>> = dao.getAllUserProfilesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active UI Config States ---
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _settings = MutableStateFlow(CRMSettings())
    val settings: StateFlow<CRMSettings> = _settings.asStateFlow()

    // --- Call Bridge Progress Tracker ---
    private val _isCallBridgeActive = MutableStateFlow(false)
    val isCallBridgeActive: StateFlow<Boolean> = _isCallBridgeActive.asStateFlow()

    private val _currentCallBridgeSteps = MutableStateFlow<List<CallSessionStep>>(emptyList())
    val currentCallBridgeSteps: StateFlow<List<CallSessionStep>> = _currentCallBridgeSteps.asStateFlow()

    private val _activeCallLead = MutableStateFlow<Lead?>(null)
    val activeCallLead: StateFlow<Lead?> = _activeCallLead.asStateFlow()

    // --- Webhook Simulation Monitor ---
    private val _isWebhookRunning = MutableStateFlow(false)
    val isWebhookRunning: StateFlow<Boolean> = _isWebhookRunning.asStateFlow()

    private val _webhookOutcomeMessage = MutableStateFlow<String?>(null)
    val webhookOutcomeMessage: StateFlow<String?> = _webhookOutcomeMessage.asStateFlow()

    // --- In-App Notifications ---
    private val _inAppNotification = MutableStateFlow<String?>(null)
    val inAppNotification: StateFlow<String?> = _inAppNotification.asStateFlow()

    init {
        // Initialize Seeding and Settings Loading
        viewModelScope.launch {
            // Seed DB if empty
            DatabaseSeed.seedDatabaseFlowIfEmpty(dao)
            
            // Load custom CRM Settings
            val activeSettings = CRMSettings.loadFromPreferences(getApplication())
            _settings.value = activeSettings

            // Load a default user profile to start session
            val list = dao.getAllUserProfiles()
            if (list.isNotEmpty()) {
                // Set first user, usually admin or agent
                _currentUser.value = list.firstOrNull { it.role == "Admin" } ?: list.first()
            }
        }
    }

    // --- Method 1: Authentication & Role Swapper ---
    fun switchUserSession(profile: UserProfile) {
        _currentUser.value = profile
        triggerNotification("Switched session to ${profile.name} (${profile.role})")
    }

    // --- Method 2: Global Configuration Manager ---
    fun saveSettings(newSettings: CRMSettings) {
        _settings.value = newSettings
        newSettings.saveToPreferences(getApplication())
        triggerNotification("Integrations configuration saved successfully!")
    }

    // --- Method 3: Live Lead Addition ---
    fun addManualLead(
        fullName: String,
        phone: String,
        email: String,
        source: String,
        propertyType: String,
        budgetMin: Long,
        budgetMax: Long,
        preferredLocation: String,
        notes: String
    ) {
        viewModelScope.launch {
            val nextAgent = LeadAssignmentService.assignNextAgentRoundRobin(dao.getAllUserProfiles(), leads.value)
            val lead = Lead(
                fullName = fullName,
                phone = phone,
                email = email,
                source = source,
                propertyType = propertyType,
                budgetMin = budgetMin,
                budgetMax = budgetMax,
                preferredLocation = preferredLocation,
                status = "New",
                temperature = "Warm",
                assignedAgentId = nextAgent?.id,
                assignedAgentName = nextAgent?.name,
                notes = notes,
                nextFollowUpDate = System.currentTimeMillis() + 86400000 // default next day follow up
            )

            val leadId = dao.insertLead(lead)
            
            dao.insertActivityLog(
                ActivityLog(
                    leadId = leadId,
                    leadName = fullName,
                    propertyId = null,
                    userId = _currentUser.value?.id ?: 1L,
                    userName = _currentUser.value?.name ?: "System",
                    actionType = "LEAD_CREATED",
                    description = "Lead added manually and assigned automatically to ${nextAgent?.name ?: "No Agent available"}"
                )
            )

            triggerNotification("Lead $fullName created! Assigned to ${nextAgent?.name ?: "Unassigned"}")

            // Auto trigger call-bridge flow because a new lead entered the CRM!
            if (nextAgent != null) {
                triggerTwilioCallBridge(lead.copy(id = leadId))
            }
        }
    }

    // --- Method 4: Simulate Inbound Webhooks ---
    fun simulateWebhookInboundPayload(
        fullName: String,
        phone: String,
        email: String,
        source: String,
        propertyType: String,
        budgetMin: Long,
        budgetMax: Long,
        preferredLocation: String,
        notes: String
    ) {
        viewModelScope.launch {
            _isWebhookRunning.value = true
            _webhookOutcomeMessage.value = "Webhook active: Parsing external payload..."
            kotlinx.coroutines.delay(1000)

            val allProfiles = dao.getAllUserProfiles()
            val nextAgent = LeadAssignmentService.assignNextAgentRoundRobin(allProfiles, leads.value)
            
            val payloadLead = Lead(
                fullName = fullName,
                phone = phone,
                email = email,
                source = source,
                propertyType = propertyType,
                budgetMin = budgetMin,
                budgetMax = budgetMax,
                preferredLocation = preferredLocation,
                status = "New",
                temperature = "Hot", // webhook inbound are hot leads
                assignedAgentId = nextAgent?.id,
                assignedAgentName = nextAgent?.name,
                notes = "$notes (Ingested via Webhook ID: ef_${UUID.randomUUID().toString().take(6)})",
                nextFollowUpDate = System.currentTimeMillis() + 43200000 // 12 hours check
            )

            val newId = dao.insertLead(payloadLead)
            
            dao.insertActivityLog(
                ActivityLog(
                    leadId = newId,
                    leadName = fullName,
                    propertyId = null,
                    userId = 0L,
                    userName = "Webhook Intake Server",
                    actionType = "LEAD_CREATED",
                    description = "Inbound Webhook matching secret key successfully validated. Round-robin auto-assigned to ${nextAgent?.name ?: "Agent Queue"}"
                )
            )

            _webhookOutcomeMessage.value = "Lead Ingested successfully!\nName: $fullName\nAssigned to: ${nextAgent?.name ?: "None"}\nWebhook Action: Outbound Calling Automation Triggered!"
            _isWebhookRunning.value = false
            triggerNotification("New Webhook Inbound: $fullName assigned to ${nextAgent?.name}")

            // Trigger instant Twilio bridge
            if (nextAgent != null) {
                triggerTwilioCallBridge(payloadLead.copy(id = newId), overrideAgent = nextAgent)
            }
        }
    }

    fun resetWebhookLog() {
        _webhookOutcomeMessage.value = null
    }

    // --- Method 5: Twilio Call-Bridge Automation State Machine ---
    fun triggerTwilioCallBridge(lead: Lead, overrideAgent: UserProfile? = null) {
        viewModelScope.launch {
            if (_isCallBridgeActive.value) {
                Toast.makeText(getApplication(), "Another call bridge is Active. Wait for completion.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            _activeCallLead.value = lead
            _isCallBridgeActive.value = true
            _currentCallBridgeSteps.value = emptyList()

            // Fetch the assigned agent info
            val agent = overrideAgent ?: if (lead.assignedAgentId != null) {
                dao.getUserProfileById(lead.assignedAgentId)
            } else {
                null
            } ?: dao.getAllUserProfiles().firstOrNull { it.role == "Sales Agent" } ?: _currentUser.value ?: return@launch

            val result = CallService.simulateInstantCallBridge(
                lead = lead,
                agent = agent,
                isDryRun = true, // Force visual simulation mode
                onStepUpdate = { step ->
                    _currentCallBridgeSteps.value = _currentCallBridgeSteps.value + step
                }
            )

            // Save call logs to Room database
            val callLog = CallLog(
                leadId = lead.id,
                leadName = lead.fullName,
                agentId = agent.id,
                agentName = agent.name,
                callSid = result.callSid,
                conferenceSid = result.conferenceSid,
                status = "Completed",
                duration = result.duration,
                recordingUrl = "https://api.twilio.com/recordings/REC_${result.callSid}",
                startedAt = System.currentTimeMillis() - (result.duration * 1000),
                endedAt = System.currentTimeMillis(),
                outcome = result.outcome
            )

            dao.insertCallLog(callLog)

            // Update lead status to Contacted automatically
            val updatedLead = lead.copy(
                status = "Contacted",
                lastContactedDate = System.currentTimeMillis()
            )
            dao.updateLead(updatedLead)

            // Logging activity on timeline
            dao.insertActivityLog(
                ActivityLog(
                    leadId = lead.id,
                    leadName = lead.fullName,
                    propertyId = null,
                    userId = agent.id,
                    userName = agent.name,
                    actionType = "CALL_BRIDGED",
                    description = "Call bridge completed successfully using Twilio. Bridge Duration: ${result.duration}s. Status code resolved with outcome of simulated contact."
                )
            )

            triggerNotification("Call bridge finished with ${lead.fullName}. Status changed to Contacted.")
        }
    }

    fun dismissCallBridgePane() {
        _isCallBridgeActive.value = false
        _activeCallLead.value = null
        _currentCallBridgeSteps.value = emptyList()
    }

    // --- Method 6: Lead Deletions & Status Updates ---
    fun deleteLead(leadId: Long, leadName: String) {
        viewModelScope.launch {
            dao.deleteLeadById(leadId)
            triggerNotification("Lead $leadName deleted.")
        }
    }

    fun updateLeadStatus(lead: Lead, newStatus: String) {
        viewModelScope.launch {
            val updated = lead.copy(status = newStatus)
            dao.updateLead(updated)
            dao.insertActivityLog(
                ActivityLog(
                    leadId = lead.id,
                    leadName = lead.fullName,
                    propertyId = null,
                    userId = _currentUser.value?.id ?: 1L,
                    userName = _currentUser.value?.name ?: "Agent",
                    actionType = "STATUS_CHANGED",
                    description = "Lead status updated of ${lead.fullName} to $newStatus."
                )
            )
            triggerNotification("${lead.fullName} status updated to $newStatus")
        }
    }

    fun updateLeadFollowUpDate(lead: Lead, nextDate: Long) {
        viewModelScope.launch {
            val updated = lead.copy(nextFollowUpDate = nextDate)
            dao.updateLead(updated)
            triggerNotification("Scheduled follow up check for ${lead.fullName}.")
        }
    }

    fun addLeadQuickNotes(lead: Lead, typedNote: String) {
        viewModelScope.launch {
            val updated = lead.copy(notes = lead.notes + "\n--- Note on " + android.text.format.DateFormat.format("MMM dd, yyyy", System.currentTimeMillis()) + ": " + typedNote)
            dao.updateLead(updated)
            dao.insertActivityLog(
                ActivityLog(
                    leadId = lead.id,
                    leadName = lead.fullName,
                    propertyId = null,
                    userId = _currentUser.value?.id ?: 1L,
                    userName = _currentUser.value?.name ?: "Agent",
                    actionType = "STATUS_CHANGED",
                    description = "Added custom notes: \"$typedNote\""
                )
            )
            triggerNotification("Notes appended successfully.")
        }
    }

    // --- Method 7: One-Click Property Detail Sharer via App Adapters ---
    fun sharePropertyDetails(lead: Lead, property: Property, shareMethod: String) {
        viewModelScope.launch {
            val textContent = PropertyShareService.makeShareTemplate(lead.fullName, property)
            val res = MessageService.sendTemplateMessage(
                lead = lead,
                type = shareMethod,
                templateText = textContent,
                senderNumber = _settings.value.whatsappSenderNumber,
                isDryRun = true
            )

            // Log follow-up task as complete or add trace to Lead Timeline
            dao.insertActivityLog(
                ActivityLog(
                    leadId = lead.id,
                    leadName = lead.fullName,
                    propertyId = property.id,
                    userId = _currentUser.value?.id ?: 1L,
                    userName = _currentUser.value?.name ?: "Agent",
                    actionType = "PROPERTY_SHARED",
                    description = "Shared details of '${property.title}' via $shareMethod. Generated Link: ${PropertyShareService.getPublicShareLink(property.id)}"
                )
            )

            triggerNotification("Property details shared via $shareMethod!")
        }
    }

    // --- Method 8: One-Click Follow-Up Action Triggers ---
    fun performOneClickFollowUpMessage(lead: Lead, method: String, templateTxt: String, targetFollowUp: FollowUp? = null) {
        viewModelScope.launch {
            val senderVal = if (method == "WhatsApp") _settings.value.whatsappSenderNumber else _settings.value.twilioPhoneNumber
            val res = MessageService.sendTemplateMessage(
                lead = lead,
                type = method,
                templateText = templateTxt,
                senderNumber = senderVal,
                isDryRun = true
            )

            if (targetFollowUp != null) {
                // Mark existing task complete
                dao.updateFollowUp(targetFollowUp.copy(status = "Completed"))
            }

            // Write follow up log
            dao.insertActivityLog(
                ActivityLog(
                    leadId = lead.id,
                    leadName = lead.fullName,
                    propertyId = null,
                    userId = _currentUser.value?.id ?: 1L,
                    userName = _currentUser.value?.name ?: "Agent",
                    actionType = "FOLLOW_UP_COMPLETED",
                    description = "Completed $method follow-up for ${lead.fullName}. Sent: \"$templateTxt\""
                )
            )

            // Log a completed follow up in table if not already exist
            if (targetFollowUp == null) {
                dao.insertFollowUp(
                    FollowUp(
                        leadId = lead.id,
                        leadName = lead.fullName,
                        agentId = _currentUser.value?.id ?: 1L,
                        agentName = _currentUser.value?.name ?: "Agent",
                        method = method,
                        templateText = templateTxt,
                        status = "Completed",
                        scheduledTime = System.currentTimeMillis()
                    )
                )
            }

            triggerNotification("Follow up sent via $method!")
        }
    }

    fun addNewScheduleFollowUp(lead: Lead, method: String, template: String, timeOffsetDays: Int) {
        viewModelScope.launch {
            val scheduleTime = System.currentTimeMillis() + (timeOffsetDays * 86400000L)
            dao.insertFollowUp(
                FollowUp(
                    leadId = lead.id,
                    leadName = lead.fullName,
                    agentId = _currentUser.value?.id ?: 1L,
                    agentName = _currentUser.value?.name ?: "Agent",
                    method = method,
                    templateText = template,
                    status = "Pending",
                    scheduledTime = scheduleTime
                )
            )
            
            // Also update next Follow Up date in lead entity
            dao.updateLead(lead.copy(nextFollowUpDate = scheduleTime))

            triggerNotification("New $method check-in scheduled for ${lead.fullName}.")
        }
    }

    fun snoozeFollowUp(followUp: FollowUp) {
        viewModelScope.launch {
            val snoozedTime = followUp.scheduledTime + 86400000L // snooze 1 day
            dao.updateFollowUp(followUp.copy(scheduledTime = snoozedTime, status = "Snoozed"))
            triggerNotification("Snoozed follow-up task 24 hours.")
        }
    }

    // --- Method 9: Property Creator / Editor ---
    fun addNewProperty(
        title: String,
        location: String,
        address: String,
        propertyType: String,
        price: Long,
        size: String,
        bedrooms: Int,
        bathrooms: Int,
        floor: Int,
        furniture: String,
        desc: String,
        amenitiesCommas: String,
        imagePipes: String
    ) {
        viewModelScope.launch {
            val p = Property(
                title = title,
                location = location,
                address = address,
                propertyType = propertyType,
                price = price,
                size = size,
                bedrooms = bedrooms,
                bathrooms = bathrooms,
                floor = floor,
                furnishingStatus = furniture,
                availabilityStatus = "Available",
                description = desc,
                amenities = amenitiesCommas,
                imageUrls = imagePipes.ifEmpty { "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600&auto=format&fit=crop" }
            )

            dao.insertProperty(p)
            triggerNotification("Property '$title' successfully listed in inventory!")
        }
    }

    fun deleteProperty(propertyId: Long, propertyTitle: String) {
        viewModelScope.launch {
            dao.deletePropertyById(propertyId)
            triggerNotification("Property $propertyTitle removed.")
        }
    }

    // --- Method 10: Attendance Punch System with GPS Location coordinates ---
    fun performEmployeeCheckIn(latitude: Double, longitude: Double, enteredNotes: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            
            val checkTime = System.currentTimeMillis()
            val status = "Checked-In"
            
            val att = Attendance(
                userId = user.id,
                userName = user.name,
                checkInTime = checkTime,
                checkOutTime = null,
                checkInLatitude = latitude,
                checkInLongitude = longitude,
                checkOutLatitude = null,
                checkOutLongitude = null,
                status = status,
                notes = enteredNotes.ifEmpty { "Checked in coordinates logged successfully." }
            )

            dao.insertAttendance(att)

            dao.insertActivityLog(
                ActivityLog(
                    leadId = null,
                    propertyId = null,
                    userId = user.id,
                    userName = user.name,
                    actionType = "ATTENDANCE_CHECK_IN",
                    description = "Employee checked in successfully. GPS Log: Lat: $latitude, Long: $longitude"
                )
            )

            triggerNotification("Punch In registered for ${user.name}!")
        }
    }

    fun performEmployeeCheckOut(leftNotes: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val lastAttendance = dao.getLastAttendanceForUser(user.id)
            if (lastAttendance == null || lastAttendance.checkOutTime != null) {
                Toast.makeText(getApplication(), "Active check-in records not found.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val updatedAttendance = lastAttendance.copy(
                checkOutTime = System.currentTimeMillis(),
                checkOutLatitude = lastAttendance.checkInLatitude + 0.001, // offset
                checkOutLongitude = lastAttendance.checkInLongitude - 0.001,
                status = "Completed",
                notes = lastAttendance.notes + "\n--- Check-out notes: " + leftNotes
            )

            dao.updateAttendance(updatedAttendance)

            dao.insertActivityLog(
                ActivityLog(
                    leadId = null,
                    propertyId = null,
                    userId = user.id,
                    userName = user.name,
                    actionType = "ATTENDANCE_CHECK_IN",
                    description = "Employee registers Check-Out. Completed duty log."
                )
            )

            triggerNotification("Punch Out completed! Thanks for checking in.")
        }
    }

    // --- Method 11: Create Social Media Posts / AI Captioneer ---
    fun addSocialPostItem(
        postType: String,
        caption: String,
        scheduledDate: Long,
        notes: String
    ) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val draft = SocialPost(
                contentCalendarDate = scheduledDate,
                postType = postType,
                caption = caption,
                mediaUrl = "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600&auto=format&fit=crop", // default stock placeholder
                status = "Scheduled",
                scheduledTime = scheduledDate,
                assignedMemberId = user.id,
                assignedMemberName = user.name,
                notes = notes
            )

            dao.insertSocialPost(draft)
            triggerNotification("Social Media planned item added to schedule calendar!")
        }
    }

    fun triggerAICaptionGeneration(
        postType: String,
        propertyTitle: String,
        propertyLocation: String,
        onGenerated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val apiKey = _settings.value.openaiApiKey
            val textText = SocialPostService.generateAICaption(
                postType = postType,
                propertyTitle = propertyTitle,
                propertyLocation = propertyLocation,
                apiKey = apiKey
            )
            onGenerated(textText)
        }
    }

    // --- Notification Helpers ---
    private fun triggerNotification(text: String) {
        _inAppNotification.value = text
        // Automatically hide in-app banner after 4 seconds
        viewModelScope.launch {
            kotlinx.coroutines.delay(4000)
            if (_inAppNotification.value == text) {
                _inAppNotification.value = null
            }
        }
    }

    fun clearInAppNotification() {
        _inAppNotification.value = null
    }
}
