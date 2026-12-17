package com.um.swapsiswa.model

import java.io.Serializable

data class HandoverTransaction(
    val id: String,
    val listingId: String,
    val itemTitle: String,
    val listerName: String,
    val requesterName: String,
    val meetupSpot: String,
    val scheduledDateTime: String,
    var status: HandoverStatus,
    val notes: String = ""
) : Serializable