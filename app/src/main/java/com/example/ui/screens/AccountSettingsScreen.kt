package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AccountSecurityState
import com.example.data.SecurityNotification
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestampShort
import com.example.ui.theme.AccountRegistryStore
import com.example.ui.theme.BanRed
import com.example.ui.theme.LocalIsLightTheme
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PureWhite

private enum class AccountSubPage {
    MAIN,
    PASSWORD,
    SECURITY_NOTIFICATIONS,
}

@Composable
fun AccountSettingsScreen(
    currentUser: UserAccount,
    accountSecurityState: UiState<AccountSecurityState?>,
    securityNotificationsState: UiState<List<SecurityNotification>>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onCheckUsername: (String, (Boolean) -> Unit) -> Unit,
    onUpdateUsername: (String, () -> Unit) -> Unit,
    onSetPasskeysEnabled: (Boolean) -> Unit,
    onChangePassword: (
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onComplete: (Result<Unit>) -> Unit,
    ) -> Unit,
    onLogSecurityNotification: (title: String, detail: String, category: String) -> Unit,
    onClearAllSecurityNotifications: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val isLight = LocalIsLightTheme.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var subPage by remember { mutableStateOf(AccountSubPage.MAIN) }
    var showAddAccountDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showUsernameDialog by remember { mutableStateOf(false) }

    val securityState = (accountSecurityState as? UiState.Success)?.data
    val passkeysEnabled = securityState?.passkeysEnabled == true
    val hasPassword = securityState?.hasPassword == true
    val notifications = (securityNotificationsState as? UiState.Success)?.data ?: emptyList()

    val accentColor = if (isLight) Color(0xFF15803D) else Color(0xFF4ADE80)

    BackHandler(enabled = subPage == AccountSubPage.MAIN, onBack = onBack)

    when (subPage) {
        AccountSubPage.PASSWORD -> {
            PasswordChangeScreen(
                hasExistingPassword = hasPassword,
                isSubmitting = isSubmitting,
                onBack = { subPage = AccountSubPage.MAIN },
                onSubmitPassword = { currentPwd, newPwd, confirmPwd, onResult ->
                    onChangePassword(currentPwd, newPwd, confirmPwd) { res ->
                        onResult(res)
                        if (res.isSuccess) {
                            subPage = AccountSubPage.MAIN
                        }
                    }
                }
            )
            return
        }
        AccountSubPage.SECURITY_NOTIFICATIONS -> {
            SecurityNotificationsScreen(
                notificationsState = securityNotificationsState,
                isSubmitting = isSubmitting,
                onBack = { subPage = AccountSubPage.MAIN },
                onClearAll = onClearAllSecurityNotifications
            )
            return
        }
        AccountSubPage.MAIN -> Unit
    }

    if (showAddAccountDialog) {
        AddOrSwitchAccountDialog(
            currentUser = currentUser,
            onDismiss = { showAddAccountDialog = false },
            onAddOrSwitchGoogleAccount = {
                val previousUid = currentUser.uid
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        showAddAccountDialog = false
                        onLogSecurityNotification(
                            "Account switch / sign-in",
                            "Signed into Neon Chat via Google account selector (previous session: $previousUid).",
                            "login"
                        )
                    },
                    onAuthError = { },
                    scope = scope,
                    onAuthCancelled = { }
                )
            },
            onSignOutAndRegister = {
                showAddAccountDialog = false
                onSignOut()
            }
        )
    }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            containerColor = colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = BanRed
                )
            },
            title = {
                Text(
                    text = "Log out of Neon Chat?",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "You can sign back in anytime with your Google account (${currentUser.email}).",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                    modifier = Modifier.testTag("account_logout_confirm_button")
                ) {
                    Text("Log out")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutConfirmDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    if (showUsernameDialog) {
        EditUsernameDialog(
            initialUsername = currentUser.username,
            isSubmitting = isSubmitting,
            onCheckUsername = onCheckUsername,
            onDismiss = { showUsernameDialog = false },
            onSave = { newUsername ->
                onUpdateUsername(newUsername) {
                    showUsernameDialog = false
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top App Bar
        Surface(
            color = colors.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("account_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Account",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Section: Account Actions (Add account & Log out)
            AccountActionRow(
                icon = Icons.Filled.PersonAdd,
                title = "Add account",
                subtitle = "Switch or sign into another Neon Chat account",
                iconTint = colors.onSurfaceVariant,
                titleColor = colors.onSurface,
                onClick = { showAddAccountDialog = true },
                testTag = "account_row_add_account"
            )
            AccountActionRow(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = "Log out",
                subtitle = "Sign out of @${currentUser.username}",
                iconTint = BanRed,
                titleColor = BanRed,
                onClick = { showLogoutConfirmDialog = true },
                testTag = "account_row_logout"
            )

            HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))

            // Login and security
            Text(
                text = "Login and security",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )

            // Passkeys toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSetPasskeysEnabled(!passkeysEnabled) }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("account_row_passkeys"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Passkeys",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (passkeysEnabled) {
                            "Device passkey protection active"
                        } else {
                            "Enable quick, secure device passkey login"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = passkeysEnabled,
                    onCheckedChange = onSetPasskeysEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = colors.onSurfaceVariant,
                        uncheckedTrackColor = colors.surfaceVariant,
                        uncheckedBorderColor = colors.outlineVariant
                    ),
                    modifier = Modifier.testTag("account_passkeys_switch")
                )
            }

            // Password
            AccountActionRow(
                icon = Icons.Filled.Password,
                title = "Password",
                subtitle = if (hasPassword) "Password set • Tap to change" else "Set or update login password",
                iconTint = colors.onSurfaceVariant,
                titleColor = colors.onSurface,
                onClick = { subPage = AccountSubPage.PASSWORD },
                testTag = "account_row_password"
            )

            // Security notifications
            AccountActionRow(
                icon = Icons.Filled.Shield,
                title = "Security notifications",
                subtitle = if (notifications.isEmpty()) {
                    "No security alerts recorded"
                } else {
                    "${notifications.size} security ${if (notifications.size == 1) "alert" else "alerts"}"
                },
                iconTint = colors.onSurfaceVariant,
                titleColor = colors.onSurface,
                onClick = { subPage = AccountSubPage.SECURITY_NOTIFICATIONS },
                testTag = "account_row_security_notifications"
            )

            HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))

            // Your account
            Text(
                text = "Your account",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )

            AccountActionRow(
                icon = Icons.Filled.AlternateEmail,
                title = "Username",
                subtitle = "@${currentUser.username}",
                iconTint = colors.onSurfaceVariant,
                titleColor = colors.onSurface,
                onClick = { showUsernameDialog = true },
                testTag = "account_row_username"
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AccountActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    iconTint: Color,
    titleColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AddOrSwitchAccountDialog(
    currentUser: UserAccount,
    onDismiss: () -> Unit,
    onAddOrSwitchGoogleAccount: () -> Unit,
    onSignOutAndRegister: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val savedAccounts = remember(currentUser.uid) { AccountRegistryStore.getSavedAccounts(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Accounts on this device",
                color = colors.onSurface,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Switch between accounts or add a new Google Neon Chat account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )

                if (savedAccounts.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        savedAccounts.forEach { acc ->
                            val isActive = acc.uid == currentUser.uid
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isActive) colors.primary.copy(alpha = 0.12f) else colors.surfaceVariant,
                                border = BorderStroke(1.dp, if (isActive) colors.primary else colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (isActive) {
                                            onDismiss()
                                        } else {
                                            onAddOrSwitchGoogleAccount()
                                        }
                                    }
                                    .testTag("saved_account_item_${acc.uid}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(
                                        name = acc.name,
                                        photoUrl = acc.photoUrl,
                                        size = 38.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = acc.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (acc.username.isNotBlank()) "@${acc.username}" else acc.email,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Active account",
                                            tint = colors.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.SwapHoriz,
                                            contentDescription = "Switch account",
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onAddOrSwitchGoogleAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_switch_google_account_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add / Switch Google Account")
                }

                OutlinedButton(
                    onClick = onSignOutAndRegister,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_add_account_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out & Register New")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = colors.onSurface)
            }
        }
    )
}

@Composable
private fun PasswordChangeScreen(
    hasExistingPassword: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSubmitPassword: (
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (Result<Unit>) -> Unit,
    ) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrent by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(color = colors.surface, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("password_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Change Password",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (hasExistingPassword) {
                    "Enter your current password and choose a new password (at least 6 characters)."
                } else {
                    "Create a Neon Chat account password. Enter a current verification code/phrase, then set and confirm your new password."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            PasswordField(
                value = currentPassword,
                onValueChange = {
                    currentPassword = it
                    errorMessage = null
                },
                label = "Current Password",
                visible = showCurrent,
                onToggleVisible = { showCurrent = !showCurrent },
                testTag = "password_current_input"
            )

            PasswordField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    errorMessage = null
                },
                label = "New Password",
                visible = showNew,
                onToggleVisible = { showNew = !showNew },
                testTag = "password_new_input"
            )

            PasswordField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    errorMessage = null
                },
                label = "Confirm Password",
                visible = showConfirm,
                onToggleVisible = { showConfirm = !showConfirm },
                testTag = "password_confirm_input"
            )

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BanRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, BanRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = BanRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = {
                    when {
                        currentPassword.isEmpty() -> errorMessage = "Enter your current password"
                        newPassword.length < 6 -> errorMessage = "New password must be at least 6 characters"
                        newPassword != confirmPassword -> errorMessage = "New password and confirmation do not match"
                        newPassword == currentPassword -> errorMessage = "New password must differ from current password"
                        else -> {
                            onSubmitPassword(currentPassword, newPassword, confirmPassword) { res ->
                                res.onFailure { err ->
                                    errorMessage = err.localizedMessage ?: "Failed to update password"
                                }
                            }
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("password_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = colors.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Update Password", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onToggleVisible) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password",
                    tint = colors.onSurfaceVariant
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outlineVariant,
            focusedLabelColor = colors.primary,
            cursorColor = colors.primary,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun SecurityNotificationsScreen(
    notificationsState: UiState<List<SecurityNotification>>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onClearAll: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isLight = LocalIsLightTheme.current
    var showClearConfirm by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = colors.surface,
            title = { Text("Clear all security notifications?", color = colors.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "All recorded login, password, passkey, and account alerts will be removed from your history.",
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                    modifier = Modifier.testTag("security_notifications_confirm_clear")
                ) {
                    Text("Clear all")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearConfirm = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(color = colors.surface, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("security_notifications_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Security notifications",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (notifications.isNotEmpty()) {
                        TextButton(
                            onClick = { showClearConfirm = true },
                            enabled = !isSubmitting,
                            modifier = Modifier.testTag("security_notifications_clear_all")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = null,
                                tint = BanRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Clear all", color = BanRed, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }

        when (notificationsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(notificationsState.message, color = BanRed, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is UiState.Success -> {
                if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceVariant,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsNone,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "No security alerts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "New logins, password updates, passkey changes, and @username updates will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notifications, key = { it.id }) { item ->
                            val (catIcon, catTint) = when (item.category) {
                                "login" -> Icons.AutoMirrored.Filled.Login to if (isLight) Color(0xFF15803D) else OnlineEmerald
                                "password" -> Icons.Filled.Lock to colors.primary
                                "passkey" -> Icons.Filled.Key to if (isLight) Color(0xFF0369A1) else Color(0xFF38BDF8)
                                "username" -> Icons.Filled.AlternateEmail to if (isLight) Color(0xFF6D28D9) else Color(0xFFC084FC)
                                else -> Icons.Filled.Security to BanRed
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("security_notification_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(catTint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = catIcon,
                                            contentDescription = null,
                                            tint = catTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = formatTimestampShort(item.createdAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.detail,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurfaceVariant
                                        )
                                        if (item.deviceInfo.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "Device: ${item.deviceInfo}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
