package com.urdufonts.app.ui.settings

import com.urdufonts.app.ui.util.headerWash
import org.jetbrains.compose.resources.DrawableResource
import com.urdufonts.app.resources.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.rememberAsyncImagePainter
import com.urdufonts.app.domain.models.MoreAppItem
import com.urdufonts.app.ui.components.SimpleTopAppBar
import com.urdufonts.app.ui.home.HomeViewModel
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.DarkGreen
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.addPressEffect
import com.urdufonts.app.ui.util.figmaDropShadow
import com.urdufonts.app.ui.util.figmaInnerShadow
import com.urdufonts.app.ui.util.springOverscroll
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.draw.scale
import org.jetbrains.compose.resources.stringResource

private val BackgroundColor = Color.White
private val SettingsCardShape = RoundedCornerShape(16.dp)

private fun Modifier.settingsCardStyle(): Modifier = this
    .clip(SettingsCardShape)
    .background(Color.White)
    .border(BorderStroke(1.dp, CardBorderColor), SettingsCardShape)
private val GreenAccent = Color(0xFF00642B)
private val DarkGreenAccent = Color(0xFF00642B)
private val SoftGreenIconBg = Color(0xFFEAF6EE)
private val IconTintGreen = Color(0xFF00642B)
private val CardBorderColor = Color(0xFFDCE5DF)
private val SectionTitleColor = Color(0xFF687B72)
private val DividerColor = Color(0xFFDCE5DF)
private val ChevronColor = Color(0xFFB4BAB5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onOpenWebPage: (String) -> Unit,
    onRateUsClick: () -> Unit,
    onOpenHelpSupport: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    notificationsViewModel: NotificationsViewModel = koinViewModel()
) {
    val drawerUiState by viewModel.drawerUiState.collectAsStateWithLifecycle()
    val appVersion = com.urdufonts.app.platform.AppBuildConfig.versionName.ifBlank { "1.0.0" }
    // Cache size walks the whole cache folder, so compute it off the main thread to avoid ANRs
    var cacheSizeText by remember { mutableStateOf("…") }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    val cacheScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        cacheSizeText = withContext(Dispatchers.Default) { com.urdufonts.app.ui.util.formatMegabytes(com.urdufonts.app.ui.platform.AppCache.sizeBytes()) }
    }

    if (showClearCacheDialog) {
        ClearCacheConfirmationDialog(
            onDismiss = { showClearCacheDialog = false },
            onConfirm = {
                showClearCacheDialog = false
                cacheScope.launch {
                    val cleared = withContext(Dispatchers.Default) { com.urdufonts.app.ui.platform.AppCache.clear() }
                    com.urdufonts.app.ui.platform.showToast(if (cleared) "Cache cleared successfully" else "Failed to clear cache")
                    cacheSizeText = withContext(Dispatchers.Default) { com.urdufonts.app.ui.util.formatMegabytes(com.urdufonts.app.ui.platform.AppCache.sizeBytes()) }
                }
            }
        )
    }

    // Notifications: the app's own choice, shown on only while the phone allows them too
    val notificationsChoice by notificationsViewModel.enabled.collectAsStateWithLifecycle()
    val notificationPermission = rememberNotificationPermission()
    val notificationsOn = notificationsChoice && notificationPermission.granted
    LaunchedEffect(notificationsViewModel) {
        notificationsViewModel.offFailed.collect {
            com.urdufonts.app.ui.platform.showToast(org.jetbrains.compose.resources.getString(Res.string.settings_notifications_failed))
        }
    }

    val entitlementRepository: com.urdufonts.app.domain.repo.EntitlementRepository = org.koin.compose.koinInject()
    val adManager: com.urdufonts.app.ads.AdManager = org.koin.compose.koinInject()
    val privacyActivity = com.urdufonts.app.ui.platform.rememberPlatformActivity()
    val userEntitlements by entitlementRepository.entitlementsFlow.collectAsStateWithLifecycle(initialValue = com.urdufonts.app.domain.models.UserEntitlements())
    val showSubIcon = userEntitlements.activeSubscriptionType != com.urdufonts.app.domain.models.SubscriptionType.LIFETIME

    Scaffold(
        modifier = Modifier.then(Modifier.headerWash()),
        containerColor = Color.Transparent,
        topBar = {
            SimpleTopAppBar(
                title = "Settings",
                onBackClick = null,
                onSubscriptionClick = onNavigateToSubscription,
                showSubscriptionIcon = true,
                containerColor = Color.Transparent
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .clipToBounds()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .springOverscroll()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // ── 1. Login / User Header Card ──────────────────────────────
                SettingsUserCard(
                    isLoggedIn = drawerUiState.isLoggedIn,
                    ready = drawerUiState.sessionLoaded,
                    userName = drawerUiState.userName,
                    userSubtitle = drawerUiState.userSubtitle,
                    profileImageUrl = drawerUiState.profileImageUrl,
                    activePlanType = userEntitlements.activeSubscriptionType,
                    pendingChange = userEntitlements.pendingChange,
                    onLoginClick = onNavigateToProfile,
                    onManageSubscription = onNavigateToSubscription
                )

                // ── 3. ACCOUNT Section ───────────────────────────────────────
                SettingsSection(title = "Account") {
                    SettingsRow(
                        iconRes = Res.drawable.ic_drawer_profile,
                        label = "Profile",
                        showDivider = true,
                        onClick = onNavigateToProfile
                    )
                    SettingsSwitchRow(
                        iconRes = Res.drawable.ic_sp_bell,
                        label = stringResource(Res.string.settings_notifications),
                        checked = notificationsOn,
                        showDivider = false,
                        onCheckedChange = {
                            if (notificationsOn) {
                                notificationsViewModel.onNotifications(false)
                            } else {
                                // The phone must allow them too: it asks, or opens the app's notification settings
                                if (!notificationPermission.granted) notificationPermission.turnOn()
                                notificationsViewModel.onNotifications(true)
                            }
                        }
                    )
                }

                // ── 4. SUPPORT & INFO Section ────────────────────────────────
                SettingsSection(title = "Support & info") {
                    SettingsRow(
                        iconRes = Res.drawable.ic_drawer_support,
                        label = stringResource(Res.string.support_title),
                        showDivider = true,
                        onClick = {
                            // Asked here so a support reply can reach the phone
                            if (!notificationPermission.granted) notificationPermission.ask()
                            onOpenHelpSupport()
                        }
                    )
                    SettingsRow(
                        iconRes = Res.drawable.ic_drawer_privacy,
                        label = "Privacy Policy",
                        showDivider = true,
                        onClick = { onOpenWebPage("https://urdufonts.com/privacy-policy") }
                    )
                    // Google (UMP) requires a way to change ad consent for some users, e.g. in the EEA
                    if (adManager.isPrivacyOptionsRequired()) {
                        SettingsRow(
                            iconRes = Res.drawable.ic_drawer_privacy,
                            label = "Ad privacy options",
                            showDivider = true,
                            onClick = { privacyActivity?.let { adManager.showPrivacyOptions(it) } }
                        )
                    }
                    SettingsRow(
                        iconRes = Res.drawable.ic_drawer_rate,
                        label = "Rate Us",
                        showDivider = false,
                        onClick = onRateUsClick
                    )
                }

                // ── 5. MORE APPS Section (Dynamic from API) ──────────────────
                // Defaults only when the API gave nothing; before it answers, show no rows (no 5 -> 4 jump)
                val appsList = when {
                    drawerUiState.moreApps.isNotEmpty() -> drawerUiState.moreApps
                    drawerUiState.moreAppsLoaded -> defaultAppsList
                    else -> emptyList()
                }

                if (appsList.isNotEmpty()) SettingsSection(title = "More apps") {
                    appsList.forEachIndexed { index, app ->
                        MoreAppApiRow(
                            app = app,
                            showDivider = true,
                            onClick = { app.playstoreUrl?.let { onOpenWebPage(it) } }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .addPressEffect{ onOpenWebPage("https://play.google.com/store/apps/developer?id=WebsCare") }
                            .background(Color(0xFFFAFBFA))
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "View all apps",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreenAccent,
                            fontFamily = NunitoFontFamily
                        )
                    }
                }

                // ── 6. Footer ────────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "UrduFonts.com",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenAccent,
                        fontFamily = NunitoFontFamily,
                        modifier = Modifier
                            .addPressEffect { onOpenWebPage("https://urdufonts.com") }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "© 2026 WebsCare Pvt. Ltd. All rights reserved.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFA8AEA9),
                        fontFamily = NunitoFontFamily
                    )
                }

                Spacer(modifier = Modifier.height(96.dp))
            }
        }
    }
}

// ─── Component Helpers ───────────────────────────────────────────────────────

@Composable
private fun SettingsUserCard(
    isLoggedIn: Boolean,
    userName: String?,
    userSubtitle: String,
    profileImageUrl: String?,
    activePlanType: com.urdufonts.app.domain.models.SubscriptionType?,
    pendingChange: com.urdufonts.app.domain.models.PendingChangeDetails? = null,
    onLoginClick: () -> Unit,
    onManageSubscription: () -> Unit,
    ready: Boolean = true
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Hidden (but still taking its space) until the session is known, so the logged-out
            // "Login / Signup" state never flashes before "Manage subscription"
            .graphicsLayer { alpha = if (ready) 1f else 0f }
            .settingsCardStyle()
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isLoggedIn || activePlanType != null) Color(0xFF00642B) else Color(0xFFF0F2EF)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoggedIn && !profileImageUrl.isNullOrBlank()) {
                        Image(
                            painter = rememberAsyncImagePainter(profileImageUrl),
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (isLoggedIn) {
                        Text(
                            text = (userName?.take(1) ?: "U").uppercase(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    } else {
                        Image(
                            painter = painterResource(Res.drawable.ic_drawer_profile),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(Color(0xFF687B72)),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                val planSubtitleText = if (isLoggedIn && userSubtitle.contains('@')) userSubtitle else when (activePlanType) {
                    com.urdufonts.app.domain.models.SubscriptionType.LIFETIME -> "Lifetime Access Active"
                    com.urdufonts.app.domain.models.SubscriptionType.LEGACY -> "Premium Plan Active"
                    com.urdufonts.app.domain.models.SubscriptionType.BASIC,
                    com.urdufonts.app.domain.models.SubscriptionType.PRO,
                    com.urdufonts.app.domain.models.SubscriptionType.BUSINESS -> "${activePlanType.displayName} Plan Active"
                    null -> if (isLoggedIn) {
                        if (userSubtitle.isNotBlank() && userSubtitle != "Access premium Urdu fonts") userSubtitle else ""
                    } else {
                        userSubtitle.ifBlank { "Access premium Urdu fonts" }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isLoggedIn && !userName.isNullOrBlank()) userName else "Join Urdu Fonts",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeadingBlackColor,
                            fontFamily = NunitoFontFamily,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (activePlanType != null) {
                            Spacer(modifier = Modifier.padding(start = 8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFDF67))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = activePlanType.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HeadingBlackColor,
                                    fontFamily = NunitoFontFamily
                                )
                            }
                        }
                    }
                    Text(
                        text = planSubtitleText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = com.urdufonts.app.ui.theme.GreyColor,
                        maxLines = 1,
                        fontFamily = NunitoFontFamily
                    )

                    pendingChange?.let { pending ->
                        val targetName = pending.planName ?: pending.productSku ?: "Monthly"
                        val formattedDate = if (!pending.effectiveAt.isNullOrBlank()) {
                            com.urdufonts.app.ui.util.formatIsoDay(pending.effectiveAt) ?: pending.effectiveAt.orEmpty()
                        } else ""
                        val effectiveText = if (formattedDate.isNotBlank()) " on $formattedDate" else ""
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFFBEB))
                                .border(0.5.dp, Color(0xFFFDE68A), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Downgrading to $targetName$effectiveText",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706),
                                fontFamily = NunitoFontFamily
                            )
                        }
                    }
                }
            }

            if (!isLoggedIn) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .addPressEffect { onLoginClick() }
                        .clip(CircleShape)
                        .background(DarkGreenAccent)
                        .padding(vertical = 10.dp)
                ) {
                    Text(
                        text = "Login / Signup",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NunitoFontFamily
                    )
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .addPressEffect { onManageSubscription() }
                        .clip(CircleShape)
                        .border(BorderStroke(1.dp, DarkGreenAccent.copy(alpha = 0.35f)), CircleShape)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Manage subscription",
                        color = DarkGreenAccent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NunitoFontFamily
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = SectionTitleColor,
            fontFamily = NunitoFontFamily,
            modifier = Modifier.padding(start = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardStyle()
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRow(
    iconRes: DrawableResource,
    label: String,
    trailingText: String? = null,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .addPressEffect { onClick() }
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    colorFilter = ColorFilter.tint(HeadingBlackColor.copy(alpha = 0.75f)),
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily,
                modifier = Modifier.weight(1f)
            )

            if (trailingText != null) {
                Text(
                    text = trailingText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SectionTitleColor,
                    fontFamily = NunitoFontFamily
                )
            }

            Image(
                painter = painterResource(Res.drawable.ic_back),
                contentDescription = null,
                colorFilter = ColorFilter.tint(ChevronColor),
                modifier = Modifier
                    .size(13.dp)
                    .graphicsLayer(rotationZ = 180f)
            )
        }

        if (showDivider) {
            HorizontalDivider(
                color = DividerColor,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

/** A settings row ending in a switch. The row itself does not press: only its switch is tapped. */
@Composable
private fun SettingsSwitchRow(
    iconRes: DrawableResource,
    label: String,
    checked: Boolean,
    showDivider: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    colorFilter = ColorFilter.tint(HeadingBlackColor.copy(alpha = 0.75f)),
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.scale(0.8f),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = DarkGreenAccent,
                    checkedBorderColor = DarkGreenAccent,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = DividerColor,
                    uncheckedBorderColor = CardBorderColor
                )
            )
        }

        if (showDivider) {
            HorizontalDivider(
                color = DividerColor,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun MoreAppApiRow(
    app: MoreAppItem,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .addPressEffect { onClick() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!app.iconUrl.isNullOrBlank()) {
                    Image(
                        painter = rememberAsyncImagePainter(app.iconUrl),
                        contentDescription = app.name,
                        contentScale = ContentScale.Crop,
                        // Grey like the other Settings icons (the icons come from the API in colour)
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) }),
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                } else {
                    Text(
                        text = "اردو",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HeadingBlackColor.copy(alpha = 0.75f)
                    )
                }
            }

            Text(
                text = app.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "↗",
                fontSize = 16.sp,
                color = Color(0xFF687B72)
            )
        }

        if (showDivider) {
            HorizontalDivider(
                color = DividerColor,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

// ─── Default Fallback List for More Apps ─────────────────────────────────────

private val defaultAppsList = listOf(
    MoreAppItem(1, "UrduCanvas: Urdu Design Editor", null, "https://play.google.com/store/apps/details?id=com.webscare.urducanvas"),
    MoreAppItem(2, "Roman Urdu to Urdu Script", null, "https://play.google.com/store/apps/details?id=com.webscare.romanurdutransliteration"),
    MoreAppItem(3, "Urdu Speech to Text Transcribe", null, "https://play.google.com/store/apps/details?id=com.webscare.urduspeechtotext"),
    MoreAppItem(4, "Urdu Text to Speech and Voice", null, "https://play.google.com/store/apps/details?id=com.webscare.urdutexttospeech"),
    MoreAppItem(5, "Urdu OCR – Scan Image to Text", null, "https://play.google.com/store/apps/details?id=com.urduocr.scanner")
)

// ─── Confirmation Dialog ───────────────────────────────────────────────────────

@Composable
private fun ClearCacheConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Icon Header in soft tint circle
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AppColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_clear_cache),
                        contentDescription = null,
                        tint = AppColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = "Clear Cache?",
                    fontSize = 18.sp,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = HeadingBlackColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle
                Text(
                    text = "Clear temporary app files to free up storage space.",
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 14.sp,
                    fontFamily = NunitoFontFamily,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cancel Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .addPressEffect { onDismiss() }
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFDCE5DF), RoundedCornerShape(12.dp))
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 14.sp,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF6B7280)
                        )
                    }

                    // Confirm Clear Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .addPressEffect { onConfirm() }
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColor)
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "Clear Cache",
                            fontSize = 14.sp,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
