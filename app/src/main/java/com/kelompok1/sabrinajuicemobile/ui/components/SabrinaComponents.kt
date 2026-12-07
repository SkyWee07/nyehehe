package com.kelompok1.sabrinajuicemobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

object SabrinaSpacing {
    val X1 = 4.dp
    val X2 = 8.dp
    val X3 = 12.dp
    val X4 = 16.dp
    val X5 = 20.dp
    val X6 = 24.dp
}

object SabrinaRadius {
    val Card = 16.dp
    val Control = 12.dp
    val Pill = 999.dp
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(SabrinaRadius.Control),
        colors = ButtonDefaults.buttonColors(
            containerColor = SabrinaColors.ForestGreen,
            contentColor = SabrinaColors.White,
            disabledContainerColor = SabrinaColors.DisabledBackground,
            disabledContentColor = SabrinaColors.DisabledText
        )
    ) {
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DemoBanner(
    modifier: Modifier = Modifier,
    label: String = "DEMO LOKAL"
) {
    Surface(
        modifier = modifier,
        color = SabrinaColors.PaleMint,
        shape = RoundedCornerShape(SabrinaRadius.Pill)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = SabrinaColors.ForestGreen,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AppPageHeader(
    title: String,
    subtitle: String? = null,
    backDescription: String,
    onBack: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = backDescription }
        ) {
            Text(
                text = "←",
                color = SabrinaColors.ForestGreen,
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.width(SabrinaSpacing.X2))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X1)
        ) {
            Text(
                text = title,
                color = SabrinaColors.ForestGreen,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = SabrinaColors.LeafGreen,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decrementDescription: String,
    incrementDescription: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepperButton(
            label = "−",
            description = decrementDescription,
            onClick = onDecrement
        )

        Text(
            text = quantity.toString(),
            modifier = Modifier.width(32.dp),
            color = SabrinaColors.ForestGreen,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium
        )

        StepperButton(
            label = "+",
            description = incrementDescription,
            onClick = onIncrement
        )
    }
}

@Composable
private fun StepperButton(
    label: String,
    description: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = description }
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(SabrinaColors.PaleMint, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = SabrinaColors.ForestGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
