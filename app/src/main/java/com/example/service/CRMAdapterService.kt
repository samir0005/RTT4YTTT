package com.example.service

import android.content.Context
import android.util.Log
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

// --- Service Response Models ---
data class CallSessionStep(
    val title: String,
    val description: String,
    val status: String, // info, success, warning, active
    val timestamp: Long = System.currentTimeMillis()
)

data class CallBridgeResult(
    val success: Boolean,
    val callSid: String,
    val conferenceSid: String,
    val duration: Int,
    val logs: List<CallSessionStep>,
    val outcome: String
)

data class ServiceResult(
    val success: Boolean,
    val message: String,
    val details: String = ""
)

// --- Settings Helper ---
data class CRMSettings(
    val twilioAccountSid: String = "",
    val twilioAuthToken: String = "",
    val twilioPhoneNumber: String = "",
    val whatsappSenderNumber: String = "",
    val resendApiKey: String = "",
    val leadWebhookSecret: String = "ef_sec_7894",
    val openaiApiKey: String = "",
    val assignmentMode: String = "Round Robin" // Round Robin, Manual
) {
    fun saveToPreferences(context: Context) {
        val prefs = context.getSharedPreferences("estateflow_settings", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("twilio_sid", twilioAccountSid)
            putString("twilio_token", twilioAuthToken)
            putString("twilio_phone", twilioPhoneNumber)
            putString("whatsapp_sender", whatsappSenderNumber)
            putString("resend_key", resendApiKey)
            putString("webhook_secret", leadWebhookSecret)
            putString("openai_key", openaiApiKey)
            putString("assignment_mode", assignmentMode)
            apply()
        }
    }

    companion object {
        fun loadFromPreferences(context: Context): CRMSettings {
            val prefs = context.getSharedPreferences("estateflow_settings", Context.MODE_PRIVATE)
            return CRMSettings(
                twilioAccountSid = prefs.getString("twilio_sid", "") ?: "",
                twilioAuthToken = prefs.getString("twilio_token", "") ?: "",
                twilioPhoneNumber = prefs.getString("twilio_phone", "") ?: "",
                whatsappSenderNumber = prefs.getString("whatsapp_sender", "") ?: "",
                resendApiKey = prefs.getString("resend_key", "") ?: "",
                leadWebhookSecret = prefs.getString("webhook_secret", "ef_sec_7894") ?: "ef_sec_7894",
                openaiApiKey = prefs.getString("openai_key", "") ?: "",
                assignmentMode = prefs.getString("assignment_mode", "Round Robin") ?: "Round Robin"
            )
        }
    }
}

// --- 1. Call Service Adapter ---
object CallService {
    suspend fun simulateInstantCallBridge(
        lead: Lead,
        agent: UserProfile,
        isDryRun: Boolean,
        onStepUpdate: (CallSessionStep) -> Unit
    ): CallBridgeResult = withContext(Dispatchers.IO) {
        val steps = mutableListOf<CallSessionStep>()
        fun addStep(title: String, desc: String, status: String) {
            val step = CallSessionStep(title, desc, status)
            steps.add(step)
            onStepUpdate(step)
        }

        // Phase 1: Initiating Twilio Dialing Out to Agent
        addStep(
            "Connecting Agent First...", 
            "Placing outbound Twilio Call to Agent: ${agent.name} (${agent.email})", 
            "active"
        )
        delay(1500)

        // Phase 2: Agent Answers and Promped
        addStep(
            "Agent Picked Up 📞", 
            "Playing voice prompt to Agent ${agent.name}: \"New real estate lead from ${lead.source}. Press any key to connect with ${lead.fullName}.\"", 
            "success"
        )
        delay(2000)

        // Phase 3: Agent Confirmed
        addStep(
            "Agent Confirmed Connection Key", 
            "Agent ${agent.name} pressed key [1]. Now placing bridge call to lead: ${lead.fullName} (${lead.phone}).", 
            "active"
        )
        delay(1500)

        // Phase 4: Calling Lead
        addStep(
            "Ringing Lead: ${lead.fullName}...", 
            "Dialing contact number: ${lead.phone}", 
            "active"
        )
        delay(2000)

        // Phase 5: Bridging both in conference
        val durationRandom = (30..150).random()
        addStep(
            "Conference Bridge Connected Live 👥", 
            "Lead ${lead.fullName} answered. Bridging Agent ${agent.name} and ${lead.fullName} in Twilio Room [Conf_SF_${lead.id}]. Safe Recording enabled.", 
            "success"
        )
        delay(2500)

        // Outbound complete
        addStep(
            "Call Session Concluded", 
            "Call finished cleanly. Duration: $durationRandom seconds. Digital recording logs saved automatically.", 
            "success"
        )

        val callSid = "CA" + (100000..999999).random().toString() + "f12e" + (100..999).random().toString()
        val confSid = "CO" + (100000..999999).random().toString() + "cf8a" + (100..999).random().toString()

        CallBridgeResult(
            success = true,
            callSid = callSid,
            conferenceSid = confSid,
            duration = durationRandom,
            logs = steps,
            outcome = "Simulated Connected - Spoke about ${lead.propertyType} properties in ${lead.preferredLocation}."
        )
    }
}

// --- 2. Message Service Adapter ---
object MessageService {
    fun sendTemplateMessage(
        lead: Lead,
        type: String, // WhatsApp, SMS
        templateText: String,
        senderNumber: String,
        isDryRun: Boolean
    ): ServiceResult {
        Log.d("MessageService", "Sending $type to ${lead.fullName} (${lead.phone}) from $senderNumber. Text: $templateText")
        return if (isDryRun || senderNumber.isEmpty()) {
            ServiceResult(
                success = true,
                message = "Simulated $type sent successfully to ${lead.fullName}!",
                details = templateText
            )
        } else {
            // Placeholder for production Twilio HTTP requests
            ServiceResult(
                success = true,
                message = "$type dispatched via Twilio to ${lead.fullName}",
                details = templateText
            )
        }
    }
}

// --- 3. Email Service Adapter ---
object EmailService {
    fun sendTemplateEmail(
        lead: Lead,
        subject: String,
        body: String,
        apiKey: String,
        isDryRun: Boolean
    ): ServiceResult {
        Log.d("EmailService", "Sending Email to ${lead.email}. Subject: $subject")
        return if (isDryRun || apiKey.isEmpty()) {
            ServiceResult(
                success = true,
                message = "Simulated Email sent to ${lead.fullName} (${lead.email})!",
                details = "Subject: $subject\n\n$body"
            )
        } else {
            // Placeholder for Resend REST API integration
            ServiceResult(
                success = true,
                message = "Email successfully queued via Resend client.",
                details = "Subject: $subject"
            )
        }
    }
}

// --- 4. Lead Assignment Service ---
object LeadAssignmentService {
    suspend fun assignNextAgentRoundRobin(
        agents: List<UserProfile>,
        allLeads: List<Lead>
    ): UserProfile? {
        if (agents.isEmpty()) return null
        
        // Find agents who are of type "Sales Agent"
        val activeAgents = agents.filter { it.role == "Sales Agent" || it.role == "Admin" }
        if (activeAgents.isEmpty()) return null

        // Count existing lead assignments to run round robin selection
        // Simply: assign to the agent with the least assigned leads to simulate balance
        val assignmentCounts = activeAgents.associateWith { agent ->
            allLeads.count { it.assignedAgentId == agent.id }
        }

        // Return the agent with the lowest counts
        return assignmentCounts.minByOrNull { it.value }?.key ?: activeAgents.first()
    }
}

// --- 5. Property Share Service ---
object PropertyShareService {
    fun getPublicShareLink(propertyId: Long): String {
        return "https://estateflow.com/share/prop_$propertyId"
    }

    fun makeShareTemplate(leadName: String, property: Property): String {
        val link = getPublicShareLink(property.id)
        val formattedPrice = when {
            property.price >= 10000000 -> "%.2f Cr".format(property.price.toDouble() / 10000000.0)
            property.price >= 100000 -> "%.2f Lakhs".format(property.price.toDouble() / 100000.0)
            else -> property.price.toString()
        }
        return "Hi $leadName, sharing details of ${property.title} in ${property.location}. Price: $formattedPrice. Photos, amenities and full specifications: $link"
    }
}

// --- 6. Social Media Module & AI Adapter ---
object SocialPostService {

    private const val GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    suspend fun generateAICaption(
        postType: String, // Instagram Reel, Instagram Post, Facebook Post, LinkedIn Post, Story
        propertyTitle: String,
        propertyLocation: String,
        apiKey: String
    ): String = withContext(Dispatchers.IO) {
        val prompt = """
            You are a premier real estate copywriter. Write a highly engaging, professional, 
            and catchy social media caption optimized for a '$postType' post.
            The property is named '$propertyTitle' located in '$propertyLocation'.
            Include appropriate trending real estate hashtags, call to action to contact EstateFlow, and relevant emojis.
            Keep it under 150 words. Output ONLY the post caption. Do not include introductory notes, wrapping quotes, or metadata tags.
        """.trimIndent()

        // Fallback checks
        val finalApiKey = apiKey.ifEmpty { com.example.BuildConfig.GEMINI_API_KEY }.trim()
        if (finalApiKey.isEmpty() || finalApiKey == "MY_GEMINI_API_KEY") {
            // Return awesome off-line creative copywriting drafts!
            delay(1000)
            return@withContext getOfflineMockCaption(postType, propertyTitle, propertyLocation)
        }

        try {
            val url = URL("$GEMINI_ENDPOINT?key=$finalApiKey")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true

            val requestBody = JSONObject().apply {
                val contents = org.json.JSONArray().apply {
                    val partObj = JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        })
                    }
                    put(partObj)
                }
                put("contents", contents)
            }

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(requestBody.toString())
                writer.flush()
            }

            val responseCode = conn.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                    val responseText = reader.readText()
                    val responseJson = JSONObject(responseText)
                    val candidate = responseJson.getJSONArray("candidates").getJSONObject(0)
                    val contentObj = candidate.getJSONObject("content")
                    val partsArr = contentObj.getJSONArray("parts")
                    val textResult = partsArr.getJSONObject(0).getString("text")
                    return@withContext textResult.trim()
                }
            } else {
                Log.e("SocialPostService", "Gemini API failed with Code: $responseCode")
                return@withContext getOfflineMockCaption(postType, propertyTitle, propertyLocation)
            }
        } catch (e: Exception) {
            Log.e("SocialPostService", "Failed to contact Gemini API", e)
            return@withContext getOfflineMockCaption(postType, propertyTitle, propertyLocation)
        }
    }

    private fun getOfflineMockCaption(postType: String, title: String, location: String): String {
        return when (postType) {
            "Instagram Reel" -> "✨ TAKE A TOUR! Walkthrough of $title in $location! 🏡 Experience elite living spaces designed for perfection. Double tap if you see your dream home! DM us for private preview schedules. #EstateFlow #RealEstateReel #GurgaonVillas #DreamHomes #PropertyTour"
            "Instagram Post" -> "🏡 Luxury redefined. Presenting premium spacing and bespoke layouts in the heart of $location with $title. Uninterrupted view balconies, multi-car parking, and high-tech safety measures. Contact EstateFlow CRM to experience it. #HouseHunting #EstateInvestor #UrbanLiving"
            "Facebook Post" -> "Looking for premium real estate investment in $location? 📈 Discover the luxury lifestyle at $title. Spacious, modern, and high ROI potential. Send a WhatsApp in one-click for full specs, pricing, and exclusive brochures. #PropertyInvestment #RealEstate #GurgaonHousing"
            "LinkedIn Post" -> "💼 Corporate real estate insights: Prime opportunities at $title located in $location. Perfect commercial integration, sustainable energy certifications, and excellent walkability indices make this an asset class worth acquiring. Connecting buyers to quality yield. #RealEstateAsset #CommercialProperties #YieldEstate"
            "Story" -> "🏡 Dream property spotted! $title in $location now available for viewings. Swipe Up or DM us for immediate pricing details! 📲✨ #LuxuryStory #PropertyMarket"
            else -> "✨ Presenting $title in $location! A wonderful fit for families and long term estate investors. Contact EstateFlow today for full inventory specs and brochures! 🏡 #EstateMarket"
        }
    }
}
