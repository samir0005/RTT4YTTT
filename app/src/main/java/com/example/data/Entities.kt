package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val role: String, // Admin, Sales Manager, Sales Agent, Field Executive, Social Media Manager
    val organizationName: String = "EstateFlow HQ"
)

@Entity(tableName = "leads")
data class Lead(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    val email: String,
    val source: String, // 36 Acre, MagicBricks, Housing, Facebook, Instagram, Website, Referral, Manual, Other
    val propertyType: String, // Apartment, Villa, Plot, Commercial, Rental
    val budgetMin: Long,
    val budgetMax: Long,
    val preferredLocation: String,
    val status: String, // New, Contacted, Interested, Site Visit Scheduled, Negotiation, Won, Lost, Not Responding
    val temperature: String, // Cold, Warm, Hot
    val assignedAgentId: Long?,
    val assignedAgentName: String? = null,
    val notes: String,
    val nextFollowUpDate: Long?,
    val createdDate: Long = System.currentTimeMillis(),
    val lastContactedDate: Long? = null
)

@Entity(tableName = "properties")
data class Property(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val location: String,
    val address: String,
    val propertyType: String, // Apartment, Villa, Plot, Commercial, Rental
    val price: Long,
    val size: String,
    val bedrooms: Int,
    val bathrooms: Int,
    val floor: Int,
    val furnishingStatus: String, // Furnished, Semi-Furnished, Unfurnished
    val availabilityStatus: String, // Available, Hold, Sold, Rented
    val description: String,
    val amenities: String, // Comma separated items
    val imageUrls: String, // Pipe separated URLs
    val documentUrls: String = "",
    val notes: String = "",
    val internalTags: String = ""
)

@Entity(tableName = "call_logs")
data class CallLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val leadId: Long,
    val leadName: String,
    val agentId: Long,
    val agentName: String,
    val callSid: String,
    val conferenceSid: String,
    val status: String, // Completed, Failed, Call Pending
    val duration: Int, // in seconds
    val recordingUrl: String,
    val startedAt: Long,
    val endedAt: Long,
    val outcome: String // Simulated Connected, Busy, No Answer etc.
)

@Entity(tableName = "follow_ups")
data class FollowUp(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val leadId: Long,
    val leadName: String,
    val agentId: Long,
    val agentName: String,
    val method: String, // WhatsApp, SMS, Email, Call
    val templateText: String,
    val status: String, // Pending, Completed, Snoozed
    val scheduledTime: Long,
    val notes: String = ""
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val checkInTime: Long,
    val checkOutTime: Long?,
    val checkInLatitude: Double,
    val checkInLongitude: Double,
    val checkOutLatitude: Double?,
    val checkOutLongitude: Double?,
    val status: String, // Checked-In, Completed, Late, Absent
    val notes: String,
    val selfieUrl: String? = null
)

@Entity(tableName = "social_posts")
data class SocialPost(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contentCalendarDate: Long,
    val postType: String, // Instagram Reel, Instagram Post, Facebook Post, Story, LinkedIn Post
    val caption: String,
    val mediaUrl: String,
    val status: String, // Idea, Draft, Scheduled, Published
    val scheduledTime: Long,
    val assignedMemberId: Long,
    val assignedMemberName: String,
    val notes: String = ""
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val leadId: Long?,
    val leadName: String? = null,
    val propertyId: Long?,
    val userId: Long,
    val userName: String,
    val actionType: String, // LEAD_CREATED, STATUS_CHANGED, CALL_BRIDGED, PROPERTY_SHARED, FOLLOW_UP_COMPLETED, ATTENDANCE_CHECK_IN
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
