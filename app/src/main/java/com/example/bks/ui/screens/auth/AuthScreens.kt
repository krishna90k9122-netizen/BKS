package com.example.bks.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bks.ui.components.BksBrandLockup
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksWingEmblem
import com.example.bks.ui.theme.BksTheme
import com.example.bks.utils.InputValidation
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    identifierInput: String,
    passwordInput: String,
    emailInput: String,
    onIdentifierChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordLogin: () -> Unit,
    onSendOtp: (isPasswordReset: Boolean) -> Unit,
    onClearError: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBackClick: (() -> Unit)? = null
) {
    val colors = BksTheme.colors
    var isOtpMode by remember { mutableStateOf(true) }
    var isResetMode by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val trimmedIdentifier = identifierInput.trim()
    val identifierInlineError = if (trimmedIdentifier.isNotEmpty()) InputValidation.identifierError(trimmedIdentifier) else null
    val isPasswordLoginValid = InputValidation.identifierError(trimmedIdentifier) == null && passwordInput.length >= 6
    val trimmedEmail = emailInput.trim()
    val emailInlineError = if (trimmedEmail.isNotEmpty()) InputValidation.emailError(trimmedEmail) else null
    val isEmailValid = InputValidation.emailError(trimmedEmail) == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        if (onBackClick != null) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Attractive Hero Card with BKS Emblem + Welcome Bonus Badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF13161E),
                            Color(0xFF1F2430)
                        )
                    )
                )
                .border(1.dp, colors.gold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BksWingEmblem(size = 38.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "BKS DELIVERY",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = colors.gold
                            )
                            Text(
                                text = "Bike • Auto • Express",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB7C0CE)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.gold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = colors.gold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "₹50 BONUS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.gold
                            )
                        }
                    }
                }

                Text(
                    text = when {
                        !isOtpMode -> "Welcome Back to BKS"
                        isResetMode -> "Reset Your Password"
                        else -> "Create Your Account"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )

                Text(
                    text = when {
                        !isOtpMode -> "Sign in quickly with your registered email or mobile number and password."
                        isResetMode -> "Verify your registered email via OTP to choose a fresh password."
                        else -> "Register once with Email OTP and get ₹50 Welcome Bonus in your BKS Wallet."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD0D6E0)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("₹50 Bonus", "Direct Book Now", "Rider App Bill").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE5EAF2)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        !isOtpMode -> "Account Login"
                        isResetMode -> "Password Reset"
                        else -> "Quick Registration"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Text(
                    text = if (isOtpMode) "Login instead" else "Register",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.goldAccentText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.goldContainer)
                        .clickable {
                            isOtpMode = !isOtpMode
                            isResetMode = false
                            onClearError()
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isOtpMode) {
                Text(
                    text = "Email or Mobile Number",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = identifierInput,
                    onValueChange = onIdentifierChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "name@gmail.com or 9876543210",
                            color = colors.textMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.background,
                        unfocusedContainerColor = colors.background,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.gold
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Password",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Enter your password",
                            color = colors.textMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = colors.textSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.background,
                        unfocusedContainerColor = colors.background,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.gold
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Forgot password? Reset via Email OTP",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.goldAccentText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (trimmedIdentifier.contains("@")) {
                                    onEmailChange(trimmedIdentifier)
                                }
                                isResetMode = true
                                isOtpMode = true
                                onClearError()
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            } else {
                Text(
                    text = "Email Address",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = onEmailChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "name@gmail.com",
                            color = colors.textMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    isError = emailInlineError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.background,
                        unfocusedContainerColor = colors.background,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.gold
                    )
                )

                if (emailInlineError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = emailInlineError,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!isResetMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.goldContainer)
                            .border(1.dp, colors.gold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Register now & get ₹50 Welcome Bonus in your BKS Wallet!",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.goldAccentText
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = "We will send a 4-digit verification code to your email.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
        }

        if (identifierInlineError != null && !isOtpMode && errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = identifierInlineError,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (!isOtpMode) {
            BksPrimaryButton(
                text = if (isLoading) "Logging in..." else "Login",
                enabled = isPasswordLoginValid,
                isLoading = isLoading,
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = onPasswordLogin
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
                onClick = {
                    isResetMode = false
                    isOtpMode = true
                    onClearError()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "New user? Register & get ₹50 bonus →",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.goldAccentText
                )
            }
        } else {
            BksPrimaryButton(
                text = if (isLoading) "Sending OTP..." else if (isResetMode) "Send Reset OTP" else "Verify Email & Register",
                enabled = isEmailValid,
                isLoading = isLoading,
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = { onSendOtp(isResetMode) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
                onClick = {
                    isResetMode = false
                    isOtpMode = false
                    onClearError()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Already have an account? Login →",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.goldAccentText
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = colors.success,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "By continuing, you agree to BKS Jamshedpur Terms of Service & Privacy Policy.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
fun OtpVerificationScreen(
    emailAddress: String,
    otpInput: String,
    onOtpChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onVerifySuccess: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    isEmailSentToInbox: Boolean = false,
    devOtpHint: String? = null,
    onResendOtp: () -> Unit = {}
) {
    val colors = BksTheme.colors
    var resendSeconds by remember { mutableIntStateOf(30) }

    LaunchedEffect(resendSeconds) {
        if (resendSeconds > 0) {
            delay(1000)
            resendSeconds -= 1
        }
    }

    val isOtpComplete = otpInput.length == 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Verify Email OTP",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Enter the 4-digit verification code sent to ${emailAddress.ifBlank { "your email" }}",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(28.dp))

        BasicTextField(
            value = otpInput,
            onValueChange = onOtpChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(colors.gold),
            decorationBox = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(4) { index ->
                        val char = otpInput.getOrNull(index)?.toString() ?: ""
                        val isFocused = otpInput.length == index || (otpInput.length == 4 && index == 3)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surface)
                                .border(
                                    width = if (isFocused) 1.5.dp else 1.dp,
                                    color = if (char.isNotEmpty() || isFocused) colors.gold else colors.border,
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                ),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        val otpHintText = if (isEmailSentToInbox) {
            "Check your email inbox (or Spam folder) for your 4-digit OTP"
        } else {
            "Enter the 4-digit verification code sent to your email"
        }
        Text(
            text = otpHintText,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted
        )

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        BksPrimaryButton(
            text = if (isLoading) "Verifying..." else "Verify & Continue",
            enabled = isOtpComplete,
            isLoading = isLoading,
            trailingIcon = Icons.Rounded.CheckCircle,
            onClick = onVerifySuccess
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (resendSeconds > 0) "Resend code in ${resendSeconds}s" else "Didn't receive OTP?",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            if (resendSeconds == 0) {
                TextButton(
                    onClick = {
                        resendSeconds = 30
                        onResendOtp()
                    }
                ) {
                    Text(
                        text = "Resend OTP",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.goldAccentText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    initialName: String,
    initialPhone: String,
    initialEmail: String,
    initialArea: String,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onCompleteSetup: (name: String, phone: String, email: String, password: String, defaultArea: String) -> Unit
) {
    val colors = BksTheme.colors
    var name by remember { mutableStateOf(if (initialName == "BKS Customer") "" else initialName) }
    var phone by remember {
        mutableStateOf(
            initialPhone.filter { it.isDigit() }.let { digits ->
                if (digits.length >= 10) digits.takeLast(10) else ""
            }
        )
    }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedArea by remember { mutableStateOf(initialArea) }

    val nameInlineError = if (name.isNotEmpty()) InputValidation.nameError(name) else null
    val phoneInlineError = if (phone.isNotEmpty()) InputValidation.mobileError(phone) else null
    val passwordInlineError = if (password.isNotEmpty()) InputValidation.passwordError(password) else null
    val isProfileFormValid =
        InputValidation.nameError(name) == null &&
            InputValidation.mobileError(phone) == null &&
            InputValidation.passwordError(password) == null

    val areas = listOf(
        "Bistupur", "Sakchi", "Sonari", "Kadma",
        "Telco Colony", "Adityapur", "Mango", "Jugsalai"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        BksBrandLockup(showTagline = false)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Complete Your Details",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Add your name and mobile number so riders can coordinate deliveries smoothly.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Full Name *",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                value = name,
                onValueChange = { raw ->
                    if (raw.length <= 60 && raw.none { it.isDigit() }) {
                        name = raw
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = colors.goldAccentText
                    )
                },
                placeholder = { Text("Enter your full name", color = colors.textMuted) },
                singleLine = true,
                isError = nameInlineError != null,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.gold,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = colors.background,
                    unfocusedContainerColor = colors.background,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )
            if (nameInlineError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = nameInlineError,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Mobile Number *",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+91",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.goldAccentText
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw -> phone = raw.filter { it.isDigit() }.take(10) },
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = colors.goldAccentText
                        )
                    },
                    placeholder = { Text("10-digit mobile number", color = colors.textMuted) },
                    singleLine = true,
                    isError = phoneInlineError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.background,
                        unfocusedContainerColor = colors.background,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    )
                )
            }
            if (phoneInlineError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = phoneInlineError,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }

            if (initialEmail.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.background)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = colors.success,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Verified Email: $initialEmail",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Create Password *",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.goldAccentText
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = colors.textSecondary
                        )
                    }
                },
                placeholder = { Text("Minimum 6 characters", color = colors.textMuted) },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.gold,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = colors.background,
                    unfocusedContainerColor = colors.background,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Next time you can login directly with email/mobile + this password (no OTP needed).",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = colors.goldAccentText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Primary Area in Jamshedpur",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                areas.forEach { area ->
                    val isSelected = selectedArea.equals(area, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedArea = area },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) colors.goldContainer else colors.background,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.gold else colors.border
                        )
                    ) {
                        Text(
                            text = area,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) colors.goldAccentText else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        BksPrimaryButton(
            text = if (isLoading) "Saving Account..." else "Continue & Claim ₹50 Bonus",
            enabled = isProfileFormValid,
            isLoading = isLoading,
            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            onClick = { onCompleteSetup(InputValidation.normalizeName(name), phone.trim(), initialEmail, password, selectedArea) }
        )
    }
}
