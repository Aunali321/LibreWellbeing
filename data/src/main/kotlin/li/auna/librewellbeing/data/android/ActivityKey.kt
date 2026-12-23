package li.auna.librewellbeing.data.android

import java.security.MessageDigest

private const val KEY_LENGTH = 16

/** Tells activities apart without storing which screens of an app were used. */
fun activityKey(packageName: String, activity: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest("$packageName|$activity".toByteArray())
        .toHexString()
        .take(KEY_LENGTH)
