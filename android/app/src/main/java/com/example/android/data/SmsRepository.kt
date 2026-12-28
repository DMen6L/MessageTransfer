package com.example.android.data

import android.content.Context
import android.provider.Telephony
import com.example.android.models.SmsMessage

/** Reads the device's SMS inbox through Android's content provider. Calls require READ_SMS. */
class SmsRepository(private val context: Context) {

    /** Reads only the address column. The set collapses repeated addresses into one choice. */
    fun getSenders(): Set<String> {
        val senders = mutableSetOf<String>()

        val uri = Telephony.Sms.Inbox.CONTENT_URI

        val projection = arrayOf(
            Telephony.Sms.ADDRESS
        )

        context.contentResolver.query(
            uri,
            projection,
            null,
            null,
            null,
        )?.use { cursor ->
            val senderIndex = cursor.getColumnIndexOrThrow(
                Telephony.Sms.ADDRESS
            )

            while (cursor.moveToNext()) {
                senders.add(cursor.getString(senderIndex))
            }
        }

        return senders
    }

    /** Returns inbox messages for the selected addresses, newest first. */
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

        // Each ? matches one address supplied separately in the query's selection arguments.
        val placeholders = allowedSenders.joinToString(",") { "?" }

        val selection = "${Telephony.Sms.ADDRESS} IN ($placeholders)"

        context.contentResolver.query(
            uri,
            projection,
            selection,
            allowedSenders.toTypedArray(),
            "${Telephony.Sms.DATE} DESC"
        )?.use { cursor ->

            // Resolve column positions once, then use them to read each row as an SmsMessage.
            // The surrounding use block closes the cursor when the read finishes.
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

    /** Looks up one sender by its exact inbox address, newest first. */
    fun getMessages(
        sender: String
    ): List<SmsMessage> {

        if(sender.isBlank()) {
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

        val placeholder = sender

        val selection = "${Telephony.Sms.ADDRESS} = ?"

        context.contentResolver.query(
            uri,
            projection,
            selection,
            arrayOf(sender),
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
