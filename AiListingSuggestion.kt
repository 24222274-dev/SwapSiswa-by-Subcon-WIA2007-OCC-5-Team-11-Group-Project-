package com.um.swapsiswa.ai

import com.um.swapsiswa.model.ItemCondition
import com.um.swapsiswa.model.ListingCategory

data class AiListingSuggestion(
    val suggestedTitle: String,
    val suggestedCategory: ListingCategory,
    val suggestedCondition: ItemCondition,
    val suggestedTags: List<String>,
    val conditionNote: String,
    val isCampusPolicyPassed: Boolean,
    val safetyNote: String,
    val confidenceScore: Double
)