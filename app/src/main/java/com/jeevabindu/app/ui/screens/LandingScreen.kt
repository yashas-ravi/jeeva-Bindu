package com.jeevabindu.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeevabindu.app.R
import com.jeevabindu.app.ui.components.ButtonVariant
import com.jeevabindu.app.ui.components.JBButton
import com.jeevabindu.app.ui.theme.*

@Composable
fun LandingScreen(onGoogleSignIn: () -> Unit, isLoading: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dropletPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Droplet icon
            Icon(
                painter = painterResource(id = R.drawable.ic_droplet),
                contentDescription = "Jeeva-Bindu",
                tint = BrandRed,
                modifier = Modifier
                    .size(96.dp)
                    .scale(scale)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Every drop counts.",
                style = MaterialTheme.typography.displayLarge,
                color = Slate900,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Join Jeeva-Bindu, a community-driven lifeline connecting you to those in urgent need of life-saving blood.",
                style = MaterialTheme.typography.bodyLarge,
                color = SlateGray,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                modifier = Modifier.widthIn(max = 300.dp)
            )

            Spacer(modifier = Modifier.height(56.dp))

            JBButton(
                onClick = onGoogleSignIn,
                modifier = Modifier.fillMaxWidth(),
                variant = ButtonVariant.Primary,
                loading = isLoading
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Continue with Google",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "By joining, you agree to our terms of service.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400,
                textAlign = TextAlign.Center
            )
        }
    }
}
