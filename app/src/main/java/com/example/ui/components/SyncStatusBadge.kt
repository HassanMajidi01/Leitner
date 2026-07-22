package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.SecondaryTeal

@Composable
fun SyncStatusBadge(
    isSyncing: Boolean,
    isOfflineMode: Boolean,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                if (isOfflineMode) Color(0xFFFFF3E0) else Color(0xFFE8F5E9),
                RoundedCornerShape(12.dp)
            )
            .clickable { onSyncClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("sync_status_badge")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = when {
                    isSyncing -> Icons.Default.Sync
                    isOfflineMode -> Icons.Default.CloudOff
                    else -> Icons.Default.CloudDone
                },
                contentDescription = null,
                tint = if (isOfflineMode) Color(0xFFE65100) else CorrectGreen,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = when {
                    isSyncing -> "در حال همگام‌سازی با Liara..."
                    isOfflineMode -> "آفلاین"
                    else -> "متصل به سرور Liara"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isOfflineMode) Color(0xFFE65100) else CorrectGreen
            )
        }
    }
}
