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
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var host by remember { mutableStateOf("100.115.84.38") }
    var shareName by remember { mutableStateOf("RaspberryPi NAS") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var setToDownload by remember { mutableStateOf(true) }

    val currentConfig = SmbConfig(
        host = host,
        shareName = shareName,
        isGuest = true
        //username = username,
        // password = password
    )
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("SMB Server Connection", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = host,
            onValueChange = { host = it },
            label = { Text("Server IP / Host") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = shareName,
            onValueChange = { shareName = it },
            label = { Text("Share Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.connectAndFetchFiles(currentConfig); setToDownload = true},
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f).height(56.dp)
            ) {
                Text("Connect & List Remote Files")

            }
            val localDir =
                context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
                    ?: context.filesDir
            Button(
                onClick = { viewModel.listLocalFiles(currentConfig, localDir);  setToDownload = false},
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f).height(56.dp)
            ) {
                Text("List Local Files to Upload")
              
            }
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        }

        uiState.statusMessage?.let { msg ->
            Text(text = msg, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp))
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (setToDownload) {
            ListSongsToDownload()
        } else {
            ListSongsToUpload()
        }
    }
}

@Composable
fun ListSongsToDownload(
    viewModel: SmbViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var host by remember { mutableStateOf("100.115.84.38") }
    var shareName by remember { mutableStateOf("RaspberryPi NAS") }

    val currentConfig = SmbConfig(
        host = host,
        shareName = shareName,
        isGuest = true
        //username = username,
        // password = password
    )
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(uiState.files) { fileName ->
            ListItem(
                headlineContent = { Text(fileName) },
                supportingContent = { Text("Tap to download") },
                modifier = Modifier.clickable {
                    val downloadDir =
                        context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
                            ?: context.filesDir
                    viewModel.downloadFile(currentConfig, fileName, downloadDir)
                }
            )
        }
    }
}

@Composable
fun ListSongsToUpload(
    viewModel: SmbViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    var host by remember { mutableStateOf("100.115.84.38") }
    var shareName by remember { mutableStateOf("RaspberryPi NAS") }

    val currentConfig = SmbConfig(
        host = host,
        shareName = shareName,
        isGuest = true
        //username = username,
        // password = password
    )
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(uiState.files) { fileName ->
            ListItem(
                headlineContent = { Text(fileName) },
                supportingContent = { Text("Tap to upload") },
                modifier = Modifier.clickable {
                    val uploadDir = "/"
                    viewModel.uploadFile(currentConfig, fileName, uploadDir)
                }
            )
        }
    }
}