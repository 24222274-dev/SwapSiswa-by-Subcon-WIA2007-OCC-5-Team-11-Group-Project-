package com.um.swapsiswa.model

data class CampusImpactStats(
    val itemsShared: Int,
    val itemsReceived: Int,
    val estimatedKgWasteDiverted: Double,
    val totalMoneySavedRm: Double,
    val topCollegeName: String,
    val topCollegeCount: Int,
    val activeListingsCount: Int,
    val collegeRankings: List<Pair<String, Int>> = emptyList()
)