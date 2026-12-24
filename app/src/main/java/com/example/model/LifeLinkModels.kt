package com.example.model

enum class AppScreen {
    ONBOARDING,
    REGISTRATION,
    DASHBOARD,
    SENSORS,
    CONTACTS,
    HISTORY,
    ACCIDENT_COUNTDOWN,
    EMERGENCY_ALERT,
    FAMILY_VIEW
}

enum class ProtectionStatus {
    PROTECTED,
    PAUSED,
    ACCIDENT_DETECTED,
    ALERT_SENT
}

enum class IncidentStatus(val label: String) {
    ALERT_SENT("Alert Sent"),
    CANCELLED_SAFE("Cancelled (Safe)"),
    MANUAL_SOS("Manual SOS Sent")
}

enum class IncidentFilter(val label: String) {
    ALL("All"),
    SENT("Alert Sent"),
    SAFE("Safe"),
    SOS("Manual SOS")
}

enum class DeliveryStepState {
    PENDING,
    SENDING,
    DELIVERED
}

data class UserProfile(
    val fullName: String = "Arjun Reddy",
    val mobileNumber: String = "+91 98480 41920",
    val email: String = "arjun.reddy@hyderabadmail.in",
    val bloodGroup: String = "O+"
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val relation: String,
    val isPrimary: Boolean = false
)

data class SensorPoint(
    val accelX: Float,
    val accelY: Float,
    val accelZ: Float,
    val gyroX: Float,
    val gyroY: Float,
    val gyroZ: Float
) {
    val totalG: Float
        get() = kotlin.math.sqrt(accelX * accelX + accelY * accelY + accelZ * accelZ) / 9.81f
}

data class LiveTelemetry(
    val current: SensorPoint = SensorPoint(0.2f, 0.4f, 9.7f, 0.04f, -0.02f, 0.03f),
    val history: List<SensorPoint> = emptyList(),
    val latitude: Double = 17.4435,
    val longitude: Double = 78.3772,
    val speedKmh: Float = 38.4f,
    val batteryPercent: Int = 84,
    val gpsAccuracyMeters: Float = 4.2f,
    val movementStatus: String = "Smooth Driving",
    val locationName: String = "HITEC City Main Rd, Madhapur, Hyderabad",
    val isImpactSpike: Boolean = false
) {
    val formattedCoords: String
        get() = String.format(java.util.Locale.US, "%.4f° N, %.4f° E", latitude, longitude)
}

data class ActiveAlert(
    val timestamp: String,
    val coords: String,
    val locationName: String,
    val peakGForce: Float,
    val triggerType: String,
    val speedBeforeImpact: Int,
    val userRespondedSafe: Boolean = false
)

data class ContactDeliveryStatus(
    val contact: EmergencyContact,
    val smsState: DeliveryStepState = DeliveryStepState.PENDING,
    val pushState: DeliveryStepState = DeliveryStepState.PENDING,
    val timestamp: String = ""
)

data class AccidentIncident(
    val id: String,
    val dateTime: String,
    val locationName: String,
    val coords: String,
    val status: IncidentStatus,
    val incidentType: String,
    val peakGForce: Float,
    val contactsNotified: List<String>,
    val note: String
)

data class DemoWorkflowStep(
    val number: Int,
    val title: String,
    val isCompleted: Boolean
)

data class LifeLinkUiState(
    val currentScreen: AppScreen = AppScreen.ONBOARDING,
    val previousTab: AppScreen = AppScreen.DASHBOARD,
    val userProfile: UserProfile = UserProfile(),
    val protectionStatus: ProtectionStatus = ProtectionStatus.PROTECTED,
    val isProtectionEnabled: Boolean = true,
    val isSensorSimulationRunning: Boolean = true,
    val lastActivity: String = "Monitoring active • Just now • Madhapur",
    val contacts: List<EmergencyContact> = emptyList(),
    val incidents: List<AccidentIncident> = emptyList(),
    val selectedFilter: IncidentFilter = IncidentFilter.ALL,
    val telemetry: LiveTelemetry = LiveTelemetry(),
    val isImpactPhase: Boolean = false,
    val countdownSeconds: Int = 15,
    val activeAlert: ActiveAlert? = null,
    val deliveryStatuses: List<ContactDeliveryStatus> = emptyList(),
    val completedDemoSteps: Set<Int> = setOf(1),
    val toastMessage: String? = null
) {
    fun formattedEmergencyMessage(): String {
        val location = activeAlert?.let { "${it.locationName} (${it.coords})" }
            ?: "${telemetry.locationName} (${telemetry.formattedCoords})"
        return "EMERGENCY ALERT: A possible road accident has been detected involving ${userProfile.fullName}. " +
            "The user has not responded to the safety verification. Please contact them immediately and arrange " +
            "assistance if needed. Last known location: $location."
    }
}
