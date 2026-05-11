package com.jeevabindu.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeevabindu.app.ui.theme.*

enum class ButtonVariant { Primary, Secondary, Danger, Success, Outline }
enum class BadgeVariant { Neutral, Urgent, Success, Info }

@Composable
fun JBButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    loading: Boolean = false,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val (bg, fg) = when (variant) {
        ButtonVariant.Primary  -> Slate900 to White
        ButtonVariant.Secondary -> White to Slate900
        ButtonVariant.Danger   -> BrandRed to White
        ButtonVariant.Success  -> BrandGreen to White
        ButtonVariant.Outline  -> Color.Transparent to Slate900
    }
    val borderColor = if (variant == ButtonVariant.Outline) Slate900
                      else if (variant == ButtonVariant.Secondary) Slate100
                      else Color.Transparent

    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier.height(52.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = bg.copy(alpha = 0.5f),
            disabledContentColor = fg.copy(alpha = 0.5f)
        ),
        border = if (borderColor != Color.Transparent)
            androidx.compose.foundation.BorderStroke(2.dp, borderColor) else null,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = fg,
                strokeWidth = 2.dp
            )
        } else {
            content()
        }
    }
}

@Composable
fun JBCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            content()
        }
    }
}

@Composable
fun JBBadge(
    text: String,
    variant: BadgeVariant = BadgeVariant.Neutral
) {
    val (bg, fg) = when (variant) {
        BadgeVariant.Neutral -> Slate100 to SlateGray
        BadgeVariant.Urgent  -> Red100 to BrandRed
        BadgeVariant.Success -> Green100 to BrandGreen
        BadgeVariant.Info    -> Blue100 to Color(0xFF3B82F6)
    }
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(15.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BloodGroupBadge(bloodGroup: String, size: Int = 48) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(Red50, RoundedCornerShape(12.dp))
            .border(1.dp, Red100, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = bloodGroup,
            color = BrandRed,
            fontWeight = FontWeight.Black,
            fontSize = (size * 0.33f).sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(White, RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        repeat(3) { index ->
            val delay = index * 150
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, delayMillis = delay),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )
            Box(
                modifier = Modifier
                    .size((6 * scale).dp)
                    .background(Slate400, CircleShape)
            )
        }
    }
}
