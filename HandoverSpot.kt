package com.um.swapsiswa.model

data class HandoverSpot(
    val id: String,
    val name: String,
    val zone: String,
    val description: String,
    val isSafeZone: Boolean = true
)