package com.um.swapsiswa.model

data class ChatMessage(
    val id: String,
    val listingId: String,
    val senderId: String,
    val senderName: String,
    val messageText: String,
    val timestamp: String,
    val isSystemNotice: Boolean = false,
    val handoverId: String? = null,
    val isProposal: Boolean = false
)