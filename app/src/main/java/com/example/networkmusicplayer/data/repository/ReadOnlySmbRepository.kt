package com.example.networkmusicplayer.data.repository

import com.hierynomus.msdtyp.AccessMask
import com.hierynomus.mssmb2.SMB2CreateDisposition
import com.hierynomus.mssmb2.SMB2ShareAccess
import com.hierynomus.smbj.SMBClient
import com.hierynomus.smbj.auth.AuthenticationContext
import com.hierynomus.smbj.share.DiskShare
import com.example.networkmusicplayer.model.SmbConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.EnumSet
import android.os.Environment
import com.hierynomus.msfscc.FileAttributes
import com.hierynomus.mssmb2.SMB2CreateOptions

class ReadOnlySmbRepository {

    private fun buildAuthContext(config: SmbConfig): AuthenticationContext {
        return if (config.isGuest) {
            AuthenticationContext.guest()
        } else {
            AuthenticationContext(
                config.username.trim(),
                config.password.toCharArray(),
                config.domain.trim()
            )
        }
    }

    suspend fun listLocalFiles(config: SmbConfig, directory: File = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)):
            Result<List<File>> = withContext(Dispatchers.IO) { runCatching {
           directory.listFiles()
                ?.filter { it.isFile }
                ?.sortedBy { it.name.lowercase() }
                ?: emptyList()
        }
    }

    suspend fun uploadFile(config: SmbConfig, localFilePath: String, uploadDir: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(config.isValid()) { "Invalid SMB server configuration." }

                SMBClient().use { client ->
                    client.connect(config.host.trim(), config.port).use { connection ->
                        val session = connection.authenticate(buildAuthContext(config))
                        val share = session.connectShare(config.sanitizedShareName()) as DiskShare

                        val localFile = File(localFilePath)
                        val fileName = localFile.name
                        val remotePath = if (uploadDir.isBlank() || uploadDir == "/") {
                            fileName
                        } else {
                            "${uploadDir.trimEnd('/', '\\')}/$fileName"
                        }

                        share.openFile(
                            remotePath,
                            EnumSet.of(AccessMask.GENERIC_WRITE),
                            EnumSet.of(FileAttributes.FILE_ATTRIBUTE_NORMAL),
                            SMB2ShareAccess.ALL,
                            SMB2CreateDisposition.FILE_OVERWRITE_IF,
                            EnumSet.noneOf(SMB2CreateOptions::class.java)
                        ).use { remoteFile ->
                            localFile.inputStream().use { input ->
                                remoteFile.outputStream.use { output ->
                                    input.copyTo(output)
                                }
                            }
                        }
                        Unit
                    }
                }
            }
        }

    suspend fun listFiles(config: SmbConfig, folderPath: String = ""): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(config.isValid()) { "Invalid SMB server configuration." }

                SMBClient().use { client ->
                    client.connect(config.host.trim(), config.port).use { connection ->
                        val session = connection.authenticate(buildAuthContext(config))
                        val share = session.connectShare(config.sanitizedShareName()) as DiskShare

                        share.list(folderPath)
                            .map { it.fileName }
                            .filter { it != "." && it != ".." }
                    }
                }
            }
        }

    suspend fun downloadFile(
        config: SmbConfig,
        remoteFilePath: String,
        localDestination: File
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isValid()) { "Invalid SMB server configuration." }

            SMBClient().use { client ->
                client.connect(config.host.trim(), config.port).use { connection ->
                    val session = connection.authenticate(buildAuthContext(config))
                    val share = session.connectShare(config.sanitizedShareName()) as DiskShare

                    val isDirectory = try {
                        share.folderExists(remoteFilePath)
                    } catch (_: Exception) {
                        false
                    }
                    require(!isDirectory) { "Cannot download '$remoteFilePath' because it is a directory." }

                    val remoteFile = share.openFile(
                        remoteFilePath,
                        EnumSet.of(AccessMask.GENERIC_READ),
                        null,
                        SMB2ShareAccess.ALL,
                        SMB2CreateDisposition.FILE_OPEN,
                        null
                    )

                    remoteFile.use { smbFile ->
                        smbFile.inputStream.use { input ->
                            FileOutputStream(localDestination).use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                    localDestination
                }
            }
        }
    }
}
