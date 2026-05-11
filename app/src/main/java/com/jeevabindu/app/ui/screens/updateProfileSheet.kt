package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeevabindu.app.data.model.UserProfile
import com.jeevabindu.app.ui.components.JBButton
import com.jeevabindu.app.ui.theme.*
import kotlin.text.toIntOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProfileSheet(
    currentUser: UserProfile,
    latitude: Double?,
    longitude: Double?,
    location: String?,
    onPickLocation: ()-> Unit,
    onDismiss: () -> Unit,
    onSubmit: (UserProfile) -> Unit,
    isLoading: Boolean
) {
    var displayName by remember { mutableStateOf(currentUser.displayName) }
    var bloodGroup by remember { mutableStateOf(currentUser.bloodGroup) }
    var bloodGroupExpanded by remember { mutableStateOf(false) }
    var mobileNo by remember { mutableStateOf(currentUser.mobileNo) }
    var age by remember { mutableStateOf(currentUser.age.toString()) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = White,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Update Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate400)
                }
            }

            // user Name
            Column {
                Text("Display Name", style = MaterialTheme.typography.labelLarge, color = Slate900)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter New Name", color = Slate400) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                        unfocusedBorderColor = Slate100,
                        focusedContainerColor = BrandGray,
                        unfocusedContainerColor = BrandGray
                    )
                )
            }
            if (displayName.isBlank()) {
                Text(
                    text = "Enter Name",
                    color = BrandRed,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            //age
            Column {
                Text("Age", style = MaterialTheme.typography.labelLarge, color = Slate900)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Update Age", color = Slate400) },
                    shape = RoundedCornerShape( 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                        unfocusedBorderColor = Slate100,
                        focusedContainerColor = BrandGray,
                        unfocusedContainerColor = BrandGray
                    )
                )
            }
            val ageInt = age.toIntOrNull() ?: 0
            if (age.isNotEmpty() && ageInt !in 18..65) {
                Text(
                    text = "Age not supported",
                    color = BrandRed,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            //mobile number
            Column {
                Text("Mobile Number", style = MaterialTheme.typography.labelLarge, color = Slate900)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = mobileNo,
                    onValueChange = { mobileNo = it },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Enter New Mobile Number", color = Slate400) },
                    shape = RoundedCornerShape( 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                        unfocusedBorderColor = Slate100,
                        focusedContainerColor = BrandGray,
                        unfocusedContainerColor = BrandGray
                    )
                )
            }
            if(mobileNo.length!=10){
                Text(
                    text = "Enter Valid Mobile Number",
                    color = BrandRed,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            //location
            Column {
                Text("Location", style = MaterialTheme.typography.labelLarge, color = Slate900)
                Spacer(Modifier.height(6.dp))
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
                            "Change Location"
                        else
                            "Pick Location on Map" ,
                        textAlign = TextAlign.Start,
                    )
                }
            }
            if (location.isNullOrBlank()) {
                Text(
                    text = "Enter location",
                    color = BrandRed,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            // Blood Group
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "BLOOD TYPE",
                        style = MaterialTheme.typography.labelLarge,
                        color = Slate900
                    )
                    Spacer(Modifier.height(6.dp))
                    ExposedDropdownMenuBox(
                        expanded = bloodGroupExpanded,
                        onExpandedChange = { bloodGroupExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = bloodGroup,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    bloodGroupExpanded
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                                unfocusedBorderColor = Slate100,
                                focusedContainerColor = BrandGray,
                                unfocusedContainerColor = BrandGray
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = bloodGroupExpanded,
                            onDismissRequest = { bloodGroupExpanded = false }
                        ) {
                            bloodGroups.forEach { bg ->
                                DropdownMenuItem(
                                    text = { Text(bg, fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        bloodGroup = bg
                                        bloodGroupExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

            JBButton(
                onClick = {
                    onSubmit(
                        UserProfile(
                            uid = currentUser.uid,
                            displayName = displayName,
                            email = currentUser.email,
                            mobileNo = mobileNo,
                            bloodGroup = bloodGroup,
                            age = ageInt,
                            latitude = latitude,
                            longitude = longitude,
                            location = location ?: "",
                            status = currentUser.status,
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                loading = isLoading,
                enabled = ageInt in 18..65 && mobileNo.length == 10 && !location.isNullOrBlank() && displayName.isNotBlank(),
            ) {
                Text("Update Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
