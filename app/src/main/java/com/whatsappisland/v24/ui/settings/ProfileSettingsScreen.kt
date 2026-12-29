package com.whatsappisland.v24.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whatsappisland.v24.data.IslandPrefs
import com.whatsappisland.v24.ui.theme.GlassCard
import com.whatsappisland.v24.ui.theme.IslandColors

@Composable
fun ProfileSettingsScreen(
    colors: IslandColors,
    prefs: IslandPrefs,
    isAdminActive: Boolean,
    onToggleAdminAuto: (Boolean) -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onResetProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(colors = colors, radius = 20.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Izin Perangkat Admin (Otomatis)", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    Text(
                        if (isAdminActive) "Aktif • Ketuk untuk mematikan" else "Nonaktif • Ketuk untuk hidupkan otomatis",
                        color = if (isAdminActive) colors.accent else colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = isAdminActive,
                    onCheckedChange = onToggleAdminAuto,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.accent
                    )
                )
            }
        }

        GlassCard(colors = colors, radius = 20.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Jeda Profil Kerja", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    Text("Pause/aktifkan ruang kerja tanpa menghapus data", color = colors.textSecondary, fontSize = 12.sp)
                }
                Switch(
                    checked = prefs.isWorkProfilePaused,
                    onCheckedChange = onTogglePause,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.warning
                    )
                )
            }
        }

        Button(
            onClick = onClearCache,
            colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
            Text("Bersihkan Cache Download", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        Button(
            onClick = onResetProfile,
            colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Hapus / Destroy Akun Profil Kerja", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
