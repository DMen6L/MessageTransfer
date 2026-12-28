package com.example.android.models

/**
 * One inbox row. [id] identifies the row on this device, [sender] preserves the provider's
 * address format, and [timestamp] is the received time in milliseconds since the Unix epoch.
 */
data class SmsMessage(
    val id: Long,
    val sender: String,
    val body: String,
    val timestamp: Long,
)
