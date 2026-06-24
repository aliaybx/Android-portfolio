package com.stegocrypt.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.stegocrypt.app.crypto.CryptoEngine
import com.stegocrypt.app.stego.StegoEngine
import com.stegocrypt.app.util.L
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(0) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var message by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var resultMessage by remember { mutableStateOf("") }
    var resultBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val pickLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bmp = context.contentResolver.openInputStream(it)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
            if (bmp != null) {
                L.i("UI") { "Image loaded: ${bmp.width}x${bmp.height}" }
                selectedBitmap = bmp
                resultBitmap = null
                resultMessage = ""
                error = null
            } else {
                error = "Failed to decode image"
            }
        }
    }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri: Uri? ->
        uri?.let {
            resultBitmap?.let { bmp ->
                context.contentResolver.openOutputStream(it)?.use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                    L.i("UI") { "Image saved: $uri" }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("StegoCrypt") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SecondaryTabRow(selectedTabIndex = mode) {
                Tab(selected = mode == 0, onClick = { mode = 0 }, text = { Text("Encode") })
                Tab(selected = mode == 1, onClick = { mode = 1 }, text = { Text("Decode") })
            }

            Spacer(Modifier.height(16.dp))

            Button(onClick = { pickLauncher.launch("image/*") }) {
                Text("Pick Image")
            }

            Spacer(Modifier.height(8.dp))

            selectedBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Selected image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 250.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    "${bmp.width}x${bmp.height}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(16.dp))

            if (mode == 0) {
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Secret Message") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Encryption Key (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        val bmp = selectedBitmap ?: run {
                            error = "Select an image first"; return@Button
                        }
                        val msg = message.ifBlank { " " }
                        val data = if (password.isNotBlank()) {
                            CryptoEngine.encrypt(msg.encodeToByteArray(), password).also {
                                L.i("UI") { "Encrypted: ${it.size} bytes" }
                            }
                        } else {
                            msg.encodeToByteArray()
                        }
                        val result = StegoEngine.encode(bmp, data)
                        if (result.bitmap != null) {
                            resultBitmap = result.bitmap
                            error = null
                            resultMessage = "Encoded successfully!"
                            L.i("UI") { "Stego encode OK" }
                        } else {
                            error = result.error
                            resultBitmap = null
                        }
                    },
                    enabled = selectedBitmap != null
                ) {
                    Text("Encode & Save")
                }
            } else {
                var decodePassword by remember { mutableStateOf("") }

                OutlinedTextField(
                    value = decodePassword,
                    onValueChange = { decodePassword = it },
                    label = { Text("Encryption Key (if used)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        val bmp = selectedBitmap ?: run {
                            error = "Select an image first"; return@Button
                        }
                        val raw = StegoEngine.decode(bmp)
                        if (raw == null) {
                            error = "No hidden message found or corrupted data"
                            resultMessage = ""
                            return@Button
                        }
                        L.i("UI") { "Extracted ${raw.size} raw bytes" }
                        val text = if (decodePassword.isNotBlank()) {
                            val decrypted = CryptoEngine.decrypt(raw, decodePassword)
                            if (decrypted == null) {
                                error = "Wrong key or corrupted data"
                                return@Button
                            }
                            decrypted.decodeToString()
                        } else {
                            raw.decodeToString()
                        }
                        resultMessage = text
                        error = null
                        L.i("UI") { "Decode OK: ${text.length} chars" }
                    },
                    enabled = selectedBitmap != null
                ) {
                    Text("Decode")
                }
            }

            Spacer(Modifier.height(16.dp))

            error?.let { err ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        err,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            if (resultMessage.isNotBlank() && error == null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        resultMessage,
                        modifier = Modifier.padding(12.dp),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            resultBitmap?.let { bmp ->
                Spacer(Modifier.height(8.dp))
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Result image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 250.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { saveLauncher.launch("stego_image.png") }) {
                    Text("Save Result PNG")
                }
            }
        }
    }
}
