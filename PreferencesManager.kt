package com.um.swapsiswa.data

import android.content.Context
import android.content.SharedPreferences
import com.um.swapsiswa.model.*
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("swapsiswa_prefs", Context.MODE_PRIVATE)

    fun saveActiveMatricNo(matricNo: String) {
        prefs.edit().putString("active_matric_no", matricNo).apply()
    }

    fun loadActiveMatricNo(): String? {
        return prefs.getString("active_matric_no", null)
    }

    fun saveRegisteredUsers(users: Map<String, User>) {
        val jsonArray = JSONArray()
        for ((_, user) in users) {
            val obj = JSONObject().apply {
                put("id", user.id)
                put("firstName", user.firstName)
                put("lastName", user.lastName)
                put("matricNo", user.matricNo)
                put("password", user.password)
                put("email", user.email)
                put("faculty", user.faculty)
                put("residentialCollege", user.residentialCollege)
                put("preferredMeetupSpot", user.preferredMeetupSpot)
                put("completedHandovers", user.completedHandovers)
                put("trustBadge", user.trustBadge)
                put("safeModeEnabled", user.safeModeEnabled)
                put("notificationsEnabled", user.notificationsEnabled)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("registered_users", jsonArray.toString()).apply()
    }

    fun loadRegisteredUsers(): MutableMap<String, User> {
        val map = mutableMapOf<String, User>()
        val jsonStr = prefs.getString("registered_users", null) ?: return map
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val user = User(
                    id = obj.optString("id", "u_${System.currentTimeMillis()}"),
                    firstName = obj.optString("firstName", "Tajwar"),
                    lastName = obj.optString("lastName", "Student"),
                    matricNo = obj.optString("matricNo", "12345678"),
                    password = obj.optString("password", "password123"),
                    email = obj.optString("email", "tajwar@siswa.um.edu.my"),
                    faculty = obj.optString("faculty", "FSKTM"),
                    residentialCollege = obj.optString("residentialCollege", "KK12"),
                    preferredMeetupSpot = obj.optString("preferredMeetupSpot", "Central Library Lobby"),
                    completedHandovers = obj.optInt("completedHandovers", 0),
                    trustBadge = obj.optString("trustBadge", "Verified UM Student"),
                    safeModeEnabled = obj.optBoolean("safeModeEnabled", true),
                    notificationsEnabled = obj.optBoolean("notificationsEnabled", true)
                )
                map[user.matricNo.lowercase()] = user
            }
        } catch (_: Exception) {}
        return map
    }

    fun saveListings(listings: List<Listing>) {
        val jsonArray = JSONArray()
        for (item in listings) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("category", item.category.name)
                put("condition", item.condition.name)
                put("exchangeMode", item.exchangeMode.name)
                put("priceOrSwapTarget", item.priceOrSwapTarget)
                put("campusZone", item.campusZone)
                put("preferredMeetupSpot", item.preferredMeetupSpot)
                put("description", item.description)
                put("listerId", item.listerId)
                put("listerName", item.listerName)
                put("listerFaculty", item.listerFaculty)
                put("listerCollege", item.listerCollege)
                put("datePosted", item.datePosted)
                put("isSaved", item.isSaved)
                put("isAvailable", item.isAvailable)
                put("imageUriStr", item.imageUriStr)
                val tagsArr = JSONArray()
                for (t in item.tags) tagsArr.put(t)
                put("tags", tagsArr)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("custom_listings", jsonArray.toString()).apply()
    }

    fun loadListings(): MutableList<Listing>? {
        val jsonStr = prefs.getString("custom_listings", null) ?: return null
        val list = mutableListOf<Listing>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val tagsArr = obj.getJSONArray("tags")
                val tags = mutableListOf<String>()
                for (j in 0 until tagsArr.length()) {
                    tags.add(tagsArr.getString(j))
                }
                val listing = Listing(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    category = ListingCategory.valueOf(obj.getString("category")),
                    condition = ItemCondition.valueOf(obj.getString("condition")),
                    exchangeMode = ExchangeMode.valueOf(obj.getString("exchangeMode")),
                    priceOrSwapTarget = obj.getString("priceOrSwapTarget"),
                    campusZone = obj.getString("campusZone"),
                    preferredMeetupSpot = obj.getString("preferredMeetupSpot"),
                    description = obj.getString("description"),
                    listerId = obj.getString("listerId"),
                    listerName = obj.getString("listerName"),
                    listerFaculty = obj.getString("listerFaculty"),
                    listerCollege = obj.getString("listerCollege"),
                    datePosted = obj.getString("datePosted"),
                    isSaved = obj.getBoolean("isSaved"),
                    tags = tags,
                    isAvailable = obj.getBoolean("isAvailable"),
                    imageUriStr = obj.optString("imageUriStr", "")
                )
                list.add(listing)
            }
        } catch (_: Exception) {}
        return if (list.isEmpty()) null else list
    }
}