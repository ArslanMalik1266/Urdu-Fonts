package com.urdufonts.app.ui.profile

data class ProfileUiState(
    val isLoggedIn: Boolean = false,
    val isSignUpMode: Boolean = false,
    val isOtpMode: Boolean = false,
    val registrationEmail: String = "",
    val userName: String = "",
    val email: String = "",
    val profileImageUrl: String? = null,
    val isLoading: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val isAppleLoading: Boolean = false,
    /** Sign in with Apple is offered (iOS only). */
    val showAppleSignIn: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val navigateToHome: Boolean = false,
    /** Where the forgot-password flow is; null when it is not open. */
    val resetStep: ResetStep? = null,
    val resetEmail: String = "",
    /** Proof from the emailed reset code, sent with the new password. */
    val resetToken: String = "",
    // ── Account deletion ──
    val deletionReasons: List<Pair<String, String>> = emptyList(),
    val isDeletingAccount: Boolean = false,
    val deletionError: String? = null,
    /** Set after a successful deletion request: the purge time (ISO), or "" when the account is gone at once. */
    val deletionScheduledUntil: String? = null
)

enum class ResetStep { EMAIL, CODE, NEW_PASSWORD }