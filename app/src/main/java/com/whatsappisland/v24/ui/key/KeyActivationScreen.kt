package com.whatsappisland.v24.ui.key

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whatsappisland.v24.data.IslandPrefs
import com.whatsappisland.v24.ui.theme.GlassCard
import com.whatsappisland.v24.ui.theme.IconChat
import com.whatsappisland.v24.ui.theme.IconLock
import com.whatsappisland.v24.ui.theme.IslandColors

@Composable
fun KeyActivationScreen(
    colors: IslandColors,
    prefs: IslandPrefs,
    onActivated: () -> Unit
) {
    val context = LocalContext.current
    var keyInput by remember { mutableStateOf(prefs.licenseKey) }
    var showAdminDialog by remember { mutableStateOf(false) }

    val statusText = when {
        prefs.licenseStatus == "active" && prefs.isActivated -> "Aktif"
        prefs.remainingTrialHours() <= 0L -> "Kedaluwarsa"
        else -> "Uji Coba ${prefs.remainingTrialHours()} Jam"
    }
    val statusColor = when (statusText) {
        "Aktif" -> colors.accent
        "Kedaluwarsa" -> colors.danger
        else -> colors.warning
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(colors = colors, radius = 28.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            IconLock(tint = colors.accent, size = 22.dp)
                        }
                        Column {
                            Text("Aktivasi Lisensi", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = colors.textPrimary)
                            Text("WhatsApp Island", fontSize = 12.sp, color = colors.textSecondary, fontFamily = FontFamily.Monospace)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(statusColor.copy(alpha = 0.18f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(statusText, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    singleLine = true,
                    placeholder = { Text("Masukkan key lisensi", color = colors.textSecondary) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val candidate = keyInput.trim()
                        if (candidate.equals("EXPIRED", ignoreCase = true)) {
                            showAdminDialog = true
                        } else {
                            prefs.activateKey(candidate.ifEmpty { "ISLAND-TRIAL-72H" })
                            onActivated()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Verifikasi Key", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                OutlinedButton(
                    onClick = { showAdminDialog = true },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconChat(tint = colors.textPrimary, size = 18.dp)
                    Text("  Hubungi Admin Chat", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }

    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Butuh Key Lisensi?", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = {
                Text(
                    "Jika key Anda kedaluwarsa atau belum punya key, silakan hubungi admin melalui chat untuk aktivasi baru.",
                    color = colors.textSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAdminDialog = false
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(prefs.adminChatUrl)))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text("Hubungi Admin Chat", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAdminDialog = false }) {
                    Text("Tutup", color = colors.textPrimary)
                }
            }
        )
    }
}
