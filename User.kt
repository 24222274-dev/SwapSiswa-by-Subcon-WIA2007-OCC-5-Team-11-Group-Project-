package com.um.swapsiswa.model

data class User(
    val id: String,
    val firstName: String,
    val lastName: String,
    val matricNo: String,
    val password: String,
    val email: String,
    val faculty: String,
    val residentialCollege: String,
    val preferredMeetupSpot: String,
    val completedHandovers: Int = 0,
    val trustBadge: String = "Verified UM Student",
    val safeModeEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true
) {
    val name: String
        get() = "$firstName $lastName"

    val studentIdTag: String
        get() = "$matricNo • $faculty"
}