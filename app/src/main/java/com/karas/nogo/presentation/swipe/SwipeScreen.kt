package com.karas.nogo.presentation.swipe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.karas.nogo.data.model.UserProfile
import com.karas.nogo.presentation.components.SwipeDirection
import com.karas.nogo.presentation.components.SwipeTrigger
import com.karas.nogo.presentation.components.SwipeableUserCard
import com.karas.nogo.presentation.components.UserDetailView

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SwipeScreen(
    onNavigateToMatches: () -> Unit,
    viewModel: SwipeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedUser by remember { mutableStateOf<UserProfile?>(null) }
    var pendingSwipe by remember { mutableStateOf<SwipeTrigger?>(null) }
    var topCardDragProgress by remember { mutableFloatStateOf(0f) }

    // Reset animation state when the top card changes
    LaunchedEffect(uiState.nearbyUsers.firstOrNull()?.id) {
        pendingSwipe = null
        topCardDragProgress = 0f
    }

    // Request location permission
    val locationPermissionState = rememberPermissionState(
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Discover",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Match counter
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.remainingMatches > 0)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${uiState.matchCount}/${uiState.maxMatches}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.remainingMatches > 0)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "•",
                            fontSize = 14.sp,
                            color = if (uiState.remainingMatches > 0)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "${uiState.remainingMatches} left",
                            fontSize = 12.sp,
                            color = if (uiState.remainingMatches > 0)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { viewModel.refreshUsers() }) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                if (!locationPermissionState.status.isGranted) {
                    IconButton(onClick = { locationPermissionState.launchPermissionRequest() }) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Enable location",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.nearbyUsers.isEmpty() -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(600.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No more people nearby!",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Try expanding your distance or check back later",
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(onClick = { viewModel.refreshUsers() }) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Refresh")
                            }
                        }
                    }
                }

                else -> {
                    // Stack of cards - render in reverse order so first card is on top
                    Box(modifier = Modifier.fillMaxSize()) {
                        uiState.nearbyUsers.take(3).reversed().forEachIndexed { reverseIndex, user ->
                            val index = 2 - reverseIndex // Convert back to original index
                            key(user.id) {
                                if (index == 0) {
                                    // Top card: interactive with swipe trigger and drag progress
                                    SwipeableUserCard(
                                        user = user,
                                        onSwipe = { isLike, isSuperLike ->
                                            viewModel.onSwipe(user.id, isLike, isSuperLike)
                                        },
                                        onClick = { selectedUser = user },
                                        swipeTrigger = pendingSwipe,
                                        onDragProgress = { progress ->
                                            topCardDragProgress = progress
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    // Background cards: animate scale/offset based on top card drag
                                    val restOffset = index * 4f
                                    val targetOffset = (index - 1) * 4f
                                    val animatedOffset = restOffset + (targetOffset - restOffset) * topCardDragProgress
                                    val restScale = 1f - (index * 0.05f)
                                    val targetScale = 1f - ((index - 1) * 0.05f)
                                    val animatedScale = restScale + (targetScale - restScale) * topCardDragProgress

                                    SwipeableUserCard(
                                        user = user,
                                        onSwipe = { isLike, isSuperLike ->
                                            viewModel.onSwipe(user.id, isLike, isSuperLike)
                                        },
                                        onClick = { selectedUser = user },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .offset(
                                                x = animatedOffset.dp,
                                                y = animatedOffset.dp
                                            )
                                            .graphicsLayer {
                                                scaleX = animatedScale
                                                scaleY = animatedScale
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Pass button
            FloatingActionButton(
                onClick = {
                    uiState.nearbyUsers.firstOrNull()?.let { user ->
                        if (pendingSwipe == null) {
                            pendingSwipe = SwipeTrigger(SwipeDirection.Left, user.id)
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Pass")
            }

            // Super like button
            FloatingActionButton(
                onClick = {
                    uiState.nearbyUsers.firstOrNull()?.let { user ->
                        if (pendingSwipe == null) {
                            pendingSwipe = SwipeTrigger(SwipeDirection.Up, user.id)
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = "Super Like")
            }

            // Like button
            FloatingActionButton(
                onClick = {
                    uiState.nearbyUsers.firstOrNull()?.let { user ->
                        if (pendingSwipe == null) {
                            pendingSwipe = SwipeTrigger(SwipeDirection.Right, user.id)
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.Favorite, contentDescription = "Like")
            }
        }
    }

    // Show detail view when a user is selected
    selectedUser?.let { user ->
        UserDetailView(
            user = user,
            onBack = { selectedUser = null },
            onLike = { viewModel.onSwipe(user.id, true, false) },
            onPass = { viewModel.onSwipe(user.id, false, false) },
            onSuperLike = { viewModel.onSwipe(user.id, true, true) }
        )
    }

    // Match dialog
    if (uiState.showMatchDialog && uiState.lastMatch != null) {
        MatchDialog(
            user = uiState.lastMatch,
            onDismiss = { viewModel.dismissMatchDialog() },
            onSendMessage = { onNavigateToMatches() }
        )
    }

    // Error handling
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // You can show a snackbar or toast here
            viewModel.dismissError()
        }
    }
}

@Composable
fun MatchDialog(
    user: UserProfile?,
    onDismiss: () -> Unit,
    onSendMessage: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "It's a Match! 🎉",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                AsyncImage(
                    model = user?.photos?.firstOrNull(),
                    contentDescription = "${user?.name}'s photo",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "You and ${user?.name} liked each other!",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Keep Swiping")
                    }

                    Button(
                        onClick = {
                            onSendMessage()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Send Message")
                    }
                }
            }
        }
    }
}
