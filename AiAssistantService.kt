package com.um.swapsiswa.ai

import com.um.swapsiswa.model.Listing

interface AiAssistantService {
    fun generateListingSuggestions(rawTitle: String, rawDescription: String): AiListingSuggestion
    fun getSmartSwapRecommendations(userWishlistQuery: String, campusZone: String, availableListings: List<Listing>): List<AiSwapMatchResult>
    fun evaluateSwapFairness(offeredItemTitle: String, targetItemTitle: String): AiValuationResult
}