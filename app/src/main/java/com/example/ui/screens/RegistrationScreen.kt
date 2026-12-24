package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.EmergencyContact
import com.example.model.UserProfile
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.SimulatedNoticeRow
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceCard

@Composable
fun RegistrationScreen(
    existingProfile: UserProfile,
    existingContacts: List<EmergencyContact>,
    onBack: () -> Unit,
    onSaveProfile: (
        fullName: String,
        mobileNumber: String,
        email: String,
        bloodGroup: String,
        primaryName: String,
        primaryPhone: String,
        secondaryName: String,
        secondaryPhone: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val primaryDefault = existingContacts.firstOrNull { it.isPrimary } ?: existingContacts.firstOrNull()
    val secondaryDefault = existingContacts.firstOrNull { it.id != primaryDefault?.id }

    var fullName by remember { mutableStateOf(existingProfile.fullName) }
    var mobileNumber by remember { mutableStateOf(existingProfile.mobileNumber) }
    var email by remember { mutableStateOf(existingProfile.email) }
    var bloodGroup by remember { mutableStateOf(existingProfile.bloodGroup) }
    var primaryName by remember { mutableStateOf(primaryDefault?.name ?: "Lakshmi Reddy") }
    var primaryPhone by remember { mutableStateOf(primaryDefault?.phone ?: "+91 98490 54321") }
    var secondaryName by remember { mutableStateOf(secondaryDefault?.name ?: "Vikram Reddy") }
    var secondaryPhone by remember { mutableStateOf(secondaryDefault?.phone ?: "+91 90001 67890") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal hairline top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("registration_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = InkPrimary
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            DemoModeBadge(modifier = Modifier.padding(end = 12.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Safety profile",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Details shown on the alert screen if an impact is confirmed.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            SimulatedNoticeRow(
                text = "Pre-filled with sample rider data for quick demonstration. Edit any field freely."
            )

            Spacer(modifier = Modifier.height(24.dp))

            FormSection(title = "Your details") {
                EditorialTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Full name",
                    testTag = "input_full_name"
                )
                EditorialTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it },
                    label = "Mobile number",
                    keyboardType = KeyboardType.Phone,
                    testTag = "input_mobile_number"
                )
                EditorialTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email address",
                    keyboardType = KeyboardType.Email,
                    testTag = "input_email"
                )
                EditorialTextField(
                    value = bloodGroup,
                    onValueChange = { bloodGroup = it },
                    label = "Blood group (optional)",
                    testTag = "input_blood_group"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            FormSection(title = "Primary emergency contact") {
                EditorialTextField(
                    value = primaryName,
                    onValueChange = { primaryName = it },
                    label = "Full name",
                    testTag = "input_primary_contact_name"
                )
                EditorialTextField(
                    value = primaryPhone,
                    onValueChange = { primaryPhone = it },
                    label = "Phone number",
                    keyboardType = KeyboardType.Phone,
                    testTag = "input_primary_contact_phone"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            FormSection(title = "Second contact (optional)") {
                EditorialTextField(
                    value = secondaryName,
                    onValueChange = { secondaryName = it },
                    label = "Full name",
                    testTag = "input_secondary_contact_name"
                )
                EditorialTextField(
                    value = secondaryPhone,
                    onValueChange = { secondaryPhone = it },
                    label = "Phone number",
                    keyboardType = KeyboardType.Phone,
                    testTag = "input_secondary_contact_phone"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Thumb-friendly sticky save bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        onSaveProfile(
                            fullName,
                            mobileNumber,
                            email,
                            bloodGroup,
                            primaryName,
                            primaryPhone,
                            secondaryName,
                            secondaryPhone
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .height(52.dp)
                        .testTag("save_profile_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandGreen,
                        contentColor = SurfaceCard
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                ) {
                    Text(
                        text = "Save profile",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceCard,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun EditorialTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(10.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = InkPrimary,
                fontFeatureSettings = if (keyboardType == KeyboardType.Phone) "tnum" else null
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandGreen,
                unfocusedBorderColor = BorderStrong,
                focusedTextColor = InkPrimary,
                unfocusedTextColor = InkPrimary,
                cursorColor = BrandGreen,
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}
