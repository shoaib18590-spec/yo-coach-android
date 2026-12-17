package com.yocoach.android.data.ai

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class LocalCoachAiUsageLimiterTest {
    @Test
    fun persistsDailyCapAndResetsOnNextLocalDay() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences(LocalCoachAiUsageLimiter.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val original = preferences.all
        try {
            preferences.edit().clear().commit()
            val limiter = LocalCoachAiUsageLimiter(context, ZoneId.of("UTC"))
            var now = 1_800_000_000_000L
            assertTrue(limiter.tryAcquire(now))
            assertFalse(limiter.tryAcquire(now + 4_999L))
            now += 5_000L
            assertTrue(limiter.tryAcquire(now))
            assertEquals(8, limiter.remainingRequestsToday(now))

            repeat(8) {
                now += 5_000L
                assertTrue(limiter.tryAcquire(now))
            }
            now += 5_000L
            assertFalse(limiter.tryAcquire(now))
            assertEquals(0, limiter.remainingRequestsToday(now))

            val tomorrow = now + 86_400_000L
            assertTrue(limiter.tryAcquire(tomorrow))
            assertEquals(9, limiter.remainingRequestsToday(tomorrow))
        } finally {
            restorePreferences(preferences, original)
        }
    }

    private fun restorePreferences(preferences: SharedPreferences, values: Map<String, *>) {
        val editor = preferences.edit().clear()
        values.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        editor.commit()
    }
}
