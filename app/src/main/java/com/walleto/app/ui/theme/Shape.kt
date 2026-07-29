package com.walleto.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Corner radius scale per WALLETO_MASTER_BUILD_SPEC.md §1:
// Cards ~20-24dp, fully pill-shaped buttons and nav
val CardCornerRadius = 24.dp
val CardCornerRadiusSmall = 20.dp
val PillShape = CircleShape

val WalletoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(CardCornerRadiusSmall),
    large = RoundedCornerShape(CardCornerRadius),
    extraLarge = PillShape
)
