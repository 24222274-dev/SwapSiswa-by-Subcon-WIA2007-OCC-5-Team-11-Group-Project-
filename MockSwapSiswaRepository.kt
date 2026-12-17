package com.um.swapsiswa.data

import android.content.Context
import com.um.swapsiswa.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SharedAppData {
    var registeredUsers: MutableMap<String, User>? = null
    var listings: MutableList<Listing>? = null
    var handovers: MutableList<HandoverTransaction>? = null
    var chatStore: MutableMap<String, MutableList<ChatMessage>>? = null
    var activeMatricNo: String? = null
}

class MockSwapSiswaRepository(context: Context) : SwapSiswaRepository {

    private val prefsManager = PreferencesManager(context.applicationContext)

    init {
        if (SharedAppData.registeredUsers == null) {
            val loadedUsers = prefsManager.loadRegisteredUsers()
            for ((key, u) in loadedUsers) {
                if (u.completedHandovers == 14) {
                    loadedUsers[key] = u.copy(completedHandovers = 0)
                }
            }
            if (loadedUsers.isEmpty()) {
                val defaultUser = User(
                    id = "u_tajwar",
                    firstName = "Tajwar",
                    lastName = "Student",
                    matricNo = "12345678",
                    password = "password123",
                    email = "tajwar@siswa.um.edu.my",
                    faculty = "Faculty of Computer Science & Information Technology (FSKTM)",
                    residentialCollege = "KK12 (Kolej Kediaman Raja Dr. Nazrin Shah)",
                    preferredMeetupSpot = "FSKTM Block A Foyer",
                    completedHandovers = 0,
                    trustBadge = "Verified UM Student",
                    safeModeEnabled = true,
                    notificationsEnabled = true
                )
                loadedUsers[defaultUser.matricNo.lowercase()] = defaultUser
            }
            SharedAppData.registeredUsers = loadedUsers
            prefsManager.saveRegisteredUsers(loadedUsers)
        }

        if (SharedAppData.listings == null) {
            SharedAppData.listings = prefsManager.loadListings() ?: mutableListOf()
        }

        if (SharedAppData.handovers == null) {
            SharedAppData.handovers = mutableListOf()
        }

        if (SharedAppData.chatStore == null) {
            SharedAppData.chatStore = mutableMapOf()
        }

        if (SharedAppData.activeMatricNo == null) {
            SharedAppData.activeMatricNo = prefsManager.loadActiveMatricNo()
        }
    }

    private val userMap: MutableMap<String, User>
        get() = SharedAppData.registeredUsers!!

    private val storeListings: MutableList<Listing>
        get() = SharedAppData.listings!!

    private val storeHandovers: MutableList<HandoverTransaction>
        get() = SharedAppData.handovers!!

    private val chatMap: MutableMap<String, MutableList<ChatMessage>>
        get() = SharedAppData.chatStore!!

    private var activeUser: User
        get() {
            val active = SharedAppData.activeMatricNo
            if (active != null && userMap.containsKey(active.lowercase())) {
                return userMap[active.lowercase()]!!
            }
            return userMap.values.first()
        }
        set(value) {
            SharedAppData.activeMatricNo = value.matricNo
            prefsManager.saveActiveMatricNo(value.matricNo)
        }

    override fun getCurrentUser(): User = activeUser

    override fun registerUser(
        firstName: String,
        lastName: String,
        matricNo: String,
        password: String,
        email: String,
        faculty: String,
        college: String
    ): User? {
        val key = matricNo.lowercase().trim()
        if (userMap.containsKey(key)) {
            return null
        }

        val user = User(
            id = "u_${System.currentTimeMillis()}",
            firstName = firstName,
            lastName = lastName,
            matricNo = matricNo,
            password = password,
            email = email,
            faculty = faculty,
            residentialCollege = college,
            preferredMeetupSpot = "Central Library Main Lobby",
            completedHandovers = 0,
            trustBadge = "Verified UM Student",
            safeModeEnabled = true,
            notificationsEnabled = true
        )
        userMap[key] = user
        activeUser = user
        prefsManager.saveRegisteredUsers(userMap)
        return user
    }

    override fun loginUser(matricNo: String, password: String): User? {
        val key = matricNo.lowercase().trim()
        val found = userMap[key]
        if (found != null && found.password == password) {
            activeUser = found
            return found
        }
        return null
    }

    override fun updateUserProfile(name: String, faculty: String, college: String, meetupSpot: String): User {
        val parts = name.split(" ", limit = 2)
        val fName = parts.getOrNull(0) ?: activeUser.firstName
        val lName = parts.getOrNull(1) ?: activeUser.lastName

        activeUser = activeUser.copy(
            firstName = fName,
            lastName = lName,
            faculty = faculty.ifBlank { activeUser.faculty },
            residentialCollege = college.ifBlank { activeUser.residentialCollege },
            preferredMeetupSpot = meetupSpot.ifBlank { activeUser.preferredMeetupSpot }
        )
        userMap[activeUser.matricNo.lowercase()] = activeUser
        prefsManager.saveRegisteredUsers(userMap)
        return activeUser
    }

    override fun incrementCompletedHandovers(): User {
        activeUser = activeUser.copy(completedHandovers = activeUser.completedHandovers + 1)
        userMap[activeUser.matricNo.lowercase()] = activeUser
        prefsManager.saveRegisteredUsers(userMap)
        return activeUser
    }

    override fun getListings(): List<Listing> = storeListings.toList()

    override fun getListingById(id: String): Listing? = storeListings.find { it.id == id }

    override fun addListing(
        title: String,
        category: ListingCategory,
        condition: ItemCondition,
        exchangeMode: ExchangeMode,
        priceOrSwapTarget: String,
        zone: String,
        meetupSpot: String,
        description: String,
        tags: List<String>,
        imageUriStr: String
    ): Listing {
        val newListing = Listing(
            id = "lst_${System.currentTimeMillis()}",
            title = title,
            category = category,
            condition = condition,
            exchangeMode = exchangeMode,
            priceOrSwapTarget = priceOrSwapTarget.ifBlank { exchangeMode.displayName },
            campusZone = zone.ifBlank { "Central UM Zone" },
            preferredMeetupSpot = meetupSpot.ifBlank { activeUser.preferredMeetupSpot },
            description = description,
            listerId = activeUser.id,
            listerName = activeUser.name,
            listerFaculty = activeUser.faculty.substringBefore(" ("),
            listerCollege = activeUser.residentialCollege.substringBefore(" ("),
            datePosted = "Just now",
            isSaved = false,
            tags = if (tags.isEmpty()) listOf("#SwapSiswa", "#UMCampus") else tags,
            imageUriStr = imageUriStr
        )
        storeListings.add(0, newListing)
        prefsManager.saveListings(storeListings)
        return newListing
    }

    override fun deleteListing(id: String): Boolean {
        val removed = storeListings.removeIf { it.id == id }
        if (removed) {
            prefsManager.saveListings(storeListings)
        }
        return removed
    }

    override fun toggleSaveListing(id: String): Boolean {
        val index = storeListings.indexOfFirst { it.id == id }
        if (index != -1) {
            val item = storeListings[index]
            val updated = item.copy(isSaved = !item.isSaved)
            storeListings[index] = updated
            prefsManager.saveListings(storeListings)
            return updated.isSaved
        }
        return false
    }

    override fun getChatMessages(listingId: String): List<ChatMessage> {
        return chatMap.getOrPut(listingId) { mutableListOf() }
    }

    override fun sendChatMessage(listingId: String, text: String): ChatMessage {
        val list = chatMap.getOrPut(listingId) { mutableListOf() }
        val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val msg = ChatMessage(
            id = "c_${System.currentTimeMillis()}",
            listingId = listingId,
            senderId = activeUser.id,
            senderName = activeUser.name,
            messageText = text,
            timestamp = timeStr
        )
        list.add(msg)
        return msg
    }

    override fun sendSwapProposal(listingId: String, spot: String, dateTime: String, notes: String): ChatMessage {
        val list = chatMap.getOrPut(listingId) { mutableListOf() }
        val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val proposalText = "Meetup Spot: $spot\nTime: $dateTime\nNotes: ${notes.ifEmpty { "None" }}\nStatus: Pending Lister Acceptance\nListerDone: false\nRequesterDone: false\nRequesterId: ${activeUser.id}"
        val msg = ChatMessage(
            id = "c_${System.currentTimeMillis()}",
            listingId = listingId,
            senderId = activeUser.id,
            senderName = activeUser.name,
            messageText = proposalText,
            timestamp = timeStr,
            isProposal = true
        )
        list.add(msg)
        return msg
    }

    override fun updateProposalAction(listingId: String, messageId: String, action: String, currentUserId: String): ChatMessage? {
        val list = chatMap[listingId] ?: return null
        val msg = list.find { it.id == messageId } ?: return null
        val lines = msg.messageText.lines().toMutableList()

        var spot = ""
        var time = ""
        var notes = ""
        var status = "Pending Lister Acceptance"
        var listerDone = false
        var requesterDone = false
        var requesterId = ""

        for (line in lines) {
            when {
                line.startsWith("Meetup Spot:") -> spot = line.substringAfter("Meetup Spot:").trim()
                line.startsWith("Time:") -> time = line.substringAfter("Time:").trim()
                line.startsWith("Notes:") -> notes = line.substringAfter("Notes:").trim()
                line.startsWith("Status:") -> status = line.substringAfter("Status:").trim()
                line.startsWith("ListerDone:") -> listerDone = line.substringAfter("ListerDone:").trim().toBoolean()
                line.startsWith("RequesterDone:") -> requesterDone = line.substringAfter("RequesterDone:").trim().toBoolean()
                line.startsWith("RequesterId:") -> requesterId = line.substringAfter("RequesterId:").trim()
            }
        }

        if (requesterId.isEmpty()) {
            requesterId = currentUserId
        }

        val listing = storeListings.find { it.id == listingId }
        val itemListerId = listing?.listerId ?: ""

        when (action) {
            "ACCEPT" -> {
                status = "Accepted (Meetup Scheduled)"
            }
            "REJECT" -> {
                status = "Rejected"
            }
            "DONE" -> {
                if (currentUserId == itemListerId) {
                    listerDone = true
                } else {
                    requesterDone = true
                }

                if (listerDone && requesterDone) {
                    status = "Completed (+1 Swap)"

                    val targetListing = storeListings.find { it.id == listingId }
                    if (targetListing != null) {
                        val index = storeListings.indexOf(targetListing)
                        storeListings[index] = targetListing.copy(isAvailable = false)
                        prefsManager.saveListings(storeListings)
                    }

                    // Add to completed exchange / handover history
                    val existingHandover = storeHandovers.find { it.listingId == listingId }
                    if (existingHandover != null) {
                        existingHandover.status = HandoverStatus.COMPLETED
                    } else {
                        val newHandover = HandoverTransaction(
                            id = "ht_${System.currentTimeMillis()}",
                            listingId = listingId,
                            itemTitle = targetListing?.title ?: "Preloved Campus Item",
                            listerName = targetListing?.listerName ?: "UM Lister",
                            requesterName = activeUser.name,
                            meetupSpot = spot.ifEmpty { "UM Campus SafeZone" },
                            scheduledDateTime = time.ifEmpty { "Completed Today" },
                            status = HandoverStatus.COMPLETED,
                            notes = notes
                        )
                        storeHandovers.add(0, newHandover)
                    }

                    for ((_, user) in userMap) {
                        if (user.id == itemListerId || user.id == requesterId) {
                            val updated = user.copy(completedHandovers = user.completedHandovers + 1)
                            userMap[updated.matricNo.lowercase()] = updated
                            if (updated.id == activeUser.id) {
                                activeUser = updated
                            }
                        }
                    }
                    prefsManager.saveRegisteredUsers(userMap)
                } else {
                    status = "Waiting for other student's completion confirmation"
                }
            }
        }

        val newText = "Meetup Spot: $spot\nTime: $time\nNotes: $notes\nStatus: $status\nListerDone: $listerDone\nRequesterDone: $requesterDone\nRequesterId: $requesterId"
        val index = list.indexOf(msg)
        val updatedMsg = msg.copy(messageText = newText)
        list[index] = updatedMsg
        return updatedMsg
    }

    override fun getHandovers(): List<HandoverTransaction> = storeHandovers.toList()

    override fun scheduleHandover(
        listingId: String,
        itemTitle: String,
        listerName: String,
        spot: String,
        dateTime: String,
        notes: String
    ): HandoverTransaction {
        val transaction = HandoverTransaction(
            id = "ht_${System.currentTimeMillis()}",
            listingId = listingId,
            itemTitle = itemTitle,
            listerName = listerName,
            requesterName = activeUser.name,
            meetupSpot = spot,
            scheduledDateTime = dateTime,
            status = HandoverStatus.MEETUP_SCHEDULED,
            notes = notes
        )
        storeHandovers.add(0, transaction)
        return transaction
    }

    override fun updateHandoverStatus(handoverId: String, newStatus: HandoverStatus): HandoverTransaction? {
        val transaction = storeHandovers.find { it.id == handoverId }
        if (transaction != null) {
            transaction.status = newStatus
            if (newStatus == HandoverStatus.COMPLETED) {
                activeUser = activeUser.copy(completedHandovers = activeUser.completedHandovers + 1)
                prefsManager.saveRegisteredUsers(userMap)
            }
        }
        return transaction
    }

    override fun getImpactStats(): CampusImpactStats {
        val completedCount = storeHandovers.count { it.status == HandoverStatus.COMPLETED }
        val kgDiverted = (completedCount * 2.3)
        val moneySaved = (completedCount * 22.0)

        val collegeSwapMap = mutableMapOf<String, Int>()
        val standardColleges = listOf(
            "KK1 (Kolej Tunku Abdul Rahman)",
            "KK2 (Kolej Tuanku Bahiyah)",
            "KK3 (Kolej Chancellor)",
            "KK4 (Kolej Tun Dr. Ismail)",
            "KK5 (Kolej Perdana)",
            "KK6 (Kolej 6)",
            "KK7 (Kolej Za'ba)",
            "KK8 (Kolej Kediaman 8)",
            "KK9 (Kolej Kediaman 9)",
            "KK10 (Kolej Kediaman 10)",
            "KK11 (Kolej Ungku Abdul Aziz)",
            "KK12 (Kolej Kediaman Raja Dr. Nazrin Shah)",
            "KK13 (Kolej 13)"
        )
        for (c in standardColleges) {
            collegeSwapMap[c] = 0
        }

        for ((_, user) in userMap) {
            val college = user.residentialCollege
            val existing = collegeSwapMap[college] ?: 0
            collegeSwapMap[college] = existing + user.completedHandovers
        }

        val sortedRankings = collegeSwapMap.entries.sortedByDescending { it.value }.map { it.key to it.value }
        val topCollege = sortedRankings.firstOrNull() ?: (activeUser.residentialCollege to activeUser.completedHandovers)

        return CampusImpactStats(
            itemsShared = storeListings.size,
            itemsReceived = completedCount,
            estimatedKgWasteDiverted = String.format(Locale.US, "%.1f", kgDiverted).toDouble(),
            totalMoneySavedRm = String.format(Locale.US, "%.0f", moneySaved).toDouble(),
            topCollegeName = topCollege.first,
            topCollegeCount = topCollege.second,
            activeListingsCount = storeListings.size,
            collegeRankings = sortedRankings
        )
    }

    override fun getHandoverSpots(): List<HandoverSpot> = listOf(
        HandoverSpot("hs1", "Central Library Main Lobby", "Central Campus", "CCTV monitored security desk inside Perpustakaan Utama."),
        HandoverSpot("hs2", "Perdanasiswa Gazebo", "Central Campus", "Well-lit open gazebo next to Co-op bookstore and bus stop."),
        HandoverSpot("hs3", "FSKTM Block A Foyer", "Science & Tech Zone", "High-traffic student foyer next to DK1 lecture hall."),
        HandoverSpot("hs4", "KK12 Common Room & Bus Stop", "Residential Zone", "Safely located near KK12 security post and cafeteria."),
        HandoverSpot("hs5", "Faculty of Engineering Block E Lobby", "Engineering Zone", "Spacious foyer with seating and 24/7 security coverage.")
    )
}