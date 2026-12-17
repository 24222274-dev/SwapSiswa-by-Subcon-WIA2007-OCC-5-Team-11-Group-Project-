package com.um.swapsiswa.model

enum class HandoverStatus(val displayName: String) {
    REQUESTED("Requested"),
    MEETUP_SCHEDULED("Meetup Scheduled"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}