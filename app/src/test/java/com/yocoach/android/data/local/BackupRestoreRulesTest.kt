package com.yocoach.android.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRestoreRulesTest {
    @Test fun onlyAcceptsCompletedAdultProfilesForArchiveEligibility() {
        assertFalse(BackupRestore.isEligibleBackupProfile("14", true))
        assertFalse(BackupRestore.isEligibleBackupProfile("17", true))
        assertTrue(BackupRestore.isEligibleBackupProfile("18", true))
        assertTrue(BackupRestore.isEligibleBackupProfile("36", true))
        assertFalse(BackupRestore.isEligibleBackupProfile("13", true))
        assertFalse(BackupRestore.isEligibleBackupProfile("121", true))
        assertFalse(BackupRestore.isEligibleBackupProfile("18", false))
        assertFalse(BackupRestore.isEligibleBackupProfile(null, true))
    }

    @Test fun restoreRemainsDisabledUntilSeparatelyApproved() {
        assertFalse(BackupRestore.isRestoreEnabled())
    }

    @Test fun capsArchiveEntriesForBothFoodAndProgressPhotos() {
        assertTrue(BackupRestore.isWithinArchiveEntryLimit(4))
        assertTrue(BackupRestore.isWithinArchiveEntryLimit(BackupRestore.MAX_ARCHIVE_ENTRIES))
        assertFalse(BackupRestore.isWithinArchiveEntryLimit(BackupRestore.MAX_ARCHIVE_ENTRIES + 1))
        assertFalse(BackupRestore.isWithinArchiveEntryLimit(-1))
    }

    @Test fun acceptsOnlyGeneratedJpegPhotoNames() {
        assertTrue(BackupRestore.isSafePhotoName("123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("../123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("/tmp/123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("photo.png"))
        assertFalse(BackupRestore.isSafePhotoName("..\\escape.jpg"))
    }
}
