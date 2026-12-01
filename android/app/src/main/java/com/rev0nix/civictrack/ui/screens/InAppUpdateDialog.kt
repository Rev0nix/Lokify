package com.rev0nix.civictrack.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.rev0nix.civictrack.model.AppUpdateInfo
import com.rev0nix.civictrack.services.NativeUpdaterService
import com.rev0nix.civictrack.theme.LokifyColors
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

@Composable
fun InAppUpdateDialog(
    updateInfo: AppUpdateInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("") }
    var downloadedFile by remember { mutableStateOf<File?>(null) }
    var downloadComplete by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    Dialog(onDismissRequest = { if (!downloading) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LokifyColors.PrimaryIndigoSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Software Update", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                                Surface(
                                    shape = CircleShape,
                                    color = LokifyColors.EmeraldSoft,
                                    border = BorderStroke(1.dp, LokifyColors.EmeraldBorder)
                                ) {
                                    Text(
                                        "In-App",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = LokifyColors.EmeraldDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text("Lokify ${updateInfo.latestVersion}", fontSize = 12.sp, color = LokifyColors.TextMuted)
                        }
                    }

                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = LokifyColors.TextMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !downloading) { onDismiss() }
                    )
                }

                // Version Diff
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LokifyColors.BgMain,
                    border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current", fontSize = 10.sp, color = LokifyColors.TextMuted)
                            Text(updateInfo.currentVersion, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                        }
                        Text("➔", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LokifyColors.PrimaryIndigo)
                        Column {
                            Text("New Release", fontSize = 10.sp, color = LokifyColors.TextMuted)
                            Text(updateInfo.latestVersion, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.SecondaryEmerald)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Package", fontSize = 10.sp, color = LokifyColors.TextMuted)
                            Text("Lokify.apk", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = LokifyColors.PrimaryIndigo)
                        }
                    }
                }

                // Release Notes
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LokifyColors.BgMain,
                    border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .heightIn(max = 130.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(13.dp))
                            Text("What's New", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.PrimaryIndigo)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(updateInfo.releaseNotes, fontSize = 12.sp, color = LokifyColors.TextSecondary, lineHeight = 17.sp)
                    }
                }

                if (downloading) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LokifyColors.PrimaryIndigoSoft,
                        border = BorderStroke(1.dp, LokifyColors.PrimaryIndigoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(statusText.ifBlank { "Downloading Lokify.apk..." }, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = LokifyColors.PrimaryIndigoDark)
                                Text("$progress%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                            }
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                color = LokifyColors.PrimaryIndigo,
                                trackColor = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                if (errorMsg.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LokifyColors.RoseSoft,
                        border = BorderStroke(1.dp, LokifyColors.RoseBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = LokifyColors.Rose, modifier = Modifier.size(16.dp))
                            Text(errorMsg, fontSize = 11.sp, color = LokifyColors.RoseDark)
                        }
                    }
                }

                if (downloadComplete) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LokifyColors.EmeraldSoft,
                        border = BorderStroke(1.dp, LokifyColors.EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LokifyColors.SecondaryEmerald, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Lokify.apk Downloaded", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                                Text(statusText, fontSize = 11.sp, color = LokifyColors.TextSecondary)
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(12.dp))
                                    Text("Verified Safe & Clean · Official Release", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = LokifyColors.PrimaryIndigo)
                                }
                            }
                        }
                    }
                }

                if (!downloadComplete) {
                    Button(
                        onClick = {
                            downloading = true
                            errorMsg = ""
                            progress = 5
                            statusText = "Connecting to update server..."
                            scope.launch {
                                val res = NativeUpdaterService.downloadApk(context, updateInfo.downloadUrl) { pct, dl, total ->
                                    progress = pct
                                    statusText = if (total > 0) {
                                        val dlMb = String.format(Locale.US, "%.1f", dl / (1024f * 1024f))
                                        val totMb = String.format(Locale.US, "%.1f", total / (1024f * 1024f))
                                        "Downloading: $dlMb MB / $totMb MB"
                                    } else {
                                        "Downloading Lokify.apk..."
                                    }
                                }
                                downloading = false
                                res.onSuccess { file ->
                                    downloadedFile = file
                                    downloadComplete = true
                                    if (activity != null) {
                                        val (_, msg) = NativeUpdaterService.launchInstaller(activity, file)
                                        statusText = msg
                                    }
                                }.onFailure { err ->
                                    errorMsg = err.message ?: "Download failed. Try Direct Link below."
                                }
                            }
                        },
                        enabled = !downloading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LokifyColors.PrimaryIndigo),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (downloading) "Downloading..." else "Update Now (In-App)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Maybe Later", fontSize = 12.sp, color = LokifyColors.TextMuted)
                    }
                } else {
                    Button(
                        onClick = {
                            if (activity != null) {
                                val (_, msg) = NativeUpdaterService.launchInstaller(activity, downloadedFile)
                                statusText = msg
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LokifyColors.SecondaryEmerald),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Install Lokify.apk", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateInfo.downloadUrl)))
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LokifyColors.BgSecondary,
                            contentColor = LokifyColors.PrimaryIndigo
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Install via Direct Link", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Done", fontSize = 12.sp, color = LokifyColors.TextMuted)
                    }
                }
            }
        }
    }
}
