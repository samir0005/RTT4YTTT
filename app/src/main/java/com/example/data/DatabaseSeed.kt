package com.example.data

import android.util.Log

object DatabaseSeed {

    suspend fun seedDatabaseFlowIfEmpty(dao: CRMDao) {
        val existingUsers = dao.getAllUserProfiles()
        if (existingUsers.isNotEmpty()) {
            Log.d("DatabaseSeed", "Database already has data. Skipping seed.")
            return
        }

        Log.d("DatabaseSeed", "Seeding initial data into EstateFlow CRM Database...")

        // 1. Seed User Profiles (Roles)
        val adminId = dao.insertUserProfile(
            UserProfile(name = "Siddharth Mehta", email = "sid.mehta@estateflow.com", role = "Admin")
        )
        val managerId = dao.insertUserProfile(
            UserProfile(name = "Sanjay Singhal", email = "sanjay.s@estateflow.com", role = "Sales Manager")
        )
        val agent1Id = dao.insertUserProfile(
            UserProfile(name = "Aarav Patel", email = "aarav.patel@estateflow.com", role = "Sales Agent")
        )
        val agent2Id = dao.insertUserProfile(
            UserProfile(name = "Neha Sen", email = "neha.sen@estateflow.com", role = "Sales Agent")
        )
        val fieldId = dao.insertUserProfile(
            UserProfile(name = "Rahul Verma", email = "rahul.v@estateflow.com", role = "Field Executive")
        )
        val socialMgrId = dao.insertUserProfile(
            UserProfile(name = "Simran Kaur", email = "simran.k@estateflow.com", role = "Social Media Manager")
        )

        // 2. Seed 10 Realistic properties with high-quality free Unsplash photo links
        val p1 = dao.insertProperty(
            Property(
                title = "Eldorado Luxury 3BHK Penthouse",
                location = "Golf Course Road, Gurgaon",
                address = "Tower C, Eldorado Heights, Golf Course Road, Sector 54, Gurgaon",
                propertyType = "Apartment",
                price = 14500000, // 1.45 Cr
                size = "2250 sqft",
                bedrooms = 3,
                bathrooms = 3,
                floor = 18,
                furnishingStatus = "Furnished",
                availabilityStatus = "Available",
                description = "Stunning fully-furnished penthouse with expansive panoramic views of the master golf course. Features premium marble flooring, imported Italian fitments, modular smart kitchen, wrap-around balcony, and biometric access control.",
                amenities = "Swimming Pool, Gymnasium, Clubhouse, 24x7 Security, Badminton Court, Ev Charging",
                imageUrls = "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600&auto=format&fit=crop|https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=600&auto=format&fit=crop",
                internalTags = "Luxury, Ready to Move, High Floor"
            )
        )

        val p2 = dao.insertProperty(
            Property(
                title = "The Boulevard 4-Bedroom Villa",
                location = "Sohna Road, Gurgaon",
                address = "Villa 42, Boulevard Enclave, Sohna Road, Gurgaon",
                propertyType = "Villa",
                price = 28000000, // 2.8 Cr
                size = "4500 sqft",
                bedrooms = 4,
                bathrooms = 5,
                floor = 2,
                furnishingStatus = "Semi-Furnished",
                availabilityStatus = "Available",
                description = "Elegant duplex villa with double-height ceiling in drawing room, custom landscaped private lawn, modular bar kitchen, and private parking. Nestled in a premium gated family sanctuary.",
                amenities = "Private Lawn, Gated Community, Gymnasium, Amphitheatre, Cycling Track, Jogging Track",
                imageUrls = "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=600&auto=format&fit=crop|https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=600&auto=format&fit=crop",
                internalTags = "Hot Property, Modern Architecture"
            )
        )

        val p3 = dao.insertProperty(
            Property(
                title = "Signature Commercial Retail Hub",
                location = "Cyber City, Gurgaon",
                address = "Unit 102, Ground Floor, Signature Commercial Complex, DLF Phase 3, Gurgaon",
                propertyType = "Commercial",
                price = 39000000, // 3.9 Cr
                size = "1100 sqft",
                bedrooms = 0,
                bathrooms = 2,
                floor = 0,
                furnishingStatus = "Unfurnished",
                availabilityStatus = "Available",
                description = "High footfall primary double glass facade retail shop located right next to Cyber City landmark. Unrestricted visibility from main arterial corridor. Excellent multi-tenant asset class.",
                amenities = "Power Backup, Centrally Air Conditioned, High Speed Elevators, Valet Parking, Food Court Escalators",
                imageUrls = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=600&auto=format&fit=crop",
                internalTags = "High ROI, prime Location"
            )
        )

        val p4 = dao.insertProperty(
            Property(
                title = "Greenwood Eco Plots Phase II",
                location = "Sector 88, Gurgaon",
                address = "Plot No. 118, Greenwood Meadows, Sector 88, New Gurgaon",
                propertyType = "Plot",
                price = 8500000, // 85 Lakhs
                size = "250 sqyd",
                bedrooms = 0,
                bathrooms = 0,
                floor = 0,
                furnishingStatus = "Unfurnished",
                availabilityStatus = "Available",
                description = "Premium south-facing rectangular freehold residential plot located in a fast-developing neighborhood with ready water, underground electrics, and wide paved roads in place.",
                amenities = "Gated Entry, Outer Boundary Wall, Rainwater Harvesting, Wide Internal Roads, Children Play Park",
                imageUrls = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=600&auto=format&fit=crop",
                internalTags = "Freehold, Quick Sale"
            )
        )

        val p5 = dao.insertProperty(
            Property(
                title = "Skyline 2BHK Corporate Rental",
                location = "Sector 48, Gurgaon",
                address = "Flat 506, Tower 1, Skyline Residency, Sector 48, Gurgaon",
                propertyType = "Rental",
                price = 45000, // 45k/month
                size = "1250 sqft",
                bedrooms = 2,
                bathrooms = 2,
                floor = 5,
                furnishingStatus = "Furnished",
                availabilityStatus = "Available",
                description = "Fully functional rental apartments tailored for executive stays. Equipped with high-speed Wi-Fi structure, modular gas kitchen, washing laundry machine, refrigerator, smart TV.",
                amenities = "Gymnasium, High Speed Elevators, Piped Gas, Intercom, Reserved Underground Parking",
                imageUrls = "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=600&auto=format&fit=crop|https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=600&auto=format&fit=crop",
                internalTags = "Corporate Client, Monthly Rental"
            )
        )

        val p6 = dao.insertProperty(
            Property(
                title = "The Orchid Elite 3BHK",
                location = "Sector 67, Gurgaon",
                address = "Block F, Orchid Elite Residences, Sector 67, Gurgaon",
                propertyType = "Apartment",
                price = 11200000, // 1.12 Cr
                size = "1850  sqft",
                bedrooms = 3,
                bathrooms = 3,
                floor = 9,
                furnishingStatus = "Semi-Furnished",
                availabilityStatus = "Available",
                description = "Modern stylish apartment featuring customized false ceilings, modular modular kitchen cabinets, high-grade tiles, wooden floor master suite, and custom glass balcony windows.",
                amenities = "Power Backup, Clubhouse, Senior Citizen Pavilion, Cricket Practice Pitch, Swimming Pool",
                imageUrls = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=600&auto=format&fit=crop",
                internalTags = "Family Friendly, Park Facing"
            )
        )

        val p7 = dao.insertProperty(
            Property(
                title = "Royal Heritage Villa Plots",
                location = "Sector 112, Gurgaon",
                address = "Plot 67, Royal Heritage Enclave, Sector 112, Dwarka Expressway Road, Gurgaon",
                propertyType = "Plot",
                price = 19000000, // 1.9 Cr
                size = "320 sqyd",
                bedrooms = 0,
                bathrooms = 0,
                floor = 0,
                furnishingStatus = "Unfurnished",
                availabilityStatus = "Available",
                description = "Exclusive premium corner plot adjacent to Dwarka Expressway corner. Perfect for building custom multi-story luxury villas with independent stilt parkings.",
                amenities = "Dwarka Expressway Road Connectivity, Central Park View, High Security Boundary Walls, Jogging Track",
                imageUrls = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=600&auto=format&fit=crop",
                internalTags = "Premium Corner, High Growth Appreciates"
            )
        )

        val p8 = dao.insertProperty(
            Property(
                title = "Oasis Executive Suite 1BHK",
                location = "Golf Course Extension, Gurgaon",
                address = "Apt 201, Oasis Smart Towers, Sector 60, Gurgaon",
                propertyType = "Rental",
                price = 32000, // 32k/month
                size = "750 sqft",
                bedrooms = 1,
                bathrooms = 1,
                floor = 2,
                furnishingStatus = "Furnished",
                availabilityStatus = "Available",
                description = "Designer compact 1BHK rental apartment perfect for working professionals. Located right behind major world class software tech parks on Extension Road.",
                amenities = "Cafe At Lobby, Co-working Lounge, Infinity Swimming Pool, Laundromat, High Speed Elevators",
                imageUrls = "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=600&auto=format&fit=crop",
                internalTags = "Affordable Corporate, Minimal Maintenance"
            )
        )

        val p9 = dao.insertProperty(
            Property(
                title = "Cyber Heights Standard Office Space",
                location = "Udyog Vihar, Gurgaon",
                address = "Cabin Suite 404, Cyber Heights Commercial Park, Phase IV, Udyog Vihar, Gurgaon",
                propertyType = "Commercial",
                price = 12000000, // 1.2 Cr
                size = "800 sqft",
                bedrooms = 0,
                bathrooms = 1,
                floor = 4,
                furnishingStatus = "Semi-Furnished",
                availabilityStatus = "Available",
                description = "Sleek and efficient custom setup containing 10 workstations space, one executive cabin, a cozy 6-seater conference room, reception desk area, and dry pantry station.",
                amenities = "24x7 Central AC, CCTV Monitors, Cafeteria On Floor, Automated Fire Sprinklers, High Speed Lift",
                imageUrls = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=600&auto=format&fit=crop",
                internalTags = "Rental Yield Guarantee, Plug & Play"
            )
        )

        val p10 = dao.insertProperty(
            Property(
                title = "Secluded Hillcrest Sanctuary Villa",
                location = "Sohna Hills, Sohna",
                address = "Plot 6B, Golden Reserve Gated, Sohna Hills, Haryana",
                propertyType = "Villa",
                price = 42000000, // 4.2 Cr
                size = "6200 sqft",
                bedrooms = 5,
                bathrooms = 6,
                floor = 3,
                furnishingStatus = "Unfurnished",
                availabilityStatus = "Available",
                description = "Ultra high-end modern hillside architectural marvel. Surrounded by lush natural forest foliage, has private infinity cliff pool, private deck, glass observatory room, and 4 stilt parkings.",
                amenities = "Infinity Edge Pool, Gazebo, Solar Geyser Panels, Gym, Wine Cellar Room, Private Cinema Hall",
                imageUrls = "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=600&auto=format&fit=crop",
                internalTags = "Ultra Premium, Elite Landmark"
            )
        )

        // 3. Seed 20 Comprehensive leads from diverse sources and stages
        val leadsList = listOf(
            Lead(
                fullName = "Rahul Sharma",
                phone = "+919999999999",
                email = "rahul.sharma@gmail.com",
                source = "36 Acre",
                propertyType = "Apartment",
                budgetMin = 10000000,
                budgetMax = 15000000,
                preferredLocation = "Golf Course Road",
                status = "New",
                temperature = "Hot",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Received via webhook. Looking for modern 3BHK premium apartment with modular smart kitchen setups near Cyber City commute corridors.",
                nextFollowUpDate = System.currentTimeMillis() + 86400000,
                createdDate = System.currentTimeMillis() - 100000000
            ),
            Lead(
                fullName = "Aishwarya Iyer",
                phone = "+919876543210",
                email = "aishwarya.iyer@gmail.com",
                source = "MagicBricks",
                propertyType = "Villa",
                budgetMin = 25000000,
                budgetMax = 35000000,
                preferredLocation = "Sohna Road",
                status = "Site Visit Scheduled",
                temperature = "Hot",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Wants to visit The Boulevard Villa on Sunday 4:00 PM. Highly interested in the private lawn. Prefers secure gated parameters.",
                nextFollowUpDate = System.currentTimeMillis() + 43200000,
                createdDate = System.currentTimeMillis() - 200000000
            ),
            Lead(
                fullName = "Devendra Singh",
                phone = "+917711223344",
                email = "devendra.s@outlook.com",
                source = "Housing",
                propertyType = "Plot",
                budgetMin = 6000000,
                budgetMax = 9000000,
                preferredLocation = "Sector 88",
                status = "Contacted",
                temperature = "Warm",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Needs residential plots to construct an independent house. Inquired about legal paperwork verification for Greenwood Eco Plots.",
                nextFollowUpDate = System.currentTimeMillis() + 172800000,
                createdDate = System.currentTimeMillis() - 300000000
            ),
            Lead(
                fullName = "Vikram Aditya",
                phone = "+918881234567",
                email = "v.aditya@yahoo.com",
                source = "Facebook",
                propertyType = "Commercial",
                budgetMin = 30000000,
                budgetMax = 45000000,
                preferredLocation = "Cyber City",
                status = "Negotiation",
                temperature = "Hot",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Investigating retail space ROI. Requested a detailed draft of property rental agreements. Highly responsive on business channels.",
                nextFollowUpDate = System.currentTimeMillis() + 20000000,
                createdDate = System.currentTimeMillis() - 400000000
            ),
            Lead(
                fullName = "Priyanka Sen",
                phone = "+919444555666",
                email = "priyanka.sen@gmail.com",
                source = "Instagram",
                propertyType = "Rental",
                budgetMin = 30000,
                budgetMax = 50000,
                preferredLocation = "Sector 48",
                status = "New",
                temperature = "Warm",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Inquired about executive 2BHK rental options. Prefers furnished layouts with immediate availability.",
                nextFollowUpDate = System.currentTimeMillis() + 120000000,
                createdDate = System.currentTimeMillis() - 40000000
            ),
            Lead(
                fullName = "Manoj Bajpayee",
                phone = "+919555666777",
                email = "manoj.b@gmail.com",
                source = "Website",
                propertyType = "Apartment",
                budgetMin = 10000000,
                budgetMax = 12000000,
                preferredLocation = "Sector 67",
                status = "Interested",
                temperature = "Cold",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Spoke briefly. Requested pricing sheets for Orchid Elite 3BHK. Currently evaluating other comparative regional developers.",
                nextFollowUpDate = System.currentTimeMillis() + 259200000,
                createdDate = System.currentTimeMillis() - 600000000
            ),
            Lead(
                fullName = "Ananya Panday",
                phone = "+918889998888",
                email = "ananya.p@gmail.com",
                source = "Referral",
                propertyType = "Villa",
                budgetMin = 40000000,
                budgetMax = 55000000,
                preferredLocation = "Sohna Hills",
                status = "Interested",
                temperature = "Hot",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Premium client introduced by legacy client. Wants premium lifestyle villa options. Highlighted Hillcrest Sanctuary. Privacy is primary parameter.",
                nextFollowUpDate = System.currentTimeMillis() + 86400000,
                createdDate = System.currentTimeMillis() - 450000000
            ),
            Lead(
                fullName = "Rajesh Koothrapali",
                phone = "+919111222333",
                email = "rajesh.k@gmail.com",
                source = "Manual",
                propertyType = "Plot",
                budgetMin = 15000000,
                budgetMax = 20000000,
                preferredLocation = "Sector 112",
                status = "Contacted",
                temperature = "Cold",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Met during local offline real estate event. Looking for plots near expressway. Budget cap is strict.",
                nextFollowUpDate = System.currentTimeMillis() + 345600000,
                createdDate = System.currentTimeMillis() - 700000000
            ),
            Lead(
                fullName = "Kriti Sanon",
                phone = "+919122334455",
                email = "kriti.sanon@gmail.com",
                source = "Google Ads",
                propertyType = "Apartment",
                budgetMin = 14000000,
                budgetMax = 16000000,
                preferredLocation = "Golf Course Road",
                status = "Won",
                temperature = "Hot",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Booked Eldorado Tower C Penthouse! Token payment received. Documentation under processing.",
                nextFollowUpDate = null,
                createdDate = System.currentTimeMillis() - 900000000
            ),
            Lead(
                fullName = "Samir Hinduja",
                phone = "+919812739218",
                email = "s.hinduja@gmail.com",
                source = "Housing",
                propertyType = "Villa",
                budgetMin = 22000000,
                budgetMax = 30000000,
                preferredLocation = "Sohna Road",
                status = "Interested",
                temperature = "Hot",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Inquired about structural load configuration, expansion scope, parking specifications for Boulevard Villa. Keen for face-to-face meet.",
                nextFollowUpDate = System.currentTimeMillis() + 64800000,
                createdDate = System.currentTimeMillis() - 80000000
            ),
            Lead(
                fullName = "Deepak Chahar",
                phone = "+919011112222",
                email = "deepak.c@gmail.com",
                source = "36 Acre",
                propertyType = "Commercial",
                budgetMin = 10000000,
                budgetMax = 15000000,
                preferredLocation = "Udyog Vihar",
                status = "Site Visit Scheduled",
                temperature = "Warm",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Site visit booked for Cyber Heights Office Cabin Space on Friday morning.",
                nextFollowUpDate = System.currentTimeMillis() + 50000000,
                createdDate = System.currentTimeMillis() - 150000000
            ),
            Lead(
                fullName = "Meera Nair",
                phone = "+918012341234",
                email = "meera.nair@hotmail.com",
                source = "Website",
                propertyType = "Rental",
                budgetMin = 30000,
                budgetMax = 40000,
                preferredLocation = "Golf Course Extension",
                status = "Contacted",
                temperature = "Warm",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Looking for corporate executive 1BHK. Oasis Towers fits perfect.",
                nextFollowUpDate = System.currentTimeMillis() + 172800000,
                createdDate = System.currentTimeMillis() - 110000000
            ),
            Lead(
                fullName = "Suresh Raina",
                phone = "+919877777777",
                email = "suresh.r@ipl.com",
                source = "Facebook",
                propertyType = "Villa",
                budgetMin = 35000000,
                budgetMax = 45000000,
                preferredLocation = "Sohna Hills",
                status = "Negotiation",
                temperature = "Hot",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Final round of negotiations for the Secluded Hillcrest Villa. Draft contract shared.",
                nextFollowUpDate = System.currentTimeMillis() + 5000000,
                createdDate = System.currentTimeMillis() - 480000000
            ),
            Lead(
                fullName = "Rhea Chakraborty",
                phone = "+917891234567",
                email = "rhea@gmail.com",
                source = "Instagram",
                propertyType = "Apartment",
                budgetMin = 11000000,
                budgetMax = 13000000,
                preferredLocation = "Sector 67",
                status = "Not Responding",
                temperature = "Cold",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Called multiple times. Rings and disconnects. Will check-in via WhatsApp automation.",
                nextFollowUpDate = System.currentTimeMillis() + 604800000,
                createdDate = System.currentTimeMillis() - 1200000000
            ),
            Lead(
                fullName = "Arjun Kapoor",
                phone = "+919222233333",
                email = "arjun.kapoor@gmail.com",
                source = "Referral",
                propertyType = "Plot",
                budgetMin = 8000000,
                budgetMax = 10000000,
                preferredLocation = "Sector 88",
                status = "Lost",
                temperature = "Cold",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Lost - Client purchased a commercial ready asset instead of residential plot.",
                nextFollowUpDate = null,
                createdDate = System.currentTimeMillis() - 1500000000
            ),
            Lead(
                fullName = "Sunil Gavaskar",
                phone = "+919111911191",
                email = "little.master@gmail.com",
                source = "Manual",
                propertyType = "Apartment",
                budgetMin = 13000000,
                budgetMax = 15000000,
                preferredLocation = "Golf Course Road",
                status = "Interested",
                temperature = "Warm",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Looking for high floor security. Needs elderly friendly bathroom setups. Prefers Eldora Tower C.",
                nextFollowUpDate = System.currentTimeMillis() + 86400000,
                createdDate = System.currentTimeMillis() - 140000000
            ),
            Lead(
                fullName = "Sania Mirza",
                phone = "+917778889990",
                email = "sania.m@tennis.org",
                source = "Other",
                propertyType = "Apartment",
                budgetMin = 10000000,
                budgetMax = 15000000,
                preferredLocation = "Sector 67",
                status = "New",
                temperature = "Warm",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Inquired via real estate agent circle. Looking for investment flat.",
                nextFollowUpDate = System.currentTimeMillis() + 172800000,
                createdDate = System.currentTimeMillis() - 50000000
            ),
            Lead(
                fullName = "Karan Johar",
                phone = "+919500000000",
                email = "karan.j@dharmaprod.com",
                source = "36 Acre",
                propertyType = "Villa",
                budgetMin = 40000000,
                budgetMax = 50000000,
                preferredLocation = "Sohna Hills",
                status = "New",
                temperature = "Hot",
                assignedAgentId = agent2Id,
                assignedAgentName = "Neha Sen",
                notes = "Webhook input. Seeking premier designer estate suitable for media shoots. Shared Hillcrest Sanctuary portfolio.",
                nextFollowUpDate = System.currentTimeMillis() + 30000000,
                createdDate = System.currentTimeMillis() - 10000000
            ),
            Lead(
                fullName = "Parineeti Chopra",
                phone = "+919633333333",
                email = "parineeti.c@outlook.com",
                source = "Website",
                propertyType = "Rental",
                budgetMin = 30000,
                budgetMax = 45000,
                preferredLocation = "Sector 48",
                status = "Contacted",
                temperature = "Cold",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Inquired via Contact Form. Looking for fully modular rental suite with quick airport road access.",
                nextFollowUpDate = System.currentTimeMillis() + 518400000,
                createdDate = System.currentTimeMillis() - 250000000
            ),
            Lead(
                fullName = "Ranbir Kapoor",
                phone = "+919702837482",
                email = "ranbir.kapoor@gmail.com",
                source = "Referral",
                propertyType = "Villa",
                budgetMin = 30000000,
                budgetMax = 45000000,
                preferredLocation = "Sohna Road",
                status = "New",
                temperature = "Hot",
                assignedAgentId = agent1Id,
                assignedAgentName = "Aarav Patel",
                notes = "Referred by director friend. Highly interested in premium villas with private lawn and biometric security filters.",
                nextFollowUpDate = System.currentTimeMillis() + 40000000,
                createdDate = System.currentTimeMillis() - 5000000
            )
        )

        for (ld in leadsList) {
            val insertedLeadId = dao.insertLead(ld)

            // Let's seed an initial Activity Log for each lead
            dao.insertActivityLog(
                ActivityLog(
                    leadId = insertedLeadId,
                    leadName = ld.fullName,
                    propertyId = null,
                    userId = adminId,
                    userName = "Siddharth Mehta",
                    actionType = "LEAD_CREATED",
                    description = "Lead created automatically from source and assigned to agent ${ld.assignedAgentName}",
                    timestamp = ld.createdDate
                )
            )
        }

        // 4. Seed some sample Call logs
        val sampleLeads = dao.getAllLeads()
        if (sampleLeads.size >= 2) {
            val lead1 = sampleLeads[0]
            val lead2 = sampleLeads[1]

            dao.insertCallLog(
                CallLog(
                    leadId = lead1.id,
                    leadName = lead1.fullName,
                    agentId = agent1Id,
                    agentName = "Aarav Patel",
                    callSid = "CA120aefbc0ea09819ee1d620",
                    conferenceSid = "CO092ef98ab28cba09ef127118",
                    status = "Completed",
                    duration = 142,
                    recordingUrl = "https://api.twilio.com/recordings/RE0011bb22cc33",
                    startedAt = System.currentTimeMillis() - 86400000,
                    endedAt = System.currentTimeMillis() - 86400000 + 142000,
                    outcome = "Simulated Connected - Client interested in 3BHK layout specs"
                )
            )

            dao.insertCallLog(
                CallLog(
                    leadId = lead2.id,
                    leadName = lead2.fullName,
                    agentId = agent2Id,
                    agentName = "Neha Sen",
                    callSid = "CA908efcde0ba09819ee1d624",
                    conferenceSid = "CO102ef98ab28cba09ef127120",
                    status = "Completed",
                    duration = 85,
                    recordingUrl = "",
                    startedAt = System.currentTimeMillis() - 172800000,
                    endedAt = System.currentTimeMillis() - 172800000 + 85000,
                    outcome = "Simulated Connected - Scheduled site visit for Boulevard Villa"
                )
            )
        }

        // 5. Seed some sample Follow-Ups
        if (sampleLeads.size >= 3) {
            val lead1 = sampleLeads[0]
            dao.insertFollowUp(
                FollowUp(
                    leadId = lead1.id,
                    leadName = lead1.fullName,
                    agentId = agent1Id,
                    agentName = "Aarav Patel",
                    method = "WhatsApp",
                    templateText = "Hi Rahul Sharma, just checking if you had a chance to review the property details I shared.",
                    status = "Completed",
                    scheduledTime = System.currentTimeMillis() - 72000000,
                    notes = "Shared details on WhatsApp. Lead responded with thumbs up."
                )
            )

            val lead2 = sampleLeads[1]
            dao.insertFollowUp(
                FollowUp(
                    leadId = lead2.id,
                    leadName = lead2.fullName,
                    agentId = agent2Id,
                    agentName = "Neha Sen",
                    method = "Call",
                    templateText = "Hi Aishwarya Iyer, are you available for a quick call today to discuss properties in Sohna Road?",
                    status = "Pending",
                    scheduledTime = System.currentTimeMillis() + 18000000,
                    notes = "Pre-call check"
                )
            )

            val lead3 = sampleLeads[2]
            dao.insertFollowUp(
                FollowUp(
                    leadId = lead3.id,
                    leadName = lead3.fullName,
                    agentId = agent1Id,
                    agentName = "Aarav Patel",
                    method = "SMS",
                    templateText = "Hi Devendra Singh, we have a few new options matching your budget. Should I share them?",
                    status = "Pending",
                    scheduledTime = System.currentTimeMillis() + 72000000,
                    notes = "Reminder plot updates"
                )
            )
        }

        // 6. Seed some mock Attendance records
        dao.insertAttendance(
            Attendance(
                userId = agent1Id,
                userName = "Aarav Patel",
                checkInTime = System.currentTimeMillis() - 4 * 3600000 - 15 * 60000, // 4h 15m ago
                checkOutTime = null,
                checkInLatitude = 28.4595,
                checkInLongitude = 77.0266,
                checkOutLatitude = null,
                checkOutLongitude = null,
                status = "Checked-In",
                notes = "On time checked-in from Gurgaon Sector 48 workspace.",
                selfieUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop"
            )
        )

        dao.insertAttendance(
            Attendance(
                userId = agent2Id,
                userName = "Neha Sen",
                checkInTime = System.currentTimeMillis() - 6 * 3600000 - 30 * 60000, // 6.5h ago
                checkOutTime = System.currentTimeMillis() - 30 * 60000, // 30m ago
                checkInLatitude = 28.4489,
                checkInLongitude = 77.0425,
                checkOutLatitude = 28.4489,
                checkOutLongitude = 77.0425,
                status = "Completed",
                notes = "Site visit coordinates recorded successfully.",
                selfieUrl = null
            )
        )

        dao.insertAttendance(
            Attendance(
                userId = fieldId,
                userName = "Rahul Verma",
                checkInTime = System.currentTimeMillis() - 3 * 3600000, // 3h ago
                checkOutTime = null,
                checkInLatitude = 28.4215,
                checkInLongitude = 77.0988,
                checkOutLatitude = null,
                checkOutLongitude = null,
                status = "Checked-In",
                notes = "Sohna Road fieldwork check-in active.",
                selfieUrl = null
            )
        )

        // 7. Seed some mockup Social Posts
        dao.insertSocialPost(
            SocialPost(
                contentCalendarDate = System.currentTimeMillis() - 86400000,
                postType = "Instagram Reel",
                caption = "Walkthrough of Eldorado Luxury 3BHK Penthouse! 🏡 Experience the unmatched beauty of sunrise over golf course greens. Link in bio! #luxuryrealestate #gurgaonproperties #househunting",
                mediaUrl = "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600&auto=format&fit=crop",
                status = "Published",
                scheduledTime = System.currentTimeMillis() - 86400000,
                assignedMemberId = socialMgrId,
                assignedMemberName = "Simran Kaur",
                notes = "Highly positive engagement reported. Over 12k organic video views."
            )
        )

        dao.insertSocialPost(
            SocialPost(
                contentCalendarDate = System.currentTimeMillis() + 86400000,
                postType = "Instagram Post",
                caption = "Dream house alert! 🤩 We are showcasing 5 gorgeous custom architectural villas near Sohna Hills starting at 2.5 Crore. Connect today for early-bird discounts! #villaliving #estateflow",
                mediaUrl = "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=600&auto=format&fit=crop",
                status = "Scheduled",
                scheduledTime = System.currentTimeMillis() + 86400000,
                assignedMemberId = socialMgrId,
                assignedMemberName = "Simran Kaur",
                notes = "Awaiting feedback on layout specs from Manager."
            )
        )

        dao.insertSocialPost(
            SocialPost(
                contentCalendarDate = System.currentTimeMillis() + 172800000,
                postType = "Facebook Post",
                caption = "Why Sector 88 Gurgaon is the perfect residential investment of 2026! 📈 Explore high-growth greenwood plots ready with legal approvals. #investmenthubs #gurgaondevelopments",
                mediaUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=600&auto=format&fit=crop",
                status = "Draft",
                scheduledTime = System.currentTimeMillis() + 172800000,
                assignedMemberId = socialMgrId,
                assignedMemberName = "Simran Kaur",
                notes = "Requires SEO optimization review."
            )
        )

        Log.d("DatabaseSeed", "Database seeding successfully finished.")
    }
}
