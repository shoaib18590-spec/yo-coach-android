package com.yocoach.android.data.local

/**
 * Resource limits for untrusted ZIP input. Keep limits central so the restore path and
 * its unit tests exercise the same policy.
 */
internal object BackupArchivePolicy {
    const val MAX_TOTAL_BYTES = 500L * 1024L * 1024L
    const val MAX_DATABASE_BYTES = 450L * 1024L * 1024L
    const val MAX_PHOTO_BYTES = 20L * 1024L * 1024L
    const val MAX_METADATA_BYTES = 1024L * 1024L
    const val MAX_MANIFEST_BYTES = 256L * 1024L
    const val MAX_ENTRIES = 4096
    const val MAX_PHOTOS = 2048
    private const val MAX_ENTRY_NAME_LENGTH = 240

    fun isSafeEntryName(name: String, isDirectory: Boolean): Boolean =
        !isDirectory &&
            name.length in 1..MAX_ENTRY_NAME_LENGTH &&
            !name.startsWith("/") &&
            !name.contains('\\\\') &&
            name.split('/').none { it.isEmpty() || it == "." || it == ".." }

    fun maxBytesFor(name: String): Long = when (name) {
        "manifest.json" -> MAX_MANIFEST_BYTES
        "settings/profile.json", "settings/coach-sharing.json" -> MAX_METADATA_BYTES
        "database/yo-coach.db" -> MAX_DATABASE_BYTES
        else -> MAX_PHOTO_BYTES
    }
}
