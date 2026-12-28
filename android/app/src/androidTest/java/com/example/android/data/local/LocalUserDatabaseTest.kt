package com.example.android.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocalUserDatabaseTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val filename = "local-users-test-${UUID.randomUUID()}.db"

    private suspend fun withDao(block: suspend (LocalUserDao) -> Unit) {
        val db = Room.databaseBuilder(context, MessageTransferLocalDatabase::class.java, filename).build()
        try {
            block(db.localUserDao())
        } finally {
            db.close()
        }
    }

    @After
    fun deleteTestDatabase() {
        context.deleteDatabase(filename)
    }

    @Test
    fun connectionsKeepTheirIdentityAndSurviveReopening() = runBlocking {
        withDao { dao ->
            dao.saveConnection("acct_42", "  ")
            val unnamed = dao.observeConnections().first().single()
            assertEquals(null, unnamed.displayName)
            assertEquals("acct_42", unnamed.displayLabel)

            dao.saveConnection("acct_42", "Mira")
            dao.saveConnection("acct_42")
            dao.saveConnection("acct_10", "Mira")
            dao.saveConnection("a_guest")
        }

        withDao { dao ->
            val users = dao.observeConnections().first()
            assertEquals(listOf("a_guest", "Mira", "Mira"), users.map { it.displayLabel })
            assertEquals(listOf("a_guest", "acct_10", "acct_42"), users.map { it.accountId })

            dao.removeConnection("acct_10")
            val remaining = dao.observeConnections().first()
            assertEquals(listOf("a_guest", "acct_42"), remaining.map { it.accountId })
        }
    }
}
