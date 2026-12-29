package com.whatsappisland.v24.ui.wizard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.whatsappisland.v24.core.profile.ProfileDiagnostics
import com.whatsappisland.v24.data.IslandPrefs
import com.whatsappisland.v24.ui.theme.GlassCard
import com.whatsappisland.v24.ui.theme.IconBriefcase
import com.whatsappisland.v24.ui.theme.IconShield
import com.whatsappisland.v24.ui.theme.IslandColors

@Composable
fun WorkProfileWizard(
    colors: IslandColors,
    prefs: IslandPrefs,
    diagnostics: ProfileDiagnostics,
    isProvisioning: Boolean,
    errorMessage: String?,
    onRequestAdmin: () -> Unit,
    onStartProvisioning: () -> Unit,
    onResetOldProfile: () -> Unit,
    onFinishToHome: () -> Unit
) {
    // step 0 = Preparation + Device Admin, 1..5 = 5 Reference Wizard Screens
    var step by remember { mutableIntStateOf(if (diagnostics.isAdminActive) 1 else 0) }
    var showRequirements by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isProvisioning) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassCard(colors = colors, radius = 28.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = colors.accent)
                        Text("Menyiapkan profil kerja...", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.textPrimary)
                        Text("Menunggu konfirmasi sistem WhatsApp Island.", color = colors.textSecondary, fontSize = 13.sp)
                    }
                }
            }
            return
        }

        if (errorMessage != null) {
            GlassCard(colors = colors, radius = 20.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Diagnosis Profil Kerja", fontWeight = FontWeight.Bold, color = colors.danger, fontSize = 14.sp)
                    Text(errorMessage, color = colors.textSecondary, fontSize = 12.sp)
                    OutlinedButton(onClick = onResetOldProfile, shape = RoundedCornerShape(999.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("Hapus Profil Lama & Ulangi", color = colors.danger, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "wizard_step",
            modifier = Modifier.weight(1f)
        ) { current ->
            when (current) {
                0 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        GlassCard(colors = colors, radius = 26.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(colors.accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) { IconBriefcase(tint = colors.accent, size = 24.dp) }
                                    Column {
                                        Text("Persiapan Ruang Clone", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = colors.textPrimary)
                                        Text(diagnostics.statusLabel, fontSize = 12.sp, color = colors.accent, fontFamily = FontFamily.Monospace)
                                    }
                                }
                                Text(
                                    "Aktifkan izin Device Admin terlebih dahulu agar sistem dapat membuat Profil Kerja terisolasi untuk 4 aplikasi Anda.",
                                    color = colors.textSecondary,
                                    fontSize = 13.sp
                                )
                                Button(
                                    onClick = {
                                        if (!diagnostics.isAdminActive) {
                                            onRequestAdmin()
                                        }
                                        step = 1
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text("Siapkan Ruang Clone & Profil Kerja", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Layar 1: Mari siapkan profil kerja Anda
                    GlassCard(colors = colors, radius = 28.dp) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Box(
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(colors.accentBlue.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) { IconBriefcase(tint = colors.accentBlue, size = 28.dp) }
                                Text("Mari siapkan profil kerja Anda", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                Text(
                                    "Lihat persyaratan",
                                    color = colors.accentBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                if (showRequirements) {
                                    Text("• Penyimpanan cukup untuk ruang kerja\n• Tidak dikunci kebijakan MDM kantor", color = colors.textSecondary, fontSize = 12.sp)
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(20.dp)).background(colors.surfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        IconBriefcase(tint = colors.accent, size = 34.dp)
                                        IconShield(tint = colors.accentBlue, size = 34.dp)
                                    }
                                }
                            }
                            Button(
                                onClick = { step = 2 },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Terima & lanjutkan", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                2 -> {
                    // Layar 2: Aplikasi kerja disimpan dalam profil kerja Anda
                    GlassCard(colors = colors, radius = 28.dp) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("Aplikasi kerja disimpan dalam profil kerja Anda", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                Text("Menyiapkan profil kerja...", color = colors.textSecondary, fontSize = 13.sp)
                                LinearProgressIndicator(color = colors.accentBlue, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(colors.surfaceElevated).padding(horizontal = 16.dp, vertical = 8.dp)) {
                                        Text("Personal", color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(colors.accentBlue).padding(horizontal = 16.dp, vertical = 8.dp)) {
                                        Text("Work", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 10.dp)) {
                                    listOf(0xFF25D366, 0xFF3B82F6, 0xFF8B5CF6, 0xFF0EA5E9).forEach { hex ->
                                        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(hex).copy(alpha = 0.85f)))
                                    }
                                }
                            }
                            Button(
                                onClick = { step = 3 },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Berikutnya", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                3 -> {
                    // Layar 3: Data dalam profil kerja Anda dapat dilihat oleh admin IT Anda
                    GlassCard(colors = colors, radius = 28.dp) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("Data dalam profil kerja Anda dapat dilihat oleh admin IT Anda", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                Box(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                        .background((if (diagnostics.isMdmManaged) colors.warning else colors.accent).copy(alpha = 0.14f))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        if (diagnostics.isMdmManaged) "Perhatian: Terdeteksi MDM/IT eksternal."
                                        else "Status Aman / Lokal: Tidak terikat MDM perusahaan.",
                                        color = if (diagnostics.isMdmManaged) colors.warning else colors.accent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Button(
                                onClick = { step = 4 },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Berikutnya", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                4 -> {
                    // Layar 4: Konfirmasi luar profil
                    GlassCard(colors = colors, radius = 28.dp) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("Mari siapkan profil kerja Anda", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(colors.warning.copy(alpha = 0.16f)).padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text("Anda saat ini dengan menggunakan aplikasi di luar profil kerja", color = colors.warning, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Button(
                                onClick = {
                                    if (diagnostics.hasWorkProfile) {
                                        step = 5
                                    } else {
                                        onStartProvisioning()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Terima & lanjutkan", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                else -> {
                    // Layar 5: Setelan profil kerja
                    var workAppsOn by remember { mutableStateOf(!prefs.isWorkProfilePaused) }
                    var contactsOn by remember { mutableStateOf(prefs.crossProfileContacts) }
                    var calendarOn by remember { mutableStateOf(prefs.crossProfileCalendar) }
                    GlassCard(colors = colors, radius = 28.dp) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Setelan profil kerja", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Aplikasi kerja", color = colors.textPrimary, modifier = Modifier.weight(1f))
                                    Switch(checked = workAppsOn, onCheckedChange = { workAppsOn = it; prefs.isWorkProfilePaused = !it })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Telusuri aplikasi pribadi untuk menemukan kontak direktori kerja", color = colors.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    Switch(checked = contactsOn, onCheckedChange = { contactsOn = it; prefs.crossProfileContacts = it })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Kalender lintas profil", color = colors.textPrimary, modifier = Modifier.weight(1f))
                                    Switch(checked = calendarOn, onCheckedChange = { calendarOn = it; prefs.crossProfileCalendar = it })
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Jika dinonaktifkan, aplikasi kerja dijeda dan tidak dapat diakses atau mengirimkan notifikasi",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Button(
                                onClick = {
                                    prefs.wizardDone = true
                                    onFinishToHome()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Buka Layar HP Clone", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
