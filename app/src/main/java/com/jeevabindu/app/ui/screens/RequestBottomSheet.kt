package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeevabindu.app.data.model.EmergencyAlert
import com.jeevabindu.app.data.model.UserProfile
import com.jeevabindu.app.ui.components.ButtonVariant
import com.jeevabindu.app.ui.components.JBButton
import com.jeevabindu.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestBottomSheet(
    currentUser: UserProfile,
    latitude: Double?,
    longitude: Double?,
    location: String?,
    onPickLocation: ()-> Unit,
    onDismiss: () -> Unit,
    onSubmit: (EmergencyAlert) -> Unit,
    isLoading: Boolean
) {
    var hospitalName by remember { mutableStateOf("") }
    var bloodGroupNeeded by remember { mutableStateOf("O+") }
    var priority by remember { mutableStateOf("normal") }
    var message by remember { mutableStateOf("") }
    var bloodGroupExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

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
                    "Request Help",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate400)
                }
            }

            // Hospital Name
            Column {
                Text(
                    "Hospital Name?",
                    style = MaterialTheme.typography.labelLarge,
                    color = Slate900
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = hospitalName,
                    onValueChange = { hospitalName = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Hospital Name", color = Slate400) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                        unfocusedBorderColor = Slate100,
                        focusedContainerColor = BrandGray,
                        unfocusedContainerColor = BrandGray
                    )
                )
            }

            Column {
                Text("Location?", style = MaterialTheme.typography.labelLarge, color = Slate900)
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
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue100,
                        contentColor = linkBlue,
                    ),
                ) {
                    Text(
                        if (latitude != null && longitude != null)
                            "Change Location"
                        else
                            "Pick Location on Map",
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

            // Blood Group + Priority row
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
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
                            value = bloodGroupNeeded,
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
                                        bloodGroupNeeded = bg
                                        bloodGroupExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("URGENCY", style = MaterialTheme.typography.labelLarge, color = Slate900)
                    Spacer(Modifier.height(6.dp))
                    ExposedDropdownMenuBox(
                        expanded = priorityExpanded,
                        onExpandedChange = { priorityExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = priority.replaceFirstChar { it.uppercase() },
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    priorityExpanded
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
                            expanded = priorityExpanded,
                            onDismissRequest = { priorityExpanded = false }
                        ) {
                            listOf("normal", "urgent").forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p.replaceFirstChar { it.uppercase() }) },
                                    onClick = {
                                        priority = p
                                        priorityExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Message
            Column {
                Text("MESSAGE", style = MaterialTheme.typography.labelLarge, color = Slate900)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    placeholder = { Text("Explain the emergency...", color = Slate400) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandRed.copy(alpha = 0.4f),
                        unfocusedBorderColor = Slate100,
                        focusedContainerColor = BrandGray,
                        unfocusedContainerColor = BrandGray
                    )
                )
            }

            JBButton(
                onClick = {
                    onSubmit(
                        EmergencyAlert(
                            id = "alert-${System.currentTimeMillis()}",
                            requesterId = currentUser.uid,
                            bloodGroupNeeded = bloodGroupNeeded,
                            hospitalName = hospitalName,
                            location = location ?: "",
                            latitude = latitude,
                            longitude = longitude,
                            message = message,
                            priority = priority,
                            status = "open"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                loading = isLoading,
                enabled = hospitalName.isNotBlank() && message.isNotBlank()
            ) {
                Text("Broadcast Request", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
