package com.um.swapsiswa.data

import com.um.swapsiswa.model.*

interface SwapSiswaRepository {
    fun getCurrentUser(): User
    fun registerUser(
        firstName: String,
        lastName: String,
        matricNo: String,
        password: String,
        email: String,
        faculty: String,
        college: String
    ): User?
    fun loginUser(matricNo: String, password: String): User?
    fun updateUserProfile(name: String, faculty: String, college: String, meetupSpot: String): User
    fun incrementCompletedHandovers(): User
    fun getListings(): List<Listing>
    fun getListingById(id: String): Listing?
    fun addListing(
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
    ): Listing
    fun deleteListing(id: String): Boolean
    fun toggleSaveListing(id: String): Boolean
    fun getChatMessages(listingId: String): List<ChatMessage>
    fun sendChatMessage(listingId: String, text: String): ChatMessage
    fun sendSwapProposal(listingId: String, spot: String, dateTime: String, notes: String): ChatMessage
    fun updateProposalAction(listingId: String, messageId: String, action: String, currentUserId: String): ChatMessage?
    fun getHandovers(): List<HandoverTransaction>
    fun scheduleHandover(
        listingId: String,
        itemTitle: String,
        listerName: String,
        spot: String,
        dateTime: String,
        notes: String
    ): HandoverTransaction
    fun updateHandoverStatus(handoverId: String, newStatus: HandoverStatus): HandoverTransaction?
    fun getImpactStats(): CampusImpactStats
    fun getHandoverSpots(): List<HandoverSpot>
}