package com.yocoach.android.data.settings

import android.content.Context
import com.yocoach.android.domain.coach.CoachContextCategory
import com.yocoach.android.domain.coach.CoachDataSharingConsent
import com.yocoach.android.domain.eligibility.AgeEligibility

/** Persistent, opt-in-only controls for the categories a configured AI provider may receive. */
object CoachSharingPreferences {
    private const val FILE = "yo_coach_ai_sharing"
    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun read(context: Context): CoachDataSharingConsent {
        if (AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))) {
            preferences(context).edit().clear().apply()
            return CoachDataSharingConsent()
        }
        val prefs = preferences(context)
        val enabled = CoachContextCategory.entries.filter { category ->
            prefs.getBoolean(category.name, false)
        }.toSet()
        return CoachDataSharingConsent(enabled)
    }

    fun setEnabled(context: Context, category: CoachContextCategory, enabled: Boolean) {
        if (AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))) return
        preferences(context).edit().putBoolean(category.name, enabled).apply()
    }

    fun disableAll(context: Context) {
        check(preferences(context).edit().clear().commit()) {
            "Could not clear coach data-sharing permissions."
        }
    }
}
