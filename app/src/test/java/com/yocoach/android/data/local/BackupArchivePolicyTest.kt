package com.yocoach.android.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupArchivePolicyTest {
    @Test
    fun exportedRestoreCapabilityMatchesTheDisabledRestoreGate() {
        assertFalse(BackupRestorePolicy.ENABLED)
    }

    @Test
    fun rejectsUnsafeZipEntryNames() {
        listOf("", "../escape", "food_photos/../escape.jpg", "/absolute.jpg",
            "food_photos//empty.jpg", "food_photos\\\\escape.jpg", "a/./b").forEach {
            assertFalse("Expected unsafe path to be rejected: $it",
                BackupArchivePolicy.isSafeEntryName(it, false))
        }
        assertFalse(BackupArchivePolicy.isSafeEntryName("food_photos/", true))
    }

    @Test
    fun acceptsExpectedRelativeArchivePaths() {
        assertTrue(BackupArchivePolicy.isSafeEntryName("manifest.json", false))
        assertTrue(BackupArchivePolicy.isSafeEntryName("database/yo-coach.db", false))
        assertTrue(BackupArchivePolicy.isSafeEntryName("food_photos/photo-01.jpg", false))
    }

    @Test
    fun appliesDifferentLimitsToDatabasePhotosAndMetadata() {
        assertEquals(450L * 1024L * 1024L,
            BackupArchivePolicy.maxBytesFor("database/yo-coach.db"))
        assertEquals(20L * 1024L * 1024L,
            BackupArchivePolicy.maxBytesFor("food_photos/photo.jpg"))
        assertEquals(1024L * 1024L,
            BackupArchivePolicy.maxBytesFor("settings/profile.json"))
        assertEquals(256L * 1024L,
            BackupArchivePolicy.maxBytesFor("manifest.json"))
    }

    @Test
    fun capsTotalEntriesAndPhotoCount() {
        assertEquals(4096, BackupArchivePolicy.MAX_ENTRIES)
        assertEquals(2048, BackupArchivePolicy.MAX_PHOTOS)
        assertEquals(500L * 1024L * 1024L, BackupArchivePolicy.MAX_TOTAL_BYTES)
    }
}
