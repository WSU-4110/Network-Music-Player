package com.example.networkmusicplayer.ui.smb

import com.example.networkmusicplayer.model.SmbConfig
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

import java.io.File

@Composable
fun SmbDownloadScreen(
    viewModel: SmbViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var host by remember { mutableStateOf("192.168.4.54") }
    var shareName by remember { mutableStateOf("RaspberryPi NAS") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    val currentConfig = SmbConfig(
        host = host,
        shareName = shareName,
        isGuest = true
        //username = username,
        // password = password
    )
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("SMB Server Connection", style = MaterialTheme.typography.titleLarge)
            Box {
                Button(
                    onClick = { viewModel.listLocalFiles(currentConfig); showDialog = true },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.size(24.dp),
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Up")
                }
                if (showDialog) {
                    FullScreenDialog(onDismiss = { showDialog = false })
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Server IP / Host") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = shareName, onValueChange = { shareName = it }, label = { Text("Share Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.connectAndFetchFiles(currentConfig) },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Connect & List Files")
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        }

        uiState.statusMessage?.let { msg ->
            Text(text = msg, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp))
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(uiState.files) { fileName ->
                ListItem(
                    headlineContent = { Text(fileName) },
                    supportingContent = { Text("Tap to download") },
                    modifier = Modifier.clickable {
                        // Saves directly to app-specific external downloads folder
                        val downloadDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                        viewModel.downloadFile(currentConfig, fileName, downloadDir)

                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenDialog(onDismiss: () -> Unit, viewModel: SmbViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var host by remember { mutableStateOf("192.168.4.54") }
    var shareName by remember { mutableStateOf("RaspberryPi NAS") }

    val currentConfig = SmbConfig(
        host = host,
        shareName = shareName,
        isGuest = true
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("Upload Files") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    actions = {
                        TextButton(onClick = onDismiss) { Text("Done") }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                Text("Select from the list below")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.files) { fileName ->
                        ListItem(
                            headlineContent = { Text(fileName) },
                            supportingContent = { Text("Tap to upload") },
                            modifier = Modifier.clickable {
                                // Uploads to the root folder on the pi
                                val uploadDir = "/"
                                viewModel.uploadFile(currentConfig, fileName, uploadDir)

                            }
                        )
                    }
                }
            }
        }
    }
}