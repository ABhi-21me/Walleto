package com.walleto.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.walleto.app.ui.navigation.AppDestination
import com.walleto.app.ui.theme.ContrastBlack
import com.walleto.app.ui.theme.PrimaryForestGreen
import com.walleto.app.ui.theme.TextSecondary

data class NavItem(
    val destination: AppDestination,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

@Composable
fun FloatingBottomNavBar(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = remember {
        listOf(
            NavItem(AppDestination.HOME, Icons.Filled.Home, Icons.Outlined.Home),
            NavItem(AppDestination.TRANSACTIONS, Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
            NavItem(AppDestination.STATISTICS, Icons.AutoMirrored.Filled.InsertDriveFile, Icons.AutoMirrored.Outlined.InsertDriveFile),
            NavItem(AppDestination.WALLY_AI, Icons.Filled.SmartToy, Icons.Outlined.SmartToy),
            NavItem(AppDestination.PROFILE, Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = ContrastBlack,
            shadowElevation = 12.dp,
            modifier = Modifier.shadow(elevation = 12.dp, shape = CircleShape, spotColor = Color.Black.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val isSelected = currentDestination == item.destination
                    val iconColor by animateColorAsState(
                        targetValue = if (isSelected) PrimaryForestGreen else TextSecondary,
                        label = "iconColorAnimation"
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = androidx.compose.material.ripple.rememberRipple(bounded = true, radius = 22.dp)
                            ) {
                                onNavigate(item.destination)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                            contentDescription = item.destination.title,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}


