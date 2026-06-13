package com.newsreader.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.Path
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset

sealed class BottomNavItem(val title: String, val icon: ImageVector, val route: String) {
    data object Home : BottomNavItem("Home", Icons.Default.Home, "home")
    data object Search : BottomNavItem("Search", Icons.Default.Search, "search")
    data object Chatbot : BottomNavItem("Chatbot", Icons.Default.Chat, "chatbot")
    data object Saved : BottomNavItem("Saved", Icons.Default.Favorite, "saved")
    data object Profile : BottomNavItem("Profile", Icons.Default.Person, "profile")
}

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Chatbot, // CENTER FAB
        BottomNavItem.Saved,
        BottomNavItem.Profile
    )

    val navBarHeight = 72.dp
    val bubbleSize = 52.dp
    val bubbleOffset = (-16).dp
    val inactiveColor = Color(0xFFAAAAAA)
    val activeColor = Color(0xFF8B1A1A)
    val bgColor = Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(navBarHeight + bubbleSize / 2), // Extra height for the protruding bubble
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Draw Navbar Background with Notch
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(navBarHeight)
        ) {
            val width = size.width
            val height = size.height
            val notchWidth = 100.dp.toPx() // Total width of the notch area
            val notchDepth = 36.dp.toPx()  // Depth of the notch curve
            
            val centerX = width / 2f
            
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(centerX - notchWidth / 2, 0f)
                
                // Concave cubic bezier curve for the notch
                cubicTo(
                    x1 = centerX - notchWidth / 4, y1 = 0f,
                    x2 = centerX - notchWidth / 4, y2 = notchDepth,
                    x3 = centerX, y3 = notchDepth
                )
                cubicTo(
                    x1 = centerX + notchWidth / 4, y1 = notchDepth,
                    x2 = centerX + notchWidth / 4, y2 = 0f,
                    x3 = centerX + notchWidth / 2, y3 = 0f
                )
                
                lineTo(width, 0f)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }
            
            drawPath(
                path = path,
                color = bgColor,
                style = androidx.compose.ui.graphics.drawscope.Fill
            )
        }

        // 2. Place Icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(navBarHeight),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isCenter = item == BottomNavItem.Chatbot
                val isSelected = currentRoute == item.route
                val iconColor = if (isCenter) Color.White else if (isSelected) activeColor else inactiveColor

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCenter) {
                        // Floating Center Bubble
                        Box(
                            modifier = Modifier
                                .offset(y = bubbleOffset)
                                .size(bubbleSize)
                                .shadow(elevation = 8.dp, shape = CircleShape)
                                .background(activeColor, shape = CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onNavigate(item.route) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = iconColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    } else {
                        // Regular Nav Icons
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onNavigate(item.route) }
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = iconColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                color = iconColor,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
