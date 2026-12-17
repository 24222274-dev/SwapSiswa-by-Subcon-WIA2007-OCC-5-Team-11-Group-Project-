package com.um.swapsiswa.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.um.swapsiswa.ai.AiAssistantService
import com.um.swapsiswa.ai.AiListingSuggestion
import com.um.swapsiswa.ai.AiSwapMatchResult
import com.um.swapsiswa.ai.AiValuationResult
import com.um.swapsiswa.ai.MockAiAssistantService
import com.um.swapsiswa.data.MockSwapSiswaRepository
import com.um.swapsiswa.data.SwapSiswaRepository
import com.um.swapsiswa.model.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SwapSiswaRepository = MockSwapSiswaRepository(application)
    private val aiService: AiAssistantService = MockAiAssistantService()

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    private val _allListings = MutableLiveData<List<Listing>>()
    val allListings: LiveData<List<Listing>> = _allListings
    private val _filteredListings = MutableLiveData<List<Listing>>()
    val filteredListings: LiveData<List<Listing>> = _filteredListings

    private val _handovers = MutableLiveData<List<HandoverTransaction>>()
    val handovers: LiveData<List<HandoverTransaction>> = _handovers

    private val _impactStats = MutableLiveData<CampusImpactStats>()
    val impactStats: LiveData<CampusImpactStats> = _impactStats

    // Filters
    private var searchQuery: String = ""
    private var selectedCategory: ListingCategory = ListingCategory.ALL
    private var selectedExchangeMode: ExchangeMode? = null
    private var selectedZone: String = "All Zones"

    // AI States
    private val _aiListingSuggestion = MutableLiveData<AiListingSuggestion?>()
    val aiListingSuggestion: LiveData<AiListingSuggestion?> = _aiListingSuggestion

    private val _aiSwapMatches = MutableLiveData<List<AiSwapMatchResult>>()
    val aiSwapMatches: LiveData<List<AiSwapMatchResult>> = _aiSwapMatches

    private val _aiValuation = MutableLiveData<AiValuationResult?>()
    val aiValuation: LiveData<AiValuationResult?> = _aiValuation

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        _user.value = repository.getCurrentUser()
        val list = repository.getListings()
        _allListings.value = list
        applyFilters()
        _handovers.value = repository.getHandovers()
        _impactStats.value = repository.getImpactStats()
    }

    fun setSearchQuery(query: String) {
        searchQuery = query
        applyFilters()
    }

    fun setSelectedCategory(category: ListingCategory) {
        selectedCategory = category
        applyFilters()
    }

    fun setSelectedExchangeMode(mode: ExchangeMode?) {
        selectedExchangeMode = mode
        applyFilters()
    }

    fun setSelectedZone(zone: String) {
        selectedZone = zone
        applyFilters()
    }

    private fun applyFilters() {
        val currentList = _allListings.value ?: emptyList()
        val result = currentList.filter { listing ->
            val matchesQuery = searchQuery.isBlank() ||
                    listing.title.contains(searchQuery, ignoreCase = true) ||
                    listing.description.contains(searchQuery, ignoreCase = true) ||
                    listing.tags.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesCategory = (selectedCategory == ListingCategory.ALL) || (listing.category == selectedCategory)

            val matchesMode = (selectedExchangeMode == null) || (listing.exchangeMode == selectedExchangeMode)

            val matchesZone = (selectedZone == "All Zones") || listing.campusZone.contains(selectedZone, ignoreCase = true)

            val matchesAvailability = listing.isAvailable

            matchesQuery && matchesCategory && matchesMode && matchesZone && matchesAvailability
        }
        _filteredListings.value = result
    }

    fun toggleSaveListing(id: String) {
        repository.toggleSaveListing(id)
        val updatedListings = repository.getListings()
        _allListings.value = updatedListings
        applyFilters()
    }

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
    ): Listing {
        val newListing = repository.addListing(
            title = title,
            category = category,
            condition = condition,
            exchangeMode = exchangeMode,
            priceOrSwapTarget = priceOrSwapTarget,
            zone = zone,
            meetupSpot = meetupSpot,
            description = description,
            tags = tags,
            imageUriStr = imageUriStr
        )
        val updatedListings = repository.getListings()
        _allListings.value = updatedListings
        applyFilters()
        _impactStats.value = repository.getImpactStats()
        return newListing
    }

    fun deleteListing(id: String): Boolean {
        val success = repository.deleteListing(id)
        if (success) {
            val updatedListings = repository.getListings()
            _allListings.value = updatedListings
            applyFilters()
            _impactStats.value = repository.getImpactStats()
        }
        return success
    }

    fun generateAiListingSuggestions(title: String, description: String) {
        val suggestions = aiService.generateListingSuggestions(title, description)
        _aiListingSuggestion.value = suggestions
    }

    fun clearAiSuggestions() {
        _aiListingSuggestion.value = null
    }

    fun runSmartSwapMatcher(query: String, zone: String) {
        val listings = _allListings.value ?: repository.getListings()
        val matches = aiService.getSmartSwapRecommendations(query, zone, listings)
        _aiSwapMatches.value = matches
    }

    fun evaluateSwapFairness(offeredTitle: String, targetTitle: String) {
        val valuation = aiService.evaluateSwapFairness(offeredTitle, targetTitle)
        _aiValuation.value = valuation
    }

    fun getChatMessages(listingId: String): LiveData<List<ChatMessage>> {
        val liveData = MutableLiveData<List<ChatMessage>>()
        liveData.value = repository.getChatMessages(listingId)
        return liveData
    }

    fun sendChatMessage(listingId: String, text: String): ChatMessage {
        val msg = repository.sendChatMessage(listingId, text)
        _handovers.value = repository.getHandovers()
        return msg
    }

    fun scheduleHandover(
        listingId: String,
        itemTitle: String,
        listerName: String,
        spot: String,
        dateTime: String,
        notes: String
    ): HandoverTransaction {
        val handover = repository.scheduleHandover(listingId, itemTitle, listerName, spot, dateTime, notes)
        _handovers.value = repository.getHandovers()
        _impactStats.value = repository.getImpactStats()
        return handover
    }

    fun updateHandoverStatus(handoverId: String, newStatus: HandoverStatus) {
        repository.updateHandoverStatus(handoverId, newStatus)
        _handovers.value = repository.getHandovers()
        _impactStats.value = repository.getImpactStats()
        _user.value = repository.getCurrentUser()
    }

    fun updateProfile(name: String, faculty: String, college: String, spot: String) {
        val updatedUser = repository.updateUserProfile(name, faculty, college, spot)
        _user.value = updatedUser
    }

    fun registerUser(
        firstName: String,
        lastName: String,
        matricNo: String,
        password: String,
        email: String,
        faculty: String,
        college: String
    ): User? {
        val user = repository.registerUser(firstName, lastName, matricNo, password, email, faculty, college)
        if (user != null) {
            _user.value = user
        }
        return user
    }

    fun loginUser(matricNo: String, password: String): User? {
        val user = repository.loginUser(matricNo, password)
        if (user != null) {
            _user.value = user
        }
        return user
    }

    fun sendSwapProposal(listingId: String, spot: String, dateTime: String, notes: String): ChatMessage {
        val msg = repository.sendSwapProposal(listingId, spot, dateTime, notes)
        _handovers.value = repository.getHandovers()
        return msg
    }

    fun updateProposalAction(listingId: String, messageId: String, action: String, currentUserId: String): ChatMessage? {
        val msg = repository.updateProposalAction(listingId, messageId, action, currentUserId)
        if (action == "DONE") {
            val updatedListings = repository.getListings()
            _allListings.value = updatedListings
            applyFilters()
            _user.value = repository.getCurrentUser()
            _impactStats.value = repository.getImpactStats()
        }
        return msg
    }

    fun getHandoverSpots(): List<HandoverSpot> = repository.getHandoverSpots()
}