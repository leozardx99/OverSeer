package com.overseer.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.overseer.app.model.DeviceLocationState
import com.overseer.app.model.NotificationEntry
import com.overseer.app.model.RemoteSessionState
import com.overseer.app.service.OverseerNotificationListener
import com.overseer.app.service.OverseerTrackingService
import com.overseer.app.ui.theme.DarkCanvas
import com.overseer.app.ui.theme.DarkSurface
import com.overseer.app.ui.theme.DarkSurfaceVariant
import com.overseer.app.ui.theme.OverSeerTheme
import com.overseer.app.ui.theme.TextSecondary
import com.overseer.app.ui.theme.YouthBlueLight
import com.overseer.app.ui.theme.YouthBluePrimary

private enum class OverseerTab(val label: String) {
    OVERVIEW("Dashboard"),
    GPS("GPS Live"),
    NOTIFICATIONS("Notifikasi"),
    REMOTE("Mirror & Cam")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OverSeerTheme {
                OverSeerApp()
            }
        }
    }
}

@Composable
fun OverSeerApp() {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(OverseerTab.OVERVIEW) }
    var selectedAppFilter by remember { mutableStateOf("Semua") }
    var remoteState by remember { mutableStateOf(RemoteSessionState()) }

    val notifications by OverseerNotificationListener.notifications.collectAsState()
    val locationState by OverseerTrackingService.locationState.collectAsState()
    var isTracking by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val locGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locGranted) {
            val intent = Intent(context, OverseerTrackingService::class.java).apply {
                action = OverseerTrackingService.ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
            isTracking = true
        }
    }

    fun startTrackingWithPermissions() {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    fun stopTracking() {
        val intent = Intent(context, OverseerTrackingService::class.java).apply {
            action = OverseerTrackingService.ACTION_STOP
        }
        context.startService(intent)
        isTracking = false
    }

    Scaffold(
        containerColor = DarkCanvas,
        bottomBar = {
            NavigationBar(containerColor = DarkSurface) {
                OverseerTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        OverseerTab.OVERVIEW -> Icons.Rounded.NotificationsActive
                        OverseerTab.GPS -> Icons.Rounded.LocationOn
                        OverseerTab.NOTIFICATIONS -> Icons.Rounded.FilterList
                        OverseerTab.REMOTE -> Icons.Rounded.ScreenShare
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = YouthBlueLight,
                            selectedTextColor = YouthBlueLight,
                            indicatorColor = YouthBluePrimary.copy(alpha = 0.20f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                OverseerTab.OVERVIEW -> OverviewScreen(
                    locationState = locationState,
                    notificationCount = notifications.size,
                    isTracking = isTracking,
                    onStartTracking = { startTrackingWithPermissions() },
                    onStopTracking = { stopTracking() },
                    onOpenNotificationAccess = {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    onNavigateTab = { selectedTab = it }
                )

                OverseerTab.GPS -> Life360StyleGpsScreen(
                    locationState = locationState,
                    isTracking = isTracking,
                    onToggleTracking = {
                        if (isTracking) stopTracking() else startTrackingWithPermissions()
                    }
                )

                OverseerTab.NOTIFICATIONS -> NotificationHistoryScreen(
                    notifications = notifications,
                    selectedFilter = selectedAppFilter,
                    onSelectFilter = { selectedAppFilter = it },
                    onOpenListenerSettings = {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }
                )

                OverseerTab.REMOTE -> RemoteMirrorCameraScreen(
                    remoteState = remoteState,
                    onToggleMirror = {
                        val next = !remoteState.isMirroringActive
                        remoteState = remoteState.copy(
                            isMirroringActive = next,
                            statusMessage = if (next) {
                                "Menunggu persetujuan MediaProjection di perangkat target"
                            } else {
                                "Sesi Screen Mirroring dihentikan"
                            }
                        )
                    },
                    onToggleCamera = {
                        val next = !remoteState.isCameraSessionActive
                        remoteState = remoteState.copy(
                            isCameraSessionActive = next,
                            statusMessage = if (next) {
                                "Menunggu izin kamera & konfirmasi pengguna target"
                            } else {
                                "Sesi Remote Camera dihentikan"
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun OverviewScreen(
    locationState: DeviceLocationState,
    notificationCount: Int,
    isTracking: Boolean,
    onStartTracking: () -> Unit,
    onStopTracking: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onNavigateTab: (OverseerTab) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "OverSeer",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = YouthBlueLight
                    )
                    Text(
                        text = "Kontrol Perangkat & Pantauan Real-Time",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (isTracking) YouthBluePrimary.copy(alpha = 0.22f)
                            else DarkSurfaceVariant
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isTracking) "LIVE" else "STANDBY",
                        color = if (isTracking) YouthBlueLight else TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = locationState.deviceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Koordinat: ${String.format("%.5f", locationState.latitude)}, ${String.format("%.5f", locationState.longitude)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = if (isTracking) onStopTracking else onStartTracking,
                            colors = ButtonDefaults.buttonColors(containerColor = YouthBluePrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (isTracking) "Stop GPS" else "Mulai GPS")
                        }
                        OutlinedButton(
                            onClick = onOpenNotificationAccess,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Izin Notif", color = YouthBlueLight)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickStatCard(
                    title = "Notifikasi",
                    value = notificationCount.toString(),
                    subtitle = "Terekam",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(OverseerTab.NOTIFICATIONS) }
                )
                QuickStatCard(
                    title = "Baterai",
                    value = "${locationState.batteryPercent}%",
                    subtitle = locationState.lastUpdated,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(OverseerTab.GPS) }
                )
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = YouthBlueLight
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun Life360StyleGpsScreen(
    locationState: DeviceLocationState,
    isTracking: Boolean,
    onToggleTracking: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Real-Time GPS",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = YouthBlueLight
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF132238), Color(0xFF0E1726))
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(YouthBluePrimary.copy(alpha = 0.25f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (locationState.isMoving) "Sedang Bergerak" else "Diam / Parkir",
                        color = YouthBlueLight,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Text(
                    text = "${String.format("%.6f", locationState.latitude)}, ${String.format("%.6f", locationState.longitude)}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Kecepatan: ${String.format("%.1f", locationState.speedKmh)} km/j",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(YouthBluePrimary.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(YouthBlueLight)
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(YouthBluePrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = locationState.deviceName.take(1).uppercase(),
                                color = YouthBlueLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = locationState.deviceName,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${locationState.addressLabel} • ${locationState.lastUpdated}",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = YouthBlueLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${locationState.batteryPercent}%",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Button(
                    onClick = onToggleTracking,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = YouthBluePrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isTracking) "Hentikan Pelacakan GPS" else "Aktifkan Pelacakan GPS")
                }
            }
        }
    }
}

@Composable
private fun NotificationHistoryScreen(
    notifications: List<NotificationEntry>,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onOpenListenerSettings: () -> Unit
) {
    val filters = remember(notifications) {
        listOf("Semua") + notifications.map { it.appName }.distinct()
    }

    val filteredList = remember(notifications, selectedFilter) {
        if (selectedFilter == "Semua") notifications
        else notifications.filter { it.appName == selectedFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Notification History",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = YouthBlueLight
            )
            OutlinedButton(onClick = onOpenListenerSettings) {
                Text("Akses Notif", color = YouthBlueLight)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filterName ->
                val isSelected = selectedFilter == filterName
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectFilter(filterName) },
                    label = { Text(filterName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = YouthBluePrimary,
                        selectedLabelColor = Color.White,
                        containerColor = DarkSurfaceVariant,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        if (filteredList.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Belum ada notifikasi masuk",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Pastikan izin Notification Listener telah diaktifkan di Pengaturan Android, lalu kirim notifikasi uji coba.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredList, key = { it.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.appName,
                                    color = YouthBlueLight,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = item.timestamp,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (item.content.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.content,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteMirrorCameraScreen(
    remoteState: RemoteSessionState,
    onToggleMirror: () -> Unit,
    onToggleCamera: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Screen Mirror & Remote Camera",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = YouthBlueLight
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Status Sesi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = remoteState.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "Catatan OS Android: MediaProjection (Screen Mirroring) dan akses kamera selalu memerlukan persetujuan/interaksi eksplisit di perangkat target serta notifikasi layanan aktif.",
                    style = MaterialTheme.typography.bodySmall,
                    color = YouthBlueLight
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ScreenShare, contentDescription = null, tint = YouthBlueLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Live Screen Mirroring", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onToggleMirror,
                    colors = ButtonDefaults.buttonColors(containerColor = YouthBluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (remoteState.isMirroringActive) "Hentikan Mirroring" else "Siapkan Sesi Mirroring")
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = YouthBlueLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Remote Camera Preview", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onToggleCamera,
                    colors = ButtonDefaults.buttonColors(containerColor = YouthBluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (remoteState.isCameraSessionActive) "Hentikan Kamera" else "Siapkan Sesi Kamera")
                }
            }
        }
    }
}
