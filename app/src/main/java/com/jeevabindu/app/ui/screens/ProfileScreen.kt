package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.jeevabindu.app.data.model.UserProfile
import com.jeevabindu.app.ui.components.ButtonVariant
import com.jeevabindu.app.ui.components.JBButton
import com.jeevabindu.app.ui.components.JBCard
import com.jeevabindu.app.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun ProfileScreen(
    user: UserProfile,
    photoUrl: String,
    onToggleStatus: () -> Unit,
    onMarkDonated: () -> Unit,
    onLogout: () -> Unit,
    onRequest: () -> Unit,
    isUpdating: Boolean
) {
    // Eligibility calculation
    val lastDonation = user.lastDonationDate?.let {
        runCatching { LocalDate.parse(it.substring(0, 10)) }.getOrNull()
    }
    val nextEligible = lastDonation?.plusDays(90) ?: LocalDate.now()
    val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), nextEligible).coerceAtLeast(0)
    val isEligible = daysLeft <= 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Avatar + name
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .border(4.dp, White, CircleShape)
                        .clip(CircleShape)
                        .background(Slate100, CircleShape)
                ) {
                    if (photoUrl.isNotEmpty()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier
                                .size(44.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    user.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${user.bloodGroup} Donor",
                    color = SlateGray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Availability toggle
        item {
            JBCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Donor Availability",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "Toggle your status for emergency alerts",
                            color = Slate400,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = user.status == "available",
                        onCheckedChange = { if (isEligible) onToggleStatus() },
                        enabled = isEligible && !isUpdating,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = White,
                            checkedTrackColor = BrandGreen,
                            uncheckedTrackColor = Slate400
                        )
                    )
                }
            }
        }

        // Eligibility tracker
        item {
            JBCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        tint = BrandRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Eligibility Tracker",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        if (isEligible) "0" else daysLeft.toString(),
                        fontWeight = FontWeight.Black,
                        fontSize = 40.sp,
                        color = Slate900
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "DAYS\nREMAINING",
                        color = Slate400,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    if (isEligible)
                        "You are eligible to donate! Your contribution could save lives."
                    else {
                        val formatted = nextEligible.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                        "Next check-up eligible on $formatted"
                    },
                    color = SlateGray,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(16.dp))

                if (isEligible) {
                    JBButton(
                        onClick = onMarkDonated,
                        modifier = Modifier.fillMaxWidth(),
                        variant = ButtonVariant.Success,
                        loading = isUpdating
                    ) {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("I Donated Today", fontWeight = FontWeight.Bold)
                    }
                } else {
                    val progress = ((90 - daysLeft) / 90f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = BrandRed,
                        trackColor = Slate100
                    )
                }
            }
        }

        // Profile details
        item {
            Column {
                Text(
                    "DETAILS",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate100)
                ) {
                    Column {
                        ProfileItem(Icons.Default.Person, "Age", user.age.toString())
                        ProfileItem(Icons.Default.LocationOn, "Location", user.location)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Slate50)
                        ProfileItem(Icons.Default.Warning, "Blood Group", user.bloodGroup)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Slate50)
                        ProfileItem(Icons.Default.Phone, "Mobile No.", user.mobileNo)
                        ProfileItem(Icons.Default.History, "Last Donated", lastDonation.toString())
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                JBButton(
                                    onClick = onRequest,
                                    modifier = Modifier.fillMaxWidth(),
                                    variant = ButtonVariant.Secondary
                                ) {
                                    Text("Update Profile", color = linkBlue, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sign out
        item {
            Spacer(Modifier.height(8.dp))
            JBButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                variant = ButtonVariant.Secondary
            ) {
                Icon(Icons.Default.ExitToApp, null, tint = SlateGray, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = BrandRed, fontWeight = FontWeight.SemiBold)
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun ProfileItem(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(BrandGray, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = SlateGray, modifier = Modifier.size(18.dp))
            }
            Text(label, color = Slate400, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Text(value, color = Slate900, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
