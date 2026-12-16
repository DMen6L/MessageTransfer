package com.example.android.data

import android.content.Context
import android.provider.Telephony
import com.example.android.models.SmsMessage

class SmsRepository(private val context: Context) {

    fun getMessages(
        allowedSenders: Set<String>
    ): List<SmsMessage> {

        if(allowedSenders.isEmpty()) {
            return emptyList()
        }

        val messages = mutableListOf<SmsMessage>()

        val uri = Telephony.Sms.Inbox.CONTENT_URI

        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )

        val placeholders = allowedSenders.joinToString(",") { "?" }

        val selection = "${Telephony.Sms.ADDRESS} IN ($placeholders)"

        context.contentResolver.query(
            uri,
            projection,
            selection,
            allowedSenders.toTypedArray(),
            "${Telephony.Sms.DATE} DESC"
        )?.use { cursor ->

            val idIndex = cursor.getColumnIndexOrThrow(
                Telephony.Sms._ID
            )

            val senderIndex = cursor.getColumnIndexOrThrow(
                Telephony.Sms.ADDRESS
            )

            val bodyIndex = cursor.getColumnIndexOrThrow(
                Telephony.Sms.BODY
            )

            val dateIndex = cursor.getColumnIndexOrThrow(
                Telephony.Sms.DATE
            )

            while(cursor.moveToNext()) {

                messages.add(
                    SmsMessage(
                        id = cursor.getLong(idIndex),
                        sender = cursor.getString(senderIndex),
                        body = cursor.getString(bodyIndex),
                        timestamp = cursor.getLong(dateIndex),
                    )
                )
            }
        }

        return messages
    }
}