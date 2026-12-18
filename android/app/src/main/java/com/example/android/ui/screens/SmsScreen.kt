package com.example.android.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.android.data.ApiClient
import com.example.android.data.SmsRepository
import com.example.android.models.SmsMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okio.IOException
import retrofit2.HttpException

@Composable
fun SmsScreen() {

    val context = LocalContext.current

    val repository = remember {
        SmsRepository(context)
    }

    var senders by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    var messages by remember {
        mutableStateOf<List<SmsMessage>>(emptyList())
    }

    var allowedSenders by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    var senderInput by remember {
        mutableStateOf("")
    }

    var refreshCount by remember {
        mutableStateOf(0)
    }

    var error by remember {
        mutableStateOf("")
    }

    var hasPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_SMS
            ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_LOCAL_NETWORK,
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED

    fun localNetworkGranted(): Boolean =
        Build.VERSION.SDK_INT < 37 ||
                isGranted(Manifest.permission.ACCESS_LOCAL_NETWORK)

    var hasLocalNetworkPermission by remember {
        mutableStateOf(localNetworkGranted())
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasPermissions = isGranted(Manifest.permission.READ_SMS)
        hasLocalNetworkPermission = localNetworkGranted()
    }

    LaunchedEffect(
        hasPermissions,
        allowedSenders,
        refreshCount,
    ) {
        senders = emptySet()
        messages = emptyList()
        error = ""

        if(hasPermissions) {
            try {
                senders = withContext(Dispatchers.IO) {
                    repository.getSenders()
                }

                messages = withContext(Dispatchers.IO) {
                    repository.getMessages(allowedSenders)
                }
            } catch (e: SecurityException) {
                error = "SMS access is unavailable."
            }
        }
    }

    var connectionStatus by remember { mutableStateOf("Not checked") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = 8.dp,
            alignment = Alignment.CenterVertically,
        )
    ) {
        Text(
            text = "My messages",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = {
                scope.launch {
                    connectionStatus = "Connecting..."

                    try {
                        val response = ApiClient.api.health()
                        connectionStatus = "Server: ${response.status}"
                    } catch (e: IOException) {
                        connectionStatus = "Network error: ${e.message}"
                    } catch (e: HttpException) {
                        connectionStatus = "HTTP error: ${e.code()}"
                    }
                }
            }
        ) { Text("Test API connection") }

        Text(connectionStatus)

        if(!hasPermissions) {
            Button(
                onClick = {
                    val required = buildList {
                        add(Manifest.permission.READ_SMS)

                        if(Build.VERSION.SDK_INT >= 37) {
                            add(Manifest.permission.ACCESS_LOCAL_NETWORK)
                        }
                    }

                    val missing = required.filter { !isGranted(it) }

                    if(missing.isNotEmpty()) {
                        permissionsLauncher.launch(missing.toTypedArray())
                    } else {
                        hasPermissions = true
                        hasLocalNetworkPermission = true
                    }
                }
            ) {
                Text("Grant permissions")
            }

            return@Column
        }

        OutlinedTextField(
            value = senderInput,
            onValueChange = { senderInput = it },
            label = { Text("Allowed senders" ) },
            modifier = Modifier.fillMaxWidth()
        )

        Row {
            Button(
                onClick = {
                    if(senderInput.isNotBlank()) {
                        if(senderInput.trim() in senders) {
                            allowedSenders = allowedSenders + senderInput.trim()
                            senderInput = ""
                        }
                    }
                }
            ) {
                Text("Add sender")
            }

            TextButton(
                onClick = { refreshCount++ }
            ) {
                Text("Refresh")
            }
        }

        if(error.isNotEmpty()) {
            Text(error)
        }

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(messages, key = { it.id }) { sms ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sms.sender,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            allowedSenders = allowedSenders - sms.sender
                        }
                    ) {
                        Text("Remove")
                    }
                }

                Text(sms.body)

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}
