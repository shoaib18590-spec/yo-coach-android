package com.yocoach.android.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRestoreRulesTest {
    @Test fun acceptsCompletedProfilesFromTheMinimumEligibleAge() {
        assertTrue(BackupRestore.isEligibleBackupProfile("14", true))
        assertTrue(BackupRestore.isEligibleBackupProfile("17", true))
        assertTrue(BackupRestore.isEligibleBackupProfile("18", true))
        assertFalse(BackupRestore.isEligibleBackupProfile("13", true))
        assertFalse(BackupRestore.isEligibleBackupProfile("121", true))
        assertFalse(BackupRestore.isEligibleBackupProfile("14", false))
        assertFalse(BackupRestore.isEligibleBackupProfile(null, true))
    }

    @Test fun acceptsOnlyGeneratedJpegPhotoNames() {
        assertTrue(BackupRestore.isSafePhotoName("123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("../123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("/tmp/123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("photo.png"))
        assertFalse(BackupRestore.isSafePhotoName("..\\escape.jpg"))
    }
}
