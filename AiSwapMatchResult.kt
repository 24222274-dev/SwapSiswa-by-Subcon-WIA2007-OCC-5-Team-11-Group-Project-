package com.um.swapsiswa.ai

import com.um.swapsiswa.model.Listing

data class AiSwapMatchResult(
    val listing: Listing,
    val compatibilityScorePercent: Int,
    val matchReason: String,
    val recommendedMeetupSpot: String
)