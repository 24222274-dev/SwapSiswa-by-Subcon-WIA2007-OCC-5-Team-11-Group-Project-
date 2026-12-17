package com.um.swapsiswa.ai

import com.um.swapsiswa.model.ItemCondition
import com.um.swapsiswa.model.Listing
import com.um.swapsiswa.model.ListingCategory

/**
 * Pluggable AI Assistant implementation for SwapSiswa.
 * Uses smart text heuristics & campus rules to auto-suggest categories,
 * safety checks, swap matches, and fair valuation without needing external API keys.
 */
class MockAiAssistantService : AiAssistantService {

    override fun generateListingSuggestions(rawTitle: String, rawDescription: String): AiListingSuggestion {
        val lowerText = (rawTitle + " " + rawDescription).lowercase()

        val category = when {
            lowerText.contains("book") || lowerText.contains("notes") || lowerText.contains("wia") || lowerText.contains("textbook") || lowerText.contains("paper") -> ListingCategory.TEXTBOOKS
            lowerText.contains("kettle") || lowerText.contains("lamp") || lowerText.contains("fan") || lowerText.contains("pillow") || lowerText.contains("dorm") || lowerText.contains("hanger") || lowerText.contains("storage") -> ListingCategory.DORM_ESSENTIALS
            lowerText.contains("calculator") || lowerText.contains("casio") || lowerText.contains("mouse") || lowerText.contains("headphone") || lowerText.contains("cable") || lowerText.contains("monitor") -> ListingCategory.ELECTRONICS
            lowerText.contains("lab") || lowerText.contains("coat") || lowerText.contains("ruler") || lowerText.contains("goggles") || lowerText.contains("kit") -> ListingCategory.STUDY_GEAR
            lowerText.contains("jacket") || lowerText.contains("shirt") || lowerText.contains("bag") || lowerText.contains("hoodie") || lowerText.contains("shoes") -> ListingCategory.CLOTHING
            else -> ListingCategory.DORM_ESSENTIALS
        }

        val condition = when {
            lowerText.contains("new") || lowerText.contains("unused") || lowerText.contains("sealed") -> ItemCondition.LIKE_NEW
            lowerText.contains("old") || lowerText.contains("worn") || lowerText.contains("scratched") -> ItemCondition.FAIR
            else -> ItemCondition.GOOD
        }

        val cleanedTitle = rawTitle.trim().ifEmpty { "UM Student Item" }
            .split(" ")
            .joinToString(" ") { word -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } }

        val tags = mutableListOf("#UMPassItOn", "#CampusReuse")
        when (category) {
            ListingCategory.TEXTBOOKS -> tags.addAll(listOf("#UMAcademics", "#WIA2007", "#StudyNotes"))
            ListingCategory.DORM_ESSENTIALS -> tags.addAll(listOf("#KKEssentials", "#DormLife", "#KK12"))
            ListingCategory.ELECTRONICS -> tags.addAll(listOf("#TechSwap", "#FSKTM", "#Gadgets"))
            ListingCategory.STUDY_GEAR -> tags.addAll(listOf("#LabGear", "#UMEngineers", "#StudyEssentials"))
            ListingCategory.CLOTHING -> tags.addAll(listOf("#UMPride", "#SustainableFashion"))
            else -> {}
        }

        // Safety Policy Check for UM Campus Guidelines
        val containsProhibited = lowerText.contains("vape") || lowerText.contains("alcohol") || lowerText.contains("weapon") || lowerText.contains("medicine") || lowerText.contains("exam paper leak")
        val isCampusPolicyPassed = !containsProhibited
        val safetyNote = if (isCampusPolicyPassed) {
            "Verified safe for UM Campus handovers (Meets UM Student Code & SDG 12 Guidelines)."
        } else {
            "Flagged: Item appears to violate UM Campus safety standards."
        }

        return AiListingSuggestion(
            suggestedTitle = cleanedTitle,
            suggestedCategory = category,
            suggestedCondition = condition,
            suggestedTags = tags,
            conditionNote = "AI evaluated condition: $condition based on item description.",
            isCampusPolicyPassed = isCampusPolicyPassed,
            safetyNote = safetyNote,
            confidenceScore = 0.92
        )
    }

    override fun getSmartSwapRecommendations(
        userWishlistQuery: String,
        campusZone: String,
        availableListings: List<Listing>
    ): List<AiSwapMatchResult> {
        val queryLower = userWishlistQuery.lowercase().trim()
        if (queryLower.isEmpty()) {
            return emptyList()
        }

        val activeListings = availableListings.filter { it.isAvailable }
        if (activeListings.isEmpty()) return emptyList()

        return activeListings.mapNotNull { listing ->
            val matchText = (listing.title + " " + listing.description + " " + listing.tags.joinToString(" ")).lowercase()
            var score = 60

            if (matchText.contains(queryLower)) {
                score += 35
            } else {
                return@mapNotNull null
            }

            if (listing.campusZone.contains(campusZone, ignoreCase = true) || campusZone.contains("All", ignoreCase = true)) {
                score += 5
            }

            val reason = "AI match found for '$userWishlistQuery' in ${listing.campusZone}."
            AiSwapMatchResult(
                listing = listing,
                compatibilityScorePercent = score.coerceAtMost(98),
                matchReason = reason,
                recommendedMeetupSpot = listing.preferredMeetupSpot
            )
        }.sortedByDescending { it.compatibilityScorePercent }
    }

    override fun evaluateSwapFairness(offeredItemTitle: String, targetItemTitle: String): AiValuationResult {
        val itemA = offeredItemTitle.ifEmpty { "Offered Item" }
        val itemB = targetItemTitle.ifEmpty { "Target Item" }

        val estCarbonSaved = 4.2

        return AiValuationResult(
            itemATitle = itemA,
            itemBTitle = itemB,
            isFairSwap = true,
            fairnessRating = "Fair & Balanced Swap",
            suggestion = "Both items are popular campus study/dorm essentials. Recommended handover spot: Central Library Lobby or Perdanasiswa.",
            estimatedCarbonSavedKg = estCarbonSaved
        )
    }
}