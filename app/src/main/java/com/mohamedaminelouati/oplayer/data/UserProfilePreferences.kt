package com.mohamedaminelouati.oplayer.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(
    val name: String = "",
    val mascot: Int = 0,
    val photoUri: String? = null,
    val genres: Set<String> = emptySet(),
    val artists: Set<String> = emptySet(),
    val interests: Set<String> = emptySet(),
    val onboardingDone: Boolean = false,
)

object UserProfilePreferences {

    private const val FILE = "user_profile"
    private var prefs: android.content.SharedPreferences? = null
    private val _state = MutableStateFlow(UserProfile())
    val state: StateFlow<UserProfile> = _state.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs = p
        _state.value = UserProfile(
            name = p.getString("name", "").orEmpty(),
            mascot = p.getInt("mascot", 0),
            photoUri = p.getString("photo", null),
            genres = p.getStringSet("genres", emptySet()).orEmpty(),
            artists = p.getStringSet("artists", emptySet()).orEmpty(),
            interests = p.getStringSet("interests", emptySet()).orEmpty(),
            onboardingDone = p.getBoolean("onboarding_done", false),
        )
    }

    fun save(profile: UserProfile) {
        prefs?.edit()
            ?.putString("name", profile.name)
            ?.putInt("mascot", profile.mascot)
            ?.putString("photo", profile.photoUri)
            ?.putStringSet("genres", profile.genres)
            ?.putStringSet("artists", profile.artists)
            ?.putStringSet("interests", profile.interests)
            ?.putBoolean("onboarding_done", profile.onboardingDone)
            ?.apply()
        _state.value = profile
    }
}
