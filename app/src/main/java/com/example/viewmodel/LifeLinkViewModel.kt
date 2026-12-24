package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AccidentIncident
import com.example.model.ActiveAlert
import com.example.model.AppScreen
import com.example.model.ContactDeliveryStatus
import com.example.model.DeliveryStepState
import com.example.model.EmergencyContact
import com.example.model.IncidentFilter
import com.example.model.IncidentStatus
import com.example.model.LifeLinkUiState
import com.example.model.LiveTelemetry
import com.example.model.ProtectionStatus
import com.example.model.SensorPoint
import com.example.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LifeLinkViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        LifeLinkUiState(
            contacts = defaultContacts(),
            incidents = defaultIncidents(),
            telemetry = initialTelemetry()
        )
    )
    val uiState: StateFlow<LifeLinkUiState> = _uiState.asStateFlow()

    private var sensorJob: Job? = null
    private var countdownJob: Job? = null
    private var deliveryJob: Job? = null
    private var impactPhaseJob: Job? = null
    private var tick = 0f

    init {
        startSensorStream()
    }

    private fun startSensorStream() {
        sensorJob?.cancel()
        sensorJob = viewModelScope.launch {
            while (true) {
                delay(280L)
                val state = _uiState.value
                if (!state.isSensorSimulationRunning) continue

                tick += 0.35f
                val isSpiking = state.isImpactPhase || state.protectionStatus == ProtectionStatus.ACCIDENT_DETECTED

                val nextPoint = if (state.isImpactPhase) {
                    SensorPoint(
                        accelX = (Random.nextFloat() * 14f - 7f) + 21f,
                        accelY = (Random.nextFloat() * 12f - 6f) - 16f,
                        accelZ = (Random.nextFloat() * 10f - 5f) + 18f,
                        gyroX = Random.nextFloat() * 4.5f + 2.8f,
                        gyroY = Random.nextFloat() * 3.8f - 5.2f,
                        gyroZ = Random.nextFloat() * 4.2f + 1.9f
                    )
                } else if (!state.isProtectionEnabled) {
                    SensorPoint(
                        accelX = Random.nextFloat() * 0.25f - 0.12f,
                        accelY = Random.nextFloat() * 0.25f - 0.12f,
                        accelZ = 9.81f + (Random.nextFloat() * 0.16f - 0.08f),
                        gyroX = Random.nextFloat() * 0.04f - 0.02f,
                        gyroY = Random.nextFloat() * 0.04f - 0.02f,
                        gyroZ = Random.nextFloat() * 0.04f - 0.02f
                    )
                } else if (state.protectionStatus == ProtectionStatus.ACCIDENT_DETECTED ||
                    state.protectionStatus == ProtectionStatus.ALERT_SENT
                ) {
                    SensorPoint(
                        accelX = Random.nextFloat() * 0.6f - 0.3f,
                        accelY = Random.nextFloat() * 0.5f - 0.25f,
                        accelZ = 2.4f + (Random.nextFloat() * 0.4f - 0.2f),
                        gyroX = Random.nextFloat() * 0.18f - 0.09f,
                        gyroY = Random.nextFloat() * 0.18f - 0.09f,
                        gyroZ = Random.nextFloat() * 0.12f - 0.06f
                    )
                } else {
                    SensorPoint(
                        accelX = sin(tick.toDouble()).toFloat() * 1.15f + (Random.nextFloat() * 0.6f - 0.3f),
                        accelY = sin((tick * 0.7f + 1.2f).toDouble()).toFloat() * 0.9f + (Random.nextFloat() * 0.5f - 0.25f),
                        accelZ = 9.75f + sin((tick * 1.4f).toDouble()).toFloat() * 0.55f + (Random.nextFloat() * 0.3f - 0.15f),
                        gyroX = sin((tick * 0.9f).toDouble()).toFloat() * 0.35f + (Random.nextFloat() * 0.1f - 0.05f),
                        gyroY = sin((tick * 0.6f + 0.8f).toDouble()).toFloat() * 0.28f + (Random.nextFloat() * 0.1f - 0.05f),
                        gyroZ = sin((tick * 1.1f + 2.1f).toDouble()).toFloat() * 0.24f + (Random.nextFloat() * 0.08f - 0.04f)
                    )
                }

                _uiState.update { current ->
                    val newHistory = (current.telemetry.history + nextPoint).takeLast(32)
                    val newSpeed = when {
                        current.isImpactPhase -> 4f
                        current.protectionStatus == ProtectionStatus.ACCIDENT_DETECTED ||
                            current.protectionStatus == ProtectionStatus.ALERT_SENT -> 0f
                        !current.isProtectionEnabled -> 0f
                        else -> (38f + sin((tick * 0.25f).toDouble()).toFloat() * 9f).coerceAtLeast(18f)
                    }
                    val newMovementStatus = when {
                        current.isImpactPhase -> "SEVERE IMPACT DETECTED"
                        current.protectionStatus == ProtectionStatus.ACCIDENT_DETECTED -> "Post-Impact Stationary"
                        current.protectionStatus == ProtectionStatus.ALERT_SENT -> "Emergency Alert Active"
                        !current.isProtectionEnabled -> "Monitoring Paused"
                        newSpeed > 42f -> "Normal Highway Cruise"
                        else -> "City Commute • Stable"
                    }
                    val latDelta = if (current.isProtectionEnabled && !isSpiking && current.protectionStatus != ProtectionStatus.ALERT_SENT) {
                        0.000018
                    } else 0.0
                    val lngDelta = if (current.isProtectionEnabled && !isSpiking && current.protectionStatus != ProtectionStatus.ALERT_SENT) {
                        0.000012
                    } else 0.0

                    current.copy(
                        telemetry = current.telemetry.copy(
                            current = nextPoint,
                            history = newHistory,
                            speedKmh = newSpeed,
                            latitude = current.telemetry.latitude + latDelta,
                            longitude = current.telemetry.longitude + lngDelta,
                            movementStatus = newMovementStatus,
                            isImpactSpike = isSpiking
                        )
                    )
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { state ->
            val updatedSteps = state.completedDemoSteps.toMutableSet()
            if (screen == AppScreen.SENSORS) updatedSteps.add(3)
            if (screen == AppScreen.FAMILY_VIEW) updatedSteps.add(9)
            val newPrevTab = when (screen) {
                AppScreen.DASHBOARD, AppScreen.SENSORS, AppScreen.CONTACTS, AppScreen.HISTORY -> screen
                else -> state.previousTab
            }
            state.copy(
                currentScreen = screen,
                previousTab = newPrevTab,
                completedDemoSteps = updatedSteps
            )
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            val target = when (state.currentScreen) {
                AppScreen.REGISTRATION -> AppScreen.ONBOARDING
                AppScreen.FAMILY_VIEW -> AppScreen.EMERGENCY_ALERT
                AppScreen.EMERGENCY_ALERT -> AppScreen.DASHBOARD
                AppScreen.ACCIDENT_COUNTDOWN -> AppScreen.DASHBOARD
                AppScreen.SENSORS, AppScreen.CONTACTS, AppScreen.HISTORY -> AppScreen.DASHBOARD
                else -> state.currentScreen
            }
            state.copy(currentScreen = target)
        }
    }

    fun saveProfile(
        fullName: String,
        mobileNumber: String,
        email: String,
        bloodGroup: String,
        primaryName: String,
        primaryPhone: String,
        secondaryName: String,
        secondaryPhone: String
    ) {
        val cleanName = fullName.trim().ifEmpty { "Arjun Reddy" }
        val cleanMobile = mobileNumber.trim().ifEmpty { "+91 98480 12345" }
        val cleanEmail = email.trim().ifEmpty { "arjun.reddy@example.com" }
        val cleanBlood = bloodGroup.trim().ifEmpty { "O+ Positive" }

        val updatedContacts = buildList {
            if (primaryName.isNotBlank() && primaryPhone.isNotBlank()) {
                add(
                    EmergencyContact(
                        id = "c-primary",
                        name = primaryName.trim(),
                        phone = primaryPhone.trim(),
                        relation = "Primary Contact",
                        isPrimary = true
                    )
                )
            }
            if (secondaryName.isNotBlank() && secondaryPhone.isNotBlank()) {
                add(
                    EmergencyContact(
                        id = "c-secondary",
                        name = secondaryName.trim(),
                        phone = secondaryPhone.trim(),
                        relation = "Family Contact",
                        isPrimary = false
                    )
                )
            }
        }.ifEmpty { defaultContacts() }

        _uiState.update { state ->
            state.copy(
                userProfile = UserProfile(
                    fullName = cleanName,
                    mobileNumber = cleanMobile,
                    email = cleanEmail,
                    bloodGroup = cleanBlood
                ),
                contacts = updatedContacts,
                currentScreen = AppScreen.DASHBOARD,
                previousTab = AppScreen.DASHBOARD,
                lastActivity = "Profile saved • Protection armed",
                toastMessage = "Demo profile saved for $cleanName"
            )
        }
    }

    fun toggleProtection(enabled: Boolean) {
        _uiState.update { state ->
            val updatedSteps = state.completedDemoSteps.toMutableSet()
            if (enabled) updatedSteps.add(2)
            state.copy(
                isProtectionEnabled = enabled,
                protectionStatus = if (enabled) ProtectionStatus.PROTECTED else ProtectionStatus.PAUSED,
                lastActivity = if (enabled) {
                    "Protection enabled • Just now • Madhapur"
                } else {
                    "Protection paused by user • Just now"
                },
                completedDemoSteps = updatedSteps,
                toastMessage = if (enabled) {
                    "Simulated accident protection enabled"
                } else {
                    "Simulated accident protection paused"
                }
            )
        }
    }

    fun toggleSensorSimulation() {
        _uiState.update { state ->
            state.copy(isSensorSimulationRunning = !state.isSensorSimulationRunning)
        }
    }

    fun triggerSimulateAccident() {
        countdownJob?.cancel()
        impactPhaseJob?.cancel()
        deliveryJob?.cancel()

        val now = currentTimestamp()
        val coords = _uiState.value.telemetry.formattedCoords
        val location = _uiState.value.telemetry.locationName
        val preSpeed = _uiState.value.telemetry.speedKmh.toInt().coerceAtLeast(32)

        _uiState.update { state ->
            val updatedSteps = state.completedDemoSteps.toMutableSet().apply {
                add(4)
                add(5)
            }
            state.copy(
                isProtectionEnabled = true,
                isSensorSimulationRunning = true,
                protectionStatus = ProtectionStatus.ACCIDENT_DETECTED,
                isImpactPhase = true,
                countdownSeconds = 15,
                currentScreen = AppScreen.ACCIDENT_COUNTDOWN,
                lastActivity = "POSSIBLE ACCIDENT DETECTED • $now",
                activeAlert = ActiveAlert(
                    timestamp = now,
                    coords = coords,
                    locationName = location,
                    peakGForce = 4.2f,
                    triggerType = "Simulated High-G Impact",
                    speedBeforeImpact = preSpeed
                ),
                completedDemoSteps = updatedSteps
            )
        }

        impactPhaseJob = viewModelScope.launch {
            delay(2400L)
            _uiState.update { state ->
                val updatedSteps = state.completedDemoSteps.toMutableSet().apply { add(6) }
                state.copy(
                    isImpactPhase = false,
                    completedDemoSteps = updatedSteps
                )
            }
            startCountdown()
        }
    }

    fun triggerManualSos() {
        countdownJob?.cancel()
        impactPhaseJob?.cancel()
        deliveryJob?.cancel()

        val now = currentTimestamp()
        val coords = _uiState.value.telemetry.formattedCoords
        val location = _uiState.value.telemetry.locationName

        _uiState.update { state ->
            state.copy(
                isProtectionEnabled = true,
                protectionStatus = ProtectionStatus.ALERT_SENT,
                isImpactPhase = false,
                activeAlert = ActiveAlert(
                    timestamp = now,
                    coords = coords,
                    locationName = location,
                    peakGForce = 0.0f,
                    triggerType = "Manual SOS Button",
                    speedBeforeImpact = state.telemetry.speedKmh.toInt()
                ),
                lastActivity = "Manual SOS triggered • $now",
                completedDemoSteps = state.completedDemoSteps + setOf(7, 8)
            )
        }
        dispatchSimulatedAlert(status = IncidentStatus.MANUAL_SOS, triggerType = "Manual SOS Trigger")
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (_uiState.value.countdownSeconds > 0 &&
                _uiState.value.currentScreen == AppScreen.ACCIDENT_COUNTDOWN
            ) {
                delay(1000L)
                _uiState.update { state ->
                    if (state.currentScreen == AppScreen.ACCIDENT_COUNTDOWN && state.countdownSeconds > 0) {
                        state.copy(countdownSeconds = state.countdownSeconds - 1)
                    } else state
                }
            }
            if (_uiState.value.countdownSeconds == 0 &&
                _uiState.value.currentScreen == AppScreen.ACCIDENT_COUNTDOWN
            ) {
                confirmSendEmergencyAlert(autoTriggered = true)
            }
        }
    }

    fun cancelAccidentImSafe() {
        countdownJob?.cancel()
        impactPhaseJob?.cancel()

        val alert = _uiState.value.activeAlert
        val now = currentTimestamp()
        val newIncident = AccidentIncident(
            id = "inc-${UUID.randomUUID().toString().take(6)}",
            dateTime = alert?.timestamp ?: now,
            locationName = alert?.locationName ?: _uiState.value.telemetry.locationName,
            coords = alert?.coords ?: _uiState.value.telemetry.formattedCoords,
            status = IncidentStatus.CANCELLED_SAFE,
            incidentType = "Impact Verification (Cancelled)",
            peakGForce = alert?.peakGForce ?: 3.8f,
            contactsNotified = emptyList(),
            note = "User tapped \"I'M SAFE\" during the 15-second countdown. No alert sent."
        )

        _uiState.update { state ->
            state.copy(
                protectionStatus = ProtectionStatus.PROTECTED,
                isImpactPhase = false,
                countdownSeconds = 15,
                activeAlert = null,
                currentScreen = AppScreen.DASHBOARD,
                incidents = listOf(newIncident) + state.incidents,
                lastActivity = "False alarm cancelled • I'M SAFE • $now",
                completedDemoSteps = state.completedDemoSteps + 7,
                toastMessage = "Glad you're safe! Demo alert cancelled."
            )
        }
    }

    fun confirmSendEmergencyAlert(autoTriggered: Boolean = false) {
        countdownJob?.cancel()
        impactPhaseJob?.cancel()

        val triggerText = if (autoTriggered) {
            "Auto-Triggered (No Response)"
        } else {
            "User Confirmed Emergency"
        }
        dispatchSimulatedAlert(status = IncidentStatus.ALERT_SENT, triggerType = triggerText)
    }

    private fun dispatchSimulatedAlert(status: IncidentStatus, triggerType: String) {
        val stateNow = _uiState.value
        val alert = stateNow.activeAlert ?: ActiveAlert(
            timestamp = currentTimestamp(),
            coords = stateNow.telemetry.formattedCoords,
            locationName = stateNow.telemetry.locationName,
            peakGForce = 4.2f,
            triggerType = triggerType,
            speedBeforeImpact = stateNow.telemetry.speedKmh.toInt()
        )
        val initialDelivery = stateNow.contacts.map {
            ContactDeliveryStatus(contact = it, smsState = DeliveryStepState.PENDING, pushState = DeliveryStepState.PENDING)
        }

        val newIncident = AccidentIncident(
            id = "inc-${UUID.randomUUID().toString().take(6)}",
            dateTime = alert.timestamp,
            locationName = alert.locationName,
            coords = alert.coords,
            status = status,
            incidentType = triggerType,
            peakGForce = alert.peakGForce,
            contactsNotified = stateNow.contacts.map { it.name },
            note = "Simulated emergency SMS & GPS link dispatched to ${stateNow.contacts.size} registered contacts."
        )

        _uiState.update { state ->
            state.copy(
                protectionStatus = ProtectionStatus.ALERT_SENT,
                isImpactPhase = false,
                currentScreen = AppScreen.EMERGENCY_ALERT,
                activeAlert = alert.copy(triggerType = triggerType),
                deliveryStatuses = initialDelivery,
                incidents = listOf(newIncident) + state.incidents,
                lastActivity = "Emergency alert sent (Simulated) • ${alert.timestamp}",
                completedDemoSteps = state.completedDemoSteps + setOf(7, 8)
            )
        }

        deliveryJob?.cancel()
        deliveryJob = viewModelScope.launch {
            delay(500L)
            for (index in initialDelivery.indices) {
                _uiState.update { state ->
                    val updated = state.deliveryStatuses.mapIndexed { i, item ->
                        if (i == index) item.copy(smsState = DeliveryStepState.SENDING, pushState = DeliveryStepState.SENDING)
                        else item
                    }
                    state.copy(deliveryStatuses = updated)
                }
                delay(700L)
                _uiState.update { state ->
                    val deliveredAt = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date())
                    val updated = state.deliveryStatuses.mapIndexed { i, item ->
                        if (i == index) {
                            item.copy(
                                smsState = DeliveryStepState.DELIVERED,
                                pushState = DeliveryStepState.DELIVERED,
                                timestamp = deliveredAt
                            )
                        } else item
                    }
                    state.copy(deliveryStatuses = updated)
                }
            }
        }
    }

    fun resetDemonstration() {
        countdownJob?.cancel()
        impactPhaseJob?.cancel()
        deliveryJob?.cancel()

        _uiState.update { state ->
            state.copy(
                protectionStatus = ProtectionStatus.PROTECTED,
                isProtectionEnabled = true,
                isSensorSimulationRunning = true,
                isImpactPhase = false,
                countdownSeconds = 15,
                activeAlert = null,
                deliveryStatuses = emptyList(),
                currentScreen = AppScreen.DASHBOARD,
                previousTab = AppScreen.DASHBOARD,
                telemetry = state.telemetry.copy(
                    isImpactSpike = false,
                    movementStatus = "City Commute • Stable",
                    speedKmh = 36.2f
                ),
                lastActivity = "Demo reset • Protection armed • Just now",
                completedDemoSteps = state.completedDemoSteps + 10,
                toastMessage = "Demonstration reset to protected state"
            )
        }
    }

    fun addContact(name: String, phone: String, relation: String, isPrimary: Boolean) {
        val newContact = EmergencyContact(
            id = "c-${UUID.randomUUID().toString().take(6)}",
            name = name.trim(),
            phone = phone.trim(),
            relation = relation.trim().ifEmpty { "Family" },
            isPrimary = isPrimary
        )
        _uiState.update { state ->
            val currentList = if (isPrimary) {
                state.contacts.map { it.copy(isPrimary = false) }
            } else state.contacts
            val finalList = (currentList + newContact).let { list ->
                if (list.none { it.isPrimary } && list.isNotEmpty()) {
                    list.mapIndexed { i, c -> c.copy(isPrimary = i == 0) }
                } else list
            }
            state.copy(
                contacts = finalList,
                toastMessage = "${newContact.name} added to emergency contacts"
            )
        }
    }

    fun updateContact(contactId: String, name: String, phone: String, relation: String, isPrimary: Boolean) {
        _uiState.update { state ->
            val updated = state.contacts.map { c ->
                when {
                    c.id == contactId -> c.copy(
                        name = name.trim(),
                        phone = phone.trim(),
                        relation = relation.trim().ifEmpty { "Family" },
                        isPrimary = isPrimary
                    )
                    isPrimary -> c.copy(isPrimary = false)
                    else -> c
                }
            }
            val safeUpdated = if (updated.none { it.isPrimary } && updated.isNotEmpty()) {
                updated.mapIndexed { i, c -> c.copy(isPrimary = i == 0) }
            } else updated
            state.copy(
                contacts = safeUpdated,
                toastMessage = "Updated ${name.trim()}"
            )
        }
    }

    fun setPrimaryContact(contactId: String) {
        _uiState.update { state ->
            val updated = state.contacts.map { c ->
                c.copy(isPrimary = c.id == contactId)
            }
            val primaryName = updated.firstOrNull { it.isPrimary }?.name ?: "Contact"
            state.copy(
                contacts = updated,
                toastMessage = "$primaryName set as Primary Contact"
            )
        }
    }

    fun deleteContact(contactId: String) {
        _uiState.update { state ->
            if (state.contacts.size <= 1) {
                return@update state.copy(toastMessage = "Keep at least one emergency contact")
            }
            val remaining = state.contacts.filterNot { it.id == contactId }
            val safeRemaining = if (remaining.none { it.isPrimary }) {
                remaining.mapIndexed { i, c -> c.copy(isPrimary = i == 0) }
            } else remaining
            state.copy(
                contacts = safeRemaining,
                toastMessage = "Emergency contact removed"
            )
        }
    }

    fun setIncidentFilter(filter: IncidentFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun currentTimestamp(): String {
        return SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US).format(Date())
    }

    private fun initialTelemetry(): LiveTelemetry {
        val seedHistory = List(32) { i ->
            val t = i * 0.35f
            SensorPoint(
                accelX = sin(t.toDouble()).toFloat() * 1.1f,
                accelY = sin((t * 0.7f + 1.2f).toDouble()).toFloat() * 0.85f,
                accelZ = 9.75f + sin((t * 1.4f).toDouble()).toFloat() * 0.45f,
                gyroX = sin((t * 0.9f).toDouble()).toFloat() * 0.3f,
                gyroY = sin((t * 0.6f + 0.8f).toDouble()).toFloat() * 0.25f,
                gyroZ = sin((t * 1.1f + 2.1f).toDouble()).toFloat() * 0.2f
            )
        }
        return LiveTelemetry(
            current = seedHistory.last(),
            history = seedHistory
        )
    }

    private fun defaultContacts(): List<EmergencyContact> = listOf(
        EmergencyContact(
            id = "c-1",
            name = "Lakshmi Reddy",
            phone = "+91 98490 54321",
            relation = "Mother",
            isPrimary = true
        ),
        EmergencyContact(
            id = "c-2",
            name = "Vikram Reddy",
            phone = "+91 90001 67890",
            relation = "Brother",
            isPrimary = false
        ),
        EmergencyContact(
            id = "c-3",
            name = "Dr. Kavya Rao",
            phone = "+91 97012 33445",
            relation = "Family Doctor",
            isPrimary = false
        )
    )

    private fun defaultIncidents(): List<AccidentIncident> = listOf(
        AccidentIncident(
            id = "inc-101",
            dateTime = "Dec 21, 2026 • 07:42 PM",
            locationName = "Gachibowli Flyover, Hyderabad",
            coords = "17.4401° N, 78.3489° E",
            status = IncidentStatus.ALERT_SENT,
            incidentType = "Simulated Auto-Alert (Timeout)",
            peakGForce = 4.6f,
            contactsNotified = listOf("Lakshmi Reddy", "Vikram Reddy"),
            note = "Simulated severe deceleration followed by 15s unresponsiveness during evening demo."
        ),
        AccidentIncident(
            id = "inc-102",
            dateTime = "Dec 18, 2026 • 01:15 PM",
            locationName = "Jubilee Hills Check Post, Hyderabad",
            coords = "17.4290° N, 78.4126° E",
            status = IncidentStatus.CANCELLED_SAFE,
            incidentType = "Hard Braking Detection",
            peakGForce = 2.9f,
            contactsNotified = emptyList(),
            note = "Pothole / sudden brake test triggered verification. User cancelled within 4 seconds."
        ),
        AccidentIncident(
            id = "inc-103",
            dateTime = "Dec 12, 2026 • 09:20 PM",
            locationName = "Mindspace Junction, Madhapur",
            coords = "17.4416° N, 78.3804° E",
            status = IncidentStatus.MANUAL_SOS,
            incidentType = "Manual SOS Drill",
            peakGForce = 0.0f,
            contactsNotified = listOf("Lakshmi Reddy", "Vikram Reddy", "Dr. Kavya Rao"),
            note = "Routine safety drill demonstrating instant manual SOS broadcast to all contacts."
        )
    )

    override fun onCleared() {
        sensorJob?.cancel()
        countdownJob?.cancel()
        deliveryJob?.cancel()
        impactPhaseJob?.cancel()
        super.onCleared()
    }
}
