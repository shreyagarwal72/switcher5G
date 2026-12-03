package com.app.switcher5g.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.switcher5g.ui.theme.PetalMaterialShapes
import com.app.switcher5g.update.UpdateInfo
import com.app.switcher5g.update.UpdateManager
import kotlinx.coroutines.launch

// Proper Update Available Dialog triggered on app start or manual check when a new release is available.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateAvailableDialog(
    updateInfo: UpdateInfo,
    onDismissRequest: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }

    SpectraModalBottomSheet(
        onDismissRequest = { if (!isDownloading) onDismissRequest() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PetalShapedIcon(
                icon = Icons.Rounded.SystemUpdate,
                shape = PetalMaterialShapes.Cookie9Sided,
                size = 60.dp,
                iconSize = 30.dp,
            )
            Text(
                text = "New Update Available! (v${updateInfo.latestVersion})",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "A new version of Switcher 5G is available. What's new:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = com.app.switcher5g.util.MarkdownUtils.parseMarkdown(updateInfo.releaseNotes),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                if (isDownloading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Determinate: the contained indicator morphs in step with the download.
                        PetalContainedLoadingIndicator(
                            size = 48.dp,
                            progress = { downloadProgress },
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Downloading update…",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${(downloadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        },
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!isDownloading) {
                    OutlinedButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Later")
                    }
                }
                Button(
                    enabled = !isDownloading && updateInfo.apkUrl.isNotBlank(),
                    onClick = {
                        isDownloading = true
                        scope.launch {
                            UpdateManager.downloadAndInstallApk(
                                context = context,
                                apkUrl = updateInfo.apkUrl,
                                onProgress = { progress -> downloadProgress = progress },
                            )
                            isDownloading = false
                            onDismissRequest()
                        }
                    },
                    modifier = Modifier.weight(1.4f).bouncyClickable {},
                ) {
                    if (isDownloading) {
                        PetalLoadingIndicator(size = 18.dp)
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isDownloading) "Downloading…" else "Download & Install")
                }
            }
        }
    }
}
