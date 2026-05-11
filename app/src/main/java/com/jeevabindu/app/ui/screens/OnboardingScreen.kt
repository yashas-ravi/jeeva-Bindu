package com.jeevabindu.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeevabindu.app.data.model.UserProfile
import com.jeevabindu.app.ui.components.BadgeVariant
import com.jeevabindu.app.ui.components.JBBadge
import com.jeevabindu.app.ui.components.JBButton
import com.jeevabindu.app.ui.theme.*
import com.jeevabindu.app.ui.components.LocationPickerActivity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.text.style.TextAlign
import com.jeevabindu.app.ui.components.ButtonVariant

val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
@Composable
fun OnboardingScreen(
    uid: String,
    displayName: String,
    email: String,
    onComplete: (UserProfile) -> Unit,
    isLoading: Boolean
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedBloodGroup by remember { mutableStateOf("O+") }
    var age by remember { mutableStateOf("18") }
    var location by remember { mutableStateOf("") }
    var latitude by remember {
        mutableStateOf<Double?>(null)
    }
    var longitude by remember {
        mutableStateOf<Double?>(null)
    }
    var mobileNo by remember { mutableStateOf(value="") }

    val context = androidx.compose.ui.platform.LocalContext.current

    val locationPickerLauncher =
        androidx.activity.compose.rememberLauncherForActivityResult(
            contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == android.app.Activity.RESULT_OK) {

                val data = result.data

                latitude = data?.getDoubleExtra("lat", 0.0)

                longitude = data?.getDoubleExtra("lng", 0.0)

                location = data?.getStringExtra("locationName")?:"Unknown"
            }
        }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandGray)
            .padding(32.dp)
            .padding(top = 32.dp)
    ) {
        JBBadge("Onboarding $step/2", BadgeVariant.Info)
        Spacer(Modifier.height(12.dp))
        Text(
            "Let's set up your profile",
            style = MaterialTheme.typography.headlineLarge,
            color = Slate900
        )
        Spacer(Modifier.height(36.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally { it } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it } + fadeOut())
                } else {
                    (slideInHorizontally { -it } + fadeIn()) togetherWith
                            (slideOutHorizontally { it } + fadeOut())
                }
            },
            label = "onboardingStep"
        ) { currentStep ->
            if (currentStep == 1) {
                Step1Content(
                    selectedBloodGroup = selectedBloodGroup,
                    onBloodGroupSelect = { selectedBloodGroup = it },
                    age = age,
                    onAgeChange = { age = it },
                    onNext = { step = 2 }
                )
            } else {
                Step2Content(
                    location = location,
                    mobileNo = mobileNo,
                    latitude = latitude,
                    longitude = longitude,
                    onPickLocation = {
                        val intent = android.content.Intent(
                            context,
                            LocationPickerActivity::class.java
                        )
                        locationPickerLauncher.launch(intent)
                    },
                    onMobileChange = { mobileNo = it },
                    onBack = { step = 1 },
                    onSubmit = {
                        onComplete(
                            UserProfile(
                                uid = uid,
                                displayName = displayName,
                                email = email,
                                mobileNo = mobileNo,
                                bloodGroup = selectedBloodGroup,
                                age = age.toIntOrNull() ?: 18,
                                location = location,
                                latitude = latitude,
                                longitude = longitude,
                                status = "available"
                            )
                        )
                    },
                    isLoading = isLoading
                )
            }
        }
    }
}

@Composable
fun Step1Content(
    selectedBloodGroup: String,
    onBloodGroupSelect: (String) -> Unit,
    age: String,
    onAgeChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Column {
            Text(
                "Blood Group",
                style = MaterialTheme.typography.headlineSmall,
                color = SlateGray
            )
            Spacer(Modifier.height(8.dp))
            // Grid 4 columns
            val rows = bloodGroups.chunked(4)
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { bg ->
                        val selected = selectedBloodGroup == bg
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Red50 else White)
                                .border(
                                    2.dp,
                                    if (selected) BrandRed else Slate100,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onBloodGroupSelect(bg) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = bg,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = if (selected) BrandRed else Slate400
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        Column {
            Text(
                "Age",
                style = MaterialTheme.typography.headlineSmall,
                color = SlateGray
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = age,
                onValueChange = onAgeChange,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                    unfocusedBorderColor = Slate100,
                    focusedContainerColor = White,
                    unfocusedContainerColor = White
                ),
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
            )
        }

        val ageInt = age.toIntOrNull()
        if(ageInt != null && (ageInt<18 || ageInt>65)){
            Text(
                text = "Age not supported",
                color = BrandRed,
                style = MaterialTheme.typography.bodySmall
            )
        }

        JBButton(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            enabled = ageInt != null && (ageInt>=18 && ageInt<=65),
        ) {
            Text("Next", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun Step2Content(
    location: String,
    mobileNo: String,
    latitude: Double?,
    longitude: Double?,
    onPickLocation: () -> Unit,
    onMobileChange: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    isLoading: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column {
            Text(
                "Location",
                style = MaterialTheme.typography.headlineSmall,
                color = SlateGray
            )
            Spacer(Modifier.height(8.dp))
            if (latitude != null && longitude != null) {
                Text(
                    text = "Lat: $latitude\nLng: $longitude\nLocation: $location",
                    color = SlateGray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onPickLocation,
                modifier= Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue100,
                    contentColor = linkBlue,
                ),
            ) {
                Text(
                    if (latitude != null && longitude != null)
                        "Location Selected ✓"
                    else
                        "Pick Location on Map" ,
                    textAlign = TextAlign.Start,
                    )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "Mobile Number",
                style = MaterialTheme.typography.headlineSmall,
                color = SlateGray
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = mobileNo,
                onValueChange = onMobileChange,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("Enter valid mobile number", color = Slate400) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                    unfocusedBorderColor = Slate100,
                    focusedContainerColor = White,
                    unfocusedContainerColor = White
                ),
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
            )
        }

        JBButton(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            loading = isLoading,
            enabled = latitude != null &&
                    longitude != null &&
                    mobileNo.length == 10
        ) {
            Text("Complete Profile", fontWeight = FontWeight.SemiBold)
        }

        JBButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            variant = ButtonVariant.Secondary
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Go Back", color = SlateGray, fontWeight = FontWeight.SemiBold)
        }
    }
}