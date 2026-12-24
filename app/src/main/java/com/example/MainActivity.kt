package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.ui.screens.AccidentCountdownScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmergencyAlertScreen
import com.example.ui.screens.FamilyAlertScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.SensorMonitorScreen
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LifeLinkTheme
import com.example.ui.theme.SurfaceCard
import com.example.viewmodel.LifeLinkViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            LifeLinkTheme {
                LifeLinkApp()
            }
        }
    }
}

private data class BottomNavTab(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

// Uniform outlined icon family across the entire app
private val primaryTabs = listOf(
    BottomNavTab(AppScreen.DASHBOARD, "Overview", Icons.Outlined.Shield, "nav_dashboard"),
    BottomNavTab(AppScreen.SENSORS, "Sensors", Icons.Outlined.Sensors, "nav_sensors"),
    BottomNavTab(AppScreen.CONTACTS, "Contacts", Icons.Outlined.Contacts, "nav_contacts"),
    BottomNavTab(AppScreen.HISTORY, "History", Icons.Outlined.History, "nav_history")
)

@Composable
fun LifeLinkApp(
    viewModel: LifeLinkViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val message = uiState.toastMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
            viewModel.clearToast()
        }
    }

    val showChromeNav = uiState.currentScreen in setOf(
        AppScreen.DASHBOARD,
        AppScreen.SENSORS,
        AppScreen.CONTACTS,
        AppScreen.HISTORY
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        val useNavRail = maxWidth >= 600.dp && showChromeNav

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CanvasBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = InkPrimary,
                        contentColor = SurfaceCard,
                        actionColor = BrandGreenSoft
                    )
                }
            },
            bottomBar = {
                if (showChromeNav && !useNavRail) {
                    Column {
                        HorizontalDivider(color = BorderHairline, thickness = 1.dp)
                        NavigationBar(
                            containerColor = SurfaceCard,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = uiState.currentScreen == tab.screen
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(tab.screen) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandGreen,
                                        selectedTextColor = BrandGreen,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted,
                                        indicatorColor = BrandGreenSoft
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = SurfaceCard,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = uiState.currentScreen == tab.screen
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.screen) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrandGreen,
                                    selectedTextColor = BrandGreen,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted,
                                    indicatorColor = BrandGreenSoft
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    VerticalDivider(color = BorderHairline, thickness = 1.dp)
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = uiState.currentScreen,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                        },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.ONBOARDING -> OnboardingScreen(
                                onGetStarted = { viewModel.navigateTo(AppScreen.REGISTRATION) },
                                onSkipToDemo = { viewModel.navigateTo(AppScreen.DASHBOARD) }
                            )
                            AppScreen.REGISTRATION -> RegistrationScreen(
                                existingProfile = uiState.userProfile,
                                existingContacts = uiState.contacts,
                                onBack = { viewModel.navigateBack() },
                                onSaveProfile = { name, mobile, email, blood, pName, pPhone, sName, sPhone ->
                                    viewModel.saveProfile(name, mobile, email, blood, pName, pPhone, sName, sPhone)
                                }
                            )
                            AppScreen.DASHBOARD -> DashboardScreen(
                                uiState = uiState,
                                onToggleProtection = viewModel::toggleProtection,
                                onSimulateAccident = viewModel::triggerSimulateAccident,
                                onManualSos = viewModel::triggerManualSos,
                                onOpenSensors = { viewModel.navigateTo(AppScreen.SENSORS) },
                                onOpenContacts = { viewModel.navigateTo(AppScreen.CONTACTS) },
                                onOpenAlertView = { viewModel.navigateTo(AppScreen.EMERGENCY_ALERT) },
                                onResetDemo = viewModel::resetDemonstration,
                                onEditProfile = { viewModel.navigateTo(AppScreen.REGISTRATION) }
                            )
                            AppScreen.SENSORS -> SensorMonitorScreen(
                                uiState = uiState,
                                onToggleStream = viewModel::toggleSensorSimulation,
                                onSimulateAccident = viewModel::triggerSimulateAccident
                            )
                            AppScreen.CONTACTS -> ContactsScreen(
                                contacts = uiState.contacts,
                                onAddContact = viewModel::addContact,
                                onUpdateContact = viewModel::updateContact,
                                onSetPrimary = viewModel::setPrimaryContact,
                                onDeleteContact = viewModel::deleteContact
                            )
                            AppScreen.HISTORY -> HistoryScreen(
                                incidents = uiState.incidents,
                                selectedFilter = uiState.selectedFilter,
                                onSelectFilter = viewModel::setIncidentFilter
                            )
                            AppScreen.ACCIDENT_COUNTDOWN -> AccidentCountdownScreen(
                                uiState = uiState,
                                onImSafe = viewModel::cancelAccidentImSafe,
                                onSendAlertNow = { viewModel.confirmSendEmergencyAlert(autoTriggered = false) }
                            )
                            AppScreen.EMERGENCY_ALERT -> EmergencyAlertScreen(
                                uiState = uiState,
                                onOpenFamilyView = { viewModel.navigateTo(AppScreen.FAMILY_VIEW) },
                                onResetDemo = viewModel::resetDemonstration
                            )
                            AppScreen.FAMILY_VIEW -> FamilyAlertScreen(
                                uiState = uiState,
                                onBack = { viewModel.navigateBack() },
                                onResetDemo = viewModel::resetDemonstration
                            )
                        }
                    }
                }
            }
        }
    }
}
