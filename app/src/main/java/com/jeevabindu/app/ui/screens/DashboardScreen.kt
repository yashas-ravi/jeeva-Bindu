package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeevabindu.app.data.model.EmergencyAlert
import com.jeevabindu.app.data.model.UserProfile
import com.jeevabindu.app.ui.components.*
import com.jeevabindu.app.ui.theme.*
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import org.intellij.lang.annotations.JdkConstants


@Composable
fun DashboardScreen(
    alerts: List<EmergencyAlert>,
    donors: List<UserProfile>,
    currentUser: UserProfile,
    onOpenMaps: (Double?, Double?) -> Unit,
    onRespond: (String) -> Unit,
    onResolve: (String) -> Unit,
    onRequest: () -> Unit
) {
    val openAlerts = alerts.filter { it.status == "open" }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Emergency Feed",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                JBButton(
                    onClick = onRequest,
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(40.dp),
                    variant = ButtonVariant.Primary
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Request", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Alert cards
        if (openAlerts.isEmpty()) {
            item {
                JBCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Slate100,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No active emergencies nearby.",
                            color = Slate400,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            items(openAlerts) { alert ->
                AlertCard(
                    alert = alert,
                    currentUserId = currentUser.uid,
                    onOpenMaps = onOpenMaps,
                    onRespond = { onRespond(alert.id) },
                    onResolve = { onResolve(alert.id) }
                )
            }
        }

        // Available Donors section
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.jeevabindu.app.R.drawable.ic_droplet),
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Available Donors",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))

                if (donors.isEmpty()) {
                    Text("No available donors right now.", color = Slate400, fontSize = 14.sp)
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        donors.forEach { donor ->
                            DonorCard(donor)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun AlertCard(
    alert: EmergencyAlert,
    currentUserId: String,
    onOpenMaps: (Double?, Double?) -> Unit,
    onRespond: () -> Unit,
    onResolve: () -> Unit
) {
    val isRequester = alert.requesterId == currentUserId
    val accentColor = if (alert.priority == "urgent") BrandRed else Slate100

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Left accent bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        accentColor,
                        RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                    )
            )
            Column(modifier = Modifier.padding(16.dp)) {
                // Top row: blood group + hospital + badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BloodGroupBadge(alert.bloodGroupNeeded, 48)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                alert.hospitalName,
                                fontWeight = FontWeight.Bold,
                                color = Slate900,
                                fontSize = 15.sp
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        onOpenMaps(alert.latitude, alert.longitude)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Slate400,
                                    modifier = Modifier.size(14.dp)
                                )

                                Spacer(Modifier.width(4.dp))

                                Text(
                                    text = alert.location,
                                    color = Slate400,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "(press address for location)",
                                color = Slate400,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                JBBadge(
                    alert.priority.uppercase(),
                    if (alert.priority == "urgent") BadgeVariant.Urgent else BadgeVariant.Neutral
                )
                Spacer(Modifier.height(12.dp))
                // Message
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandGray, RoundedCornerShape(8.dp))
                        .border(1.dp, Slate50, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        "\"${alert.message}\"",
                        color = SlateGray,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                Spacer(Modifier.height(12.dp))

                if (!alert.responderId.isNullOrEmpty()) {

                    val clipboardManager = LocalClipboardManager.current

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Green50, RoundedCornerShape(12.dp))
                            .border(1.dp, Green100, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {

                        // Header
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = BrandGreen,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(Modifier.width(10.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = "HELP IS ON THE WAY",
                                    color = BrandGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.8.sp
                                )

                                Text(
                                    text = "A donor is heading to the hospital.",
                                    color = SlateGray,
                                    fontSize = 11.sp
                                )
                            }

                            if (isRequester) {

                                JBButton(
                                    onClick = onResolve,
                                    modifier = Modifier.height(34.dp),
                                    variant = ButtonVariant.Success
                                ) {
                                    Text(
                                        "Resolved",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Volunteer Details
                        if (!alert.responderName.isNullOrBlank() && isRequester) {

                            Spacer(Modifier.height(12.dp))

                            HorizontalDivider(color = Green100)

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "Volunteer Details",
                                fontSize = 11.sp,
                                color = Slate400,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = alert.responderName,
                                fontWeight = FontWeight.Bold,
                                color = Slate900,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(4.dp))

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        clipboardManager.setText(
                                            AnnotatedString(alert.responderMobNo)
                                        )
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = alert.responderMobNo,
                                    color = BrandGreen,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )

                                Spacer(Modifier.width(6.dp))

                                Text(
                                    text = "(tap to copy)",
                                    color = Slate400,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!isRequester) {
                            JBButton(
                                onClick = onRespond,
                                modifier = Modifier.weight(1f),
                                variant = ButtonVariant.Danger
                            ) {
                                Text("I'm Coming", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (isRequester) {
                            JBButton(
                                onClick = onResolve,
                                modifier = Modifier.fillMaxWidth(),
                                variant = ButtonVariant.Secondary
                            ) {
                                Text("Cancel Request", fontWeight = FontWeight.SemiBold, color = SlateGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DonorCard(donor: UserProfile) {
    val clipboardManager = LocalClipboardManager.current
    Card(
        modifier = Modifier.width(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Red50, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    donor.bloodGroup,
                    color = BrandRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                donor.displayName,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = transparent,
                    contentColor = SlateGray,
                ),
                onClick = {
                clipboardManager.setText(AnnotatedString( donor.mobileNo))
            }){
            Text(
                "mob: ${donor.mobileNo}",
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )}
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Slate400,
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    donor.location,
                    color = Slate400,
                    fontSize = 11.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
