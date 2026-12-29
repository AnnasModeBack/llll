package com.whatsappisland.v24.ui.installer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whatsappisland.v24.data.ManagedPack
import com.whatsappisland.v24.data.PackCatalog
import com.whatsappisland.v24.data.SourceType
import com.whatsappisland.v24.ui.theme.GlassCard
import com.whatsappisland.v24.ui.theme.IslandColors
import java.util.Locale

@Composable
fun InstallerScreen(
    colors: IslandColors,
    installedMap: Map<String, Boolean>,
    progressMap: Map<String, Float>,
    onInstallOne: (ManagedPack) -> Unit,
    onInstallAllOnline: () -> Unit,
    onDownloadCustomUrl: (String) -> Unit,
    onUploadCustomFile: () -> Unit,
    fileNameMap: Map<String, String> = emptyMap(),
    onDestroyWorkProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var customUrl by remember { mutableStateOf("") }
    val customBusy = progressMap["custom_url"]?.let { it < 1f } == true
    val customProg = progressMap["custom_url"] ?: 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(colors = colors, radius = 20.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Upload / Link APK & APKS", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    OutlinedTextField(
                        value = customUrl,
                        onValueChange = { customUrl = it },
                        placeholder = { Text("https://.../app.apk atau .apks / .xapk", fontSize = 12.sp, color = colors.textSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.border
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { if (customUrl.isNotBlank() && !customBusy) onDownloadCustomUrl(customUrl) },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Text(if (customBusy) "Proses..." else "Download Link", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { if (!customBusy) onUploadCustomFile() },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Text("Upload APK/APKS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (customBusy) {
                        LinearProgressIndicator(
                            progress = { customProg },
                            color = colors.accentBlue,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp))
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onInstallAllOnline,
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Download & Install Online (Proton + Super Proxy)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        items(PackCatalog.items) { pack ->
            val installed = installedMap[pack.id] == true
            val prog = progressMap[pack.id]
            val busy = prog != null && prog < 1f
            val btnText = when {
                busy -> "..."
                installed -> "Ulang"
                pack.sourceType == SourceType.LOCAL_OR_CLONE -> "Pilih File"
                else -> "Download"
            }

            GlassCard(colors = colors, radius = 20.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pack.name, fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
                            Text(
                                String.format(Locale.US, "%s • %s • ~%.1f MB", pack.name, fileNameMap[pack.id] ?: pack.formatLabel, pack.estSizeMb),
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Button(
                            onClick = { if (!busy) onInstallOne(pack) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (installed) colors.accentBlue else colors.accent
                            ),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(btnText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (busy) {
                        LinearProgressIndicator(
                            progress = { prog ?: 0f },
                            color = colors.accent,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp))
                        )
                    } else if (installed) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.accent.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Terpasang di Profil Kerja", color = colors.accent, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onDestroyWorkProfile,
                colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp).padding(bottom = 6.dp)
            ) {
                Text("Hapus / Destroy Akun Profil Kerja", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
