package com.um.swapsiswa.ai

data class AiValuationResult(
    val itemATitle: String,
    val itemBTitle: String,
    val isFairSwap: Boolean,
    val fairnessRating: String, // "High Match", "Fair Swap", "Imbalanced Value"
    val suggestion: String,
    val estimatedCarbonSavedKg: Double
)