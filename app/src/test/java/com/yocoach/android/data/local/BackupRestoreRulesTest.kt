package com.yocoach.android.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRestoreRulesTest {
    @Test fun acceptsOnlyGeneratedJpegPhotoNames() {
        assertTrue(BackupRestore.isSafePhotoName("123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("../123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("/tmp/123e4567-e89b-12d3-a456-426614174000.jpg"))
        assertFalse(BackupRestore.isSafePhotoName("photo.png"))
        assertFalse(BackupRestore.isSafePhotoName("..\\escape.jpg"))
    }
}
