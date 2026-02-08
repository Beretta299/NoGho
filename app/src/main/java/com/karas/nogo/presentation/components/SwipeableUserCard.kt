package com.karas.nogo.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.karas.nogo.data.location.LocationService
import com.karas.nogo.data.model.UserProfile
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class SwipeDirection { Left, Right, Up }

data class SwipeTrigger(val direction: SwipeDirection, val userId: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableUserCard(
    user: UserProfile,
    onSwipe: (Boolean, Boolean) -> Unit, // isLike, isSuperLike
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    swipeTrigger: SwipeTrigger? = null,
    onDragProgress: (Float) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember(user.id) { Animatable(0f) }
    val offsetY = remember(user.id) { Animatable(0f) }
    var isDragging by remember(user.id) { mutableStateOf(false) }
    var isAnimatingExit by remember(user.id) { mutableStateOf(false) }

    // Report drag progress to parent for background card animations
    LaunchedEffect(user.id) {
        snapshotFlow {
            maxOf(abs(offsetX.value) / 200f, abs(offsetY.value) / 200f).coerceIn(0f, 1f)
        }.collect { onDragProgress(it) }
    }

    // Handle programmatic swipe triggers (from action buttons)
    LaunchedEffect(swipeTrigger) {
        if (swipeTrigger == null || swipeTrigger.userId != user.id || isAnimatingExit) return@LaunchedEffect
        isAnimatingExit = true
        when (swipeTrigger.direction) {
            SwipeDirection.Right -> {
                val xAnim = launch { offsetX.animateTo(1500f, tween(400)) }
                val yAnim = launch { offsetY.animateTo(100f, tween(400)) }
                xAnim.join()
                yAnim.join()
                onSwipe(true, false)
            }
            SwipeDirection.Left -> {
                val xAnim = launch { offsetX.animateTo(-1500f, tween(400)) }
                val yAnim = launch { offsetY.animateTo(100f, tween(400)) }
                xAnim.join()
                yAnim.join()
                onSwipe(false, false)
            }
            SwipeDirection.Up -> {
                offsetY.animateTo(-1500f, tween(400))
                onSwipe(true, true)
            }
        }
    }

    val rotation = (offsetX.value / 10f).coerceIn(-30f, 30f)
    val scale = 1f - (abs(offsetX.value) / 2000f).coerceIn(0f, 0.1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(600.dp)
            .offset {
                IntOffset(
                    offsetX.value.roundToInt(),
                    offsetY.value.roundToInt()
                )
            }
            .graphicsLayer(
                rotationZ = rotation,
                scaleX = scale,
                scaleY = scale
            )
            .pointerInput(user.id) {
                detectDragGestures(
                    onDragStart = {
                        if (!isAnimatingExit) isDragging = true
                    },
                    onDragEnd = {
                        isDragging = false
                        if (isAnimatingExit) return@detectDragGestures
                        val swipeThreshold = 200f
                        scope.launch {
                            when {
                                offsetX.value > swipeThreshold -> {
                                    isAnimatingExit = true
                                    val xAnim = launch { offsetX.animateTo(1500f, tween(300)) }
                                    val yAnim = launch { offsetY.animateTo(offsetY.value + 100f, tween(300)) }
                                    xAnim.join()
                                    yAnim.join()
                                    onSwipe(true, false)
                                }
                                offsetX.value < -swipeThreshold -> {
                                    isAnimatingExit = true
                                    val xAnim = launch { offsetX.animateTo(-1500f, tween(300)) }
                                    val yAnim = launch { offsetY.animateTo(offsetY.value + 100f, tween(300)) }
                                    xAnim.join()
                                    yAnim.join()
                                    onSwipe(false, false)
                                }
                                offsetY.value < -swipeThreshold -> {
                                    isAnimatingExit = true
                                    offsetY.animateTo(-1500f, tween(300))
                                    onSwipe(true, true)
                                }
                                else -> {
                                    // Spring back to center with bounce
                                    val xAnim = launch {
                                        offsetX.animateTo(
                                            0f,
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                    val yAnim = launch {
                                        offsetY.animateTo(
                                            0f,
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                    xAnim.join()
                                    yAnim.join()
                                }
                            }
                        }
                    }
                ) { _, dragAmount ->
                    if (!isAnimatingExit) {
                        scope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount.x)
                            offsetY.snapTo(offsetY.value + dragAmount.y)
                        }
                    }
                }
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier.clickable {
                if (!isDragging && !isAnimatingExit && offsetX.value == 0f && offsetY.value == 0f) {
                    onClick()
                }
            }
        ) {
            // Main image
            AsyncImage(
                model = user.photos.firstOrNull(),
                contentDescription = "${user.name}'s photo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            // Gradient overlay for better text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            ),
                            startY = 400f
                        )
                    )
            )

            // Swipe indication overlays
            if (offsetX.value > 50) {
                // Like overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Green.copy(alpha = (offsetX.value / 200f).coerceIn(0f, 0.3f))),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Like",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "LIKE",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else if (offsetX.value < -50) {
                // Pass overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red.copy(alpha = (abs(offsetX.value) / 200f).coerceIn(0f, 0.3f))),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Pass",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "PASS",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else if (offsetY.value < -50) {
                // Super like overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Blue.copy(alpha = (abs(offsetY.value) / 200f).coerceIn(0f, 0.3f))),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Super Like",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "SUPER LIKE",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // User information at the bottom
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "${user.name}, ${user.age}",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                if (user.distance > 0) {
                    Text(
                        text = LocationService.formatDistance(user.distance),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }

                if (user.bio.isNotEmpty()) {
                    Text(
                        text = user.bio,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (user.interests.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        user.interests.take(3).forEach { interest ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            ) {
                                Text(
                                    text = interest,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Verification badge
            if (user.isVerified) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
