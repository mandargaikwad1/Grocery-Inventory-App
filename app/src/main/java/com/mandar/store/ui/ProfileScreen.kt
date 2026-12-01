package com.mandar.store.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.mandar.store.ui.theme.StoreTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: FirebaseUser?,
    isDarkMode: Boolean,
    onDarkModeToggle: (Boolean) -> Unit,
    onSignOutClick: () -> Unit,
    onInventoryClick: () -> Unit,
    onReportsClick: () -> Unit,
    onStaffClick: () -> Unit,
    onChangePasswordClick: () -> Unit = {},
    onTwoFactorAuthClick: () -> Unit = {},
    onNotificationSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val darkGreen = Color(0xFF0F2929)
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    var showNotificationDialog by remember { mutableStateOf(false) }
    var showPasswordConfirmDialog by remember { mutableStateOf(false) }

    // Change Password Confirmation Dialog
    if (showPasswordConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordConfirmDialog = false },
            title = { Text("Reset Password") },
            text = { Text("We will send a password reset link to ${user?.email ?: "your email"}. Do you want to proceed?") },
            confirmButton = {
                Button(onClick = {
                    onChangePasswordClick()
                    showPasswordConfirmDialog = false
                }) { Text("Send Link") }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Notification Settings Dialog
    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = { Text("Notification Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NotificationToggleRow("Inventory Alerts")
                    NotificationToggleRow("New Orders")
                    NotificationToggleRow("Sales Reports")
                }
            },
            confirmButton = {
                TextButton(onClick = { 
                    showNotificationDialog = false 
                    onNotificationSettingsClick()
                }) { Text("Done") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "General Store",
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        fontSize = 20.sp
                    )
                },
                actions = {
                    IconButton(onClick = { 
                        Toast.makeText(context, "No new notifications", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onInventoryClick,
                    icon = { Icon(Icons.Outlined.Inventory, contentDescription = "Inventory") },
                    label = { Text("Inventory") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onReportsClick,
                    icon = { Icon(Icons.Outlined.BarChart, contentDescription = "Reports") },
                    label = { Text("Reports") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onStaffClick,
                    icon = { Icon(Icons.Outlined.Badge, contentDescription = "Staff") },
                    label = { Text("Staff") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        unselectedIconColor = Color.Gray,
                        indicatorColor = colorScheme.primary.copy(alpha = 0.1f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Surface(
                            modifier = Modifier.size(100.dp),
                            shape = CircleShape,
                            color = colorScheme.surfaceVariant
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.padding(20.dp),
                                tint = colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            modifier = Modifier.size(32.dp).clickable { 
                                Toast.makeText(context, "Photo upload coming soon", Toast.LENGTH_SHORT).show()
                            },
                            shape = CircleShape,
                            color = darkGreen,
                            border = BorderStroke(2.dp, Color.White)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = user?.displayName ?: "Admin User",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = user?.email ?: "admin@generalstore.com",
                        fontSize = 14.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            "Store Manager",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Account Settings
            ProfileSectionHeader("ACCOUNT SETTINGS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileMenuItem(Icons.Outlined.Lock, "Change Password", onClick = { showPasswordConfirmDialog = true })
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    ProfileMenuItem(Icons.Outlined.Security, "Two-Factor Authentication", "Configured", onClick = onTwoFactorAuthClick)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Preferences
            ProfileSectionHeader("PREFERENCES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileMenuItem(Icons.Outlined.Notifications, "Notification Settings", onClick = { showNotificationDialog = true })
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.DarkMode, null, tint = colorScheme.onSurface)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Dark Mode", modifier = Modifier.weight(1f), fontSize = 14.sp, color = colorScheme.onSurface)
                        Switch(checked = isDarkMode, onCheckedChange = onDarkModeToggle)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Support & Legal
            ProfileSectionHeader("SUPPORT & LEGAL")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileMenuItem(Icons.AutoMirrored.Outlined.HelpOutline, "Help Center", onClick = {
                        uriHandler.openUri("https://support.google.com/firebase")
                    })
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    ProfileMenuItem(Icons.Outlined.PrivacyTip, "Privacy Policy", onClick = {
                        uriHandler.openUri("https://firebase.google.com/support/privacy")
                    })
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    ProfileMenuItem(Icons.Outlined.Gavel, "Terms of Service", onClick = {
                        uriHandler.openUri("https://firebase.google.com/terms")
                    })
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Sign Out Button
            Button(
                onClick = onSignOutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.errorContainer),
                border = BorderStroke(1.dp, colorScheme.error),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = colorScheme.onErrorContainer)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Sign Out", fontWeight = FontWeight.Bold, color = colorScheme.onErrorContainer)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun NotificationToggleRow(label: String) {
    var isEnabled by remember { mutableStateOf(true) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = isEnabled, onCheckedChange = { isEnabled = it })
    }
}

@Composable
fun ProfileSectionHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp, start = 4.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Gray
    )
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, trailingText: String? = null, onClick: () -> Unit = {}) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = colorScheme.onSurface, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, modifier = Modifier.weight(1f), fontSize = 14.sp, color = colorScheme.onSurface)
        if (trailingText != null) {
            Text(trailingText, fontSize = 12.sp, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 8.dp))
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    StoreTheme {
        ProfileScreen(
            user = null,
            isDarkMode = false,
            onDarkModeToggle = {},
            onSignOutClick = {},
            onInventoryClick = {},
            onReportsClick = {},
            onStaffClick = {}
        )
    }
}
