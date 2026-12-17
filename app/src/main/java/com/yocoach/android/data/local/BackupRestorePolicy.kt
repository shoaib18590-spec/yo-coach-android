package com.yocoach.android.data.local

/**
 * Destructive restore stays disabled until rollback, interruption and device-migration
 * scenarios have passed the dedicated verification phase.
 */
object BackupRestorePolicy {
    const val ENABLED = false
}
