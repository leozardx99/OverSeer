package com.overseer.app.model

data class NotificationEntry(
    val id: String,
    val appName: String,
    val packageName: String,
    val title: String,
    val content: String,
    val timestamp: String
)

data class DeviceLocationState(
    val deviceName: String = "Perangkat Anak",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val addressLabel: String = "Jakarta, Indonesia",
    val speedKmh: Float = 0f,
    val batteryPercent: Int = 86,
    val isMoving: Boolean = false,
    val lastUpdated: String = "Baru saja"
)

data class RemoteSessionState(
    val isMirroringActive: Boolean = false,
    val isCameraSessionActive: Boolean = false,
    val statusMessage: String = "Siap — membutuhkan izin & konfirmasi perangkat target"
)
