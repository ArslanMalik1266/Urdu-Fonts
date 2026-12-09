package com.urdufonts.app.ui.detailScreen

import org.jetbrains.compose.resources.DrawableResource
import com.urdufonts.app.resources.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withStarted
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.urdufonts.app.domain.models.FontClassifier
import com.urdufonts.app.domain.models.FontItem
import com.urdufonts.app.ui.components.AnimatedDownloadButton
import com.urdufonts.app.ui.components.PremiumBadge
import com.urdufonts.app.ui.components.UnlockPremiumButton
import com.urdufonts.app.ui.components.UrduCanvasPromoCard
import com.urdufonts.app.ui.platform.ExternalNavigator
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.DarkGreen
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.CustomSlider
import com.urdufonts.app.ui.util.ShimmerBox
import com.urdufonts.app.ui.util.addPressEffect
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.urdufonts.app.ads.BannerAdSlot
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.theme.YellowColor
import com.urdufonts.app.ui.util.softShadow
import com.urdufonts.app.ui.util.springOverscroll
import kotlinx.coroutines.flow.collectLatest

private const val DEFAULT_PREVIEW_TEXT = "بہتر کل کی امید اور کامل یقین"
private val URDU_SAMPLE_TEXTS = listOf(
    "بہتر کل کی امید",
    "اللہ اکبر",
    "پاکستان زندہ باد",
    "محبت کی راہ میں"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontDetailScreen(
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onDownloadClick: () -> Unit = {},
    onNavigateToSubscription: () -> Unit = {},
    onOpenUrduCanvas: (() -> Unit)? = null,
    viewModel: FontDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var lastScrollValue by remember { mutableStateOf(0) }
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val adManager: com.urdufonts.app.ads.AdManager = org.koin.compose.koinInject()
    val externalNavigator = org.koin.compose.koinInject<ExternalNavigator>()
    val activity = com.urdufonts.app.ui.platform.rememberPlatformActivity()

    if (uiState.showDownloadLimitBottomSheet) {
        DownloadLimitBottomSheet(
            onDismiss = { viewModel.dismissDownloadLimitBottomSheet() },
            onUpgradeToPremium = onNavigateToSubscription,
            dailyLimit = uiState.dailyFontLimit ?: com.urdufonts.app.domain.models.SubscriptionType.FREE_DAILY_FONTS,
            planName = uiState.planType?.displayName
        )
    }

    val scope = rememberCoroutineScope()

    // No manual preload: WebsCareAds 4.2 preloads every fullscreen placement listed in Firebase

    var showUrduCanvasPromoDialog by remember { mutableStateOf(false) }
    var pendingDownloadSuccessEvent by remember { mutableStateOf<FontDetailViewModel.UiEvent.DownloadSuccess?>(null) }

    val handleDownloadSuccessDismiss = {
        val pendingEvent = pendingDownloadSuccessEvent
        showUrduCanvasPromoDialog = false
        pendingDownloadSuccessEvent = null
        if (pendingEvent != null) {
            if (pendingEvent.shouldShowAd) {
                activity?.let { act ->
                    adManager.showDownloadInterstitialWithCooldown(act) {
                        scope.launch {
                            snackbarHostState.showSnackbar(message = pendingEvent.message)
                        }
                    }
                } ?: run {
                    scope.launch {
                        snackbarHostState.showSnackbar(message = pendingEvent.message)
                    }
                }
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar(message = pendingEvent.message)
                }
            }
        }
    }

    if (showUrduCanvasPromoDialog) {
        UrduCanvasPromoDialog(
            onDismiss = handleDownloadSuccessDismiss,
            onOpenApp = {
                // Close the dialog before leaving the app so its window isn't left attached to a stopped screen
                showUrduCanvasPromoDialog = false
                pendingDownloadSuccessEvent = null
                try {
                    externalNavigator.openOrInstallApp()
                } catch (_: Exception) {
                }
            }
        )
    }

    // 🟢 Listen to ViewModel events (Show Promo Dialog on download success, or Snackbar on error)
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is FontDetailViewModel.UiEvent.DownloadSuccess -> {
                    // Smoothly wait for button animation to reach 100% and show "Downloaded" state
                    delay(400)
                    // Only open the dialog while the screen is visible; suspends until it is
                    lifecycleOwner.lifecycle.withStarted {
                        pendingDownloadSuccessEvent = event
                        showUrduCanvasPromoDialog = true
                    }
                }
                is FontDetailViewModel.UiEvent.DownloadFailure -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(message = event.error)
                    }
                }
                is FontDetailViewModel.UiEvent.ShowSnackbar -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(message = event.message)
                    }
                }
            }
        }
    }
    var isExpanded by remember { mutableStateOf(true) }
    val fontFamily by viewModel.fontFamilyState.collectAsStateWithLifecycle()
    val fontWeights by viewModel.fontWeightsState.collectAsStateWithLifecycle()
    val selectedWeightIndex by viewModel.selectedWeightIndex.collectAsStateWithLifecycle()
    val initialFontFamily by viewModel.initialFontFamily.collectAsStateWithLifecycle()

    // ── Consolidate loading logic: Ready only when API details + Weights + Font Files are loaded ──
    // (no font file → nothing more to load, the page shows the preview image)
    val isContentReady = uiState.fontDetail != null &&
            (uiState.fontFileUnavailable || (initialFontFamily != null && fontWeights.isNotEmpty()))

    LaunchedEffect(scrollState.value) {
        val currentScroll = scrollState.value
        when {
            currentScroll == 0 -> isExpanded = true
            currentScroll > lastScrollValue -> isExpanded = false
            currentScroll < lastScrollValue -> isExpanded = true
        }
        lastScrollValue = currentScroll
    }

    val isBlurActive = showUrduCanvasPromoDialog && com.urdufonts.app.ui.platform.supportsBackgroundBlur

    Scaffold(
        modifier = Modifier.then(
            if (isBlurActive) Modifier.blur(16.dp) else Modifier
        ),
        containerColor = Color.White,
        topBar = {
            DetailTopAppBar(
                modifier = Modifier.background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(com.urdufonts.app.ui.theme.HeaderWash.copy(alpha = 0.7f), com.urdufonts.app.ui.theme.CreamWash /* full strength: at 70% its yellow washes out to white and the wash reads green */))),
                title = uiState.fontDetail?.name ?: "",
                onBackClick = onBackClick,
                onShareClick = {
                    val name = uiState.fontDetail?.name
                    if (name != null) {
                        externalNavigator.shareText("Check out the $name Urdu font on Urdu Fonts: https://play.google.com/store/apps/details?id=com.urdufonts.app")
                    }
                    onShareClick()
                }
            )
        },
        bottomBar = {
            if (isContentReady) {
                BannerAdSlot()
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val parts = data.visuals.message.split("|")
                val title = parts.getOrNull(0) ?: data.visuals.message
                val folderPath = parts.getOrNull(1)

                // A plain white card with a soft, diffused shadow (Material's Snackbar always draws a hard
                // elevation shadow, so it isn't used here)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .softShadow(
                            shadowColor = HeadingBlackColor.copy(alpha = 0.08f),
                            borderRadius = 12.dp,
                            blurValue = 20.dp,
                            offsetY = 4.dp
                        )
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(AppColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.ic_tick),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(AppColor),
                                modifier = Modifier.size(12.dp)
                            )
                        }

                        Column {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = NunitoFontFamily,
                                color = HeadingBlackColor
                            )
                            if (!folderPath.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Saved in: $folderPath",
                                    fontSize = 11.sp,
                                    fontFamily = NunitoFontFamily,
                                    color = HeadingBlackColor.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                    Text(
                        text = "OK",
                        color = AppColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = NunitoFontFamily,
                        modifier = Modifier
                            .clickable { data.dismiss() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        },
        floatingActionButton = {

        // Show download FAB only when content is ready
            if (uiState.errorMessage == null && isContentReady) {
                if (uiState.fontDetail?.isPremium == true && !uiState.isProUser) {
                    // Premium font, not unlocked: never try to download (the API sends no file); sell it instead
                    UnlockPremiumButton(isExpanded = isExpanded, onClick = onNavigateToSubscription)
                } else {
                    AnimatedDownloadButton(
                        downloadState = uiState.downloadState, // 🟢 Passed download state
                        progress = uiState.downloadProgress,   // 🟢 Passed progress value
                        // Full width at rest and when scrolling up; a round button while scrolling down
                        isExpanded = isExpanded,
                        onClick = { viewModel.downloadFont() } // 🟢 Updated click action
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        Crossfade(
            targetState = when {
                uiState.errorMessage != null -> "error"
                isContentReady -> "content"
                else -> "loading"
            },
            animationSpec = tween(durationMillis = 350),
            label = "detail_screen_transition"
        ) { state ->
            when (state) {
                "loading" -> {
                    FontDetailSkeleton(
                        innerPadding = innerPadding,
                        selectedTab = uiState.selectedTab,
                        onTabSelected = viewModel::onTabSelected
                    )
                }
                "error" -> {
                    OfflineErrorState(
                        message = uiState.errorMessage ?: "",
                        onRetry = viewModel::retry,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(Color.White)
                    )
                }
                "content" -> {
                    FontDetailContent(
                        modifier = Modifier.padding(innerPadding)
                            // The top bar and banner already take the bottom space, so imePadding adds only the rest of the keyboard
                            .consumeWindowInsets(innerPadding),
                        uiState = uiState,
                        fontFamily = fontFamily,
                        fontWeights = fontWeights,
                        initialFontFamily = initialFontFamily,
                        selectedWeightIndex = selectedWeightIndex,
                        onWeightSelected = viewModel::onWeightSelected,
                        onTabSelected = viewModel::onTabSelected,
                        onPreviewFontSizeChange = viewModel::onPreviewFontSizeChange,
                        onBoldToggle = viewModel::onBoldToggle,
                        onUnderlineToggle = viewModel::onUnderlineToggle,
                        onOpenUrduCanvas = onOpenUrduCanvas ?: { externalNavigator.openOrInstallApp() },
                        scrollState = scrollState
                    )
                }
            }
        }
    }
}

// ─── Visible fraction helper ─────────────────────────────────────────────────
@Composable
private fun FontDetailContent(
    uiState: FontDetailUiState,
    fontFamily: FontFamily?,
    initialFontFamily: FontFamily?,
    fontWeights: List<Pair<String, FontFamily>>,
    selectedWeightIndex: Int,
    onWeightSelected: (Int) -> Unit,
    onTabSelected: (DetailTab) -> Unit,
    onPreviewFontSizeChange: (Float) -> Unit,
    onBoldToggle: () -> Unit,
    scrollState: ScrollState,
    onUnderlineToggle: () -> Unit,
    onOpenUrduCanvas: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiState.fontDetail ?: return
    val coroutineScope = rememberCoroutineScope()

    var userSelectedTab by remember { mutableStateOf<DetailTab?>(null) }
    var isAboutExpanded by remember { mutableStateOf(false) }
    var isProgrammaticScroll by remember { mutableStateOf(false) }

    var fontSectionY by remember { mutableStateOf(0f) }
    var fontSectionH by remember { mutableStateOf(0f) }
    var previewSectionY by remember { mutableStateOf(0f) }
    var previewSectionH by remember { mutableStateOf(0f) }
    var stylesSectionY by remember { mutableStateOf(0f) }
    var stylesSectionH by remember { mutableStateOf(0f) }
    var aboutSectionY by remember { mutableStateOf(0f) }
    var aboutSectionH by remember { mutableStateOf(0f) }
    var infoSectionY by remember { mutableStateOf(0f) }
    var infoSectionH by remember { mutableStateOf(0f) }

    val density = LocalDensity.current
    val thresholdPx = with(density) { 100.dp.toPx() }
    val scrollY = scrollState.value.toFloat()
    val isAtTop = scrollState.value <= 20

    val scrollDerivedTab = when {
        isAtTop -> DetailTab.FONT
        // At the very bottom the Info section can't reach the threshold line, so select it explicitly
        scrollState.maxValue > 0 && scrollState.value >= scrollState.maxValue - 8 -> DetailTab.INFO
        else -> {
            val currentY = scrollY + thresholdPx
            when {
                infoSectionY > 0f && currentY >= infoSectionY -> DetailTab.INFO
                aboutSectionY > 0f && currentY >= aboutSectionY -> DetailTab.ABOUT
                stylesSectionY > 0f && currentY >= stylesSectionY -> DetailTab.STYLES
                previewSectionY > 0f && currentY >= previewSectionY -> DetailTab.PREVIEW
                else -> DetailTab.FONT
            }
        }
    }

    val activeTab = userSelectedTab ?: scrollDerivedTab

    // Clear clicked tab override ONLY when user manually drags/swipes with finger
    LaunchedEffect(scrollState.isScrollInProgress) {
        if (scrollState.isScrollInProgress) {
            if (!isProgrammaticScroll) {
                userSelectedTab = null
            }
        } else {
            isProgrammaticScroll = false
        }
    }

    LaunchedEffect(activeTab) {
        onTabSelected(activeTab)
    }

    var previewText by remember { mutableStateOf(DEFAULT_PREVIEW_TEXT) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        DetailTabRow(
            modifier = Modifier.fadingHeaderWash(),
            selectedTab = activeTab,
            onTabSelected = { tab ->
                onTabSelected(tab)
                userSelectedTab = tab
                isProgrammaticScroll = true
                isAboutExpanded = (tab == DetailTab.ABOUT)
                coroutineScope.launch {
                    val target = when (tab) {
                        DetailTab.FONT -> 0
                        DetailTab.PREVIEW -> previewSectionY.toInt()
                        DetailTab.STYLES -> stylesSectionY.toInt()
                        DetailTab.ABOUT -> aboutSectionY.toInt()
                        DetailTab.INFO -> infoSectionY.toInt()
                    }
                    scrollState.animateScrollTo(target.coerceAtLeast(0))
                }
            }
        )

        Box(modifier = Modifier.clipToBounds()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                        // Keeps the content above the keyboard while the user types the preview text
                    .imePadding()
                    .verticalScroll(scrollState)
            ) {
            // ── FONT section ─────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // Design: green-to-cream from left to right, rounded at the bottom
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(com.urdufonts.app.ui.theme.HeaderWash.copy(alpha = 0.7f), com.urdufonts.app.ui.theme.CreamWash /* full strength: at 70% its yellow washes out to white and the wash reads green */)
                        ),
                        RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                    )
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
                    .onGloballyPositioned { coords ->
                        fontSectionY = coords.positionInParent().y
                        fontSectionH = coords.size.height.toFloat()
                    }
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                FontPreviewCard(
                    fontFamily = initialFontFamily,
                    fallbackImageUrl = if (uiState.fontFileUnavailable) detail.featureImageUrl else null,
                    previewText = previewText,
                    // The header specimen is shown large, like the design; the slider still grows it further
                    fontSizePx = maxOf(uiState.previewFontSizePx, 26f),
                    isBoldEnabled = uiState.isBoldEnabled,
                    isUnderlineEnabled = uiState.isUnderlineEnabled,
                )
                Spacer(modifier = Modifier.height(16.dp))
                MetadataRow(
                    fontWeight = detail.weightCount.toString(),
                    categories = detail.categories ?: emptyList(),
                    isPremium = detail.isPremium
                )
            }

            // Promo card: below the Preview field, so the text card and the
            // field stay together on screen while the user types
            val promoAndMetadata: @Composable () -> Unit = {
                UrduCanvasPromoCard(
                    onOpenApp = onOpenUrduCanvas,
                    fontName = detail.name,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            if (uiState.fontFileUnavailable) promoAndMetadata()

            // No font file (premium / missing link): there's nothing to type-preview or pick weights from
            if (!uiState.fontFileUnavailable) {
            // ── PREVIEW section ──────────────────────────────────────
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .onGloballyPositioned { coords ->
                        previewSectionY = coords.positionInParent().y
                        previewSectionH = coords.size.height.toFloat()
                    }
            ) {
                SectionHeading(text = "Preview")
                Spacer(modifier = Modifier.height(8.dp))
                PreviewControlsSection(
                    previewText = previewText,
                    onPreviewTextChange = { previewText = it },
                    fontSizePx = uiState.previewFontSizePx,
                    fontFamily = fontFamily,
                    isBoldEnabled = uiState.isBoldEnabled,
                    isUnderlineEnabled = uiState.isUnderlineEnabled,
                    onFontSizeChange = onPreviewFontSizeChange,
                    onBoldToggle = onBoldToggle,
                    onUnderlineToggle = onUnderlineToggle,
                    // Scroll the preview card and the field above the keyboard, so the user sees what they type
                    onFocused = {
                        coroutineScope.launch {
                            delay(350) // let the keyboard open first
                            scrollState.animateScrollTo(fontSectionY.toInt().coerceAtLeast(0))
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── WEIGHTS section ──────────────────────────────────────
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .onGloballyPositioned { coords ->
                        stylesSectionY = coords.positionInParent().y
                        stylesSectionH = coords.size.height.toFloat()
                    }
            ) {
                SectionHeading(text = "Weights")
                Spacer(modifier = Modifier.height(12.dp))

                if (fontWeights.isEmpty()) {
                    // Shimmer while weights are loading
                    repeat(3) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                } else {
                    fontWeights.forEachIndexed { index, (weightName, weightFamily) ->
                        val isSelected = index == selectedWeightIndex
                        // Design: weight name on top, the sample in that weight under it, a hairline between rows
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .addPressEffect {
                                    onWeightSelected(index)
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            // Design: the weight's name, then its number in grey
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = weightName,
                                    fontSize = 15.sp,
                                    color = com.urdufonts.app.ui.theme.Ink,
                                    fontFamily = NunitoFontFamily
                                )
                                weightNumber(weightName)?.let {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = it.toString(), fontSize = 11.5.sp, color = GreyColor, fontFamily = NunitoFontFamily)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = previewText,
                                fontSize = 22.sp,
                                fontFamily = weightFamily,
                                color = com.urdufonts.app.ui.theme.DarkGreen,
                                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (index < fontWeights.lastIndex) {
                            androidx.compose.material3.HorizontalDivider(
                                thickness = 1.dp,
                                color = com.urdufonts.app.ui.theme.LineColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            // Design order: Weights, then the Urdu Canvas card, then About
            promoAndMetadata()

            }
            Spacer(modifier = Modifier.height(12.dp))

            // ── ABOUT section ────────────────────────────────────────
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .onGloballyPositioned { coords ->
                        aboutSectionY = coords.positionInParent().y
                        aboutSectionH = coords.size.height.toFloat()
                    }
            ) {
                AboutSection(
                    aboutText = detail.description,
                    isExpanded = isAboutExpanded,
                    onExpandedChange = { isAboutExpanded = it }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── INFO section ─────────────────────────────────────────
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .onGloballyPositioned { coords ->
                        infoSectionY = coords.positionInParent().y
                        infoSectionH = coords.size.height.toFloat()
                    }
            ) {
                InfoSection(detail = detail)
            }

            Spacer(modifier = Modifier.height(120.dp))
        }
    }
}
}

// Internal accessibility so FontDetailSkeleton.kt can draw it as a static anchor
@Composable
internal fun DetailTabRow(
    selectedTab: DetailTab,
    onTabSelected: (DetailTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        DetailTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = tab.label,
                    fontSize = 14.sp,
                    fontFamily = NunitoFontFamily,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) HeadingBlackColor else GreyColor,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTabSelected(tab) }
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(2.dp)
                            .background(com.urdufonts.app.ui.theme.DarkGreen, RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun FontPreviewCard(
    previewText: String,
    fontSizePx: Float,
    fontFamily: FontFamily?,
    isBoldEnabled: Boolean,
    isUnderlineEnabled: Boolean,
    modifier: Modifier = Modifier,
    fallbackImageUrl: String? = null,
) {
    val cardScrollState = rememberScrollState()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color = Color.Transparent)
            .verticalScroll(cardScrollState)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (fontFamily == null && fallbackImageUrl != null) {
            // Font file isn't available: show the font's preview image instead of a shimmer forever
            val context = coil3.compose.LocalPlatformContext.current
            coil3.compose.AsyncImage(
                model = remember(fallbackImageUrl) {
                    com.urdufonts.app.ui.util.CardImageRequests.font(context, fallbackImageUrl)
                },
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )
        } else if (fontFamily == null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(20.dp)
                )
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(20.dp)
                )
            }
        } else {
            Text(
                text = previewText,
                fontSize = fontSizePx.sp,
                fontFamily = fontFamily,
                fontWeight = if (isBoldEnabled) FontWeight.Bold else FontWeight.Normal,
                textDecoration = if (isUnderlineEnabled) TextDecoration.Underline else null,
                color = com.urdufonts.app.ui.theme.DarkGreen,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MetadataRow(
    fontWeight: String,
    categories: List<FontClassifier>,
    modifier: Modifier = Modifier,
    isPremium: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isPremium) PremiumBadge()
        categories.forEach { category ->
            MetadataChip(text = category.title)
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Weights: $fontWeight",
            fontSize = 12.sp,
            color = GreyColor,
            fontFamily = NunitoFontFamily
        )
    }
}

@Composable
private fun MetadataChip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .addPressEffect()
            .height(30.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .border(BorderStroke(1.dp, com.urdufonts.app.ui.theme.LineColor), RoundedCornerShape(50))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Normal,
            color = com.urdufonts.app.ui.theme.Ink,
            fontFamily = NunitoFontFamily
        )
    }
}

@Composable
private fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = HeadingBlackColor,
        modifier = modifier,
        fontFamily = NunitoFontFamily
    )
}

@Composable
private fun PreviewControlsSection(
    previewText: String,
    onPreviewTextChange: (String) -> Unit,
    fontSizePx: Float,
    fontFamily: FontFamily?,
    isBoldEnabled: Boolean,
    isUnderlineEnabled: Boolean,
    onFontSizeChange: (Float) -> Unit,
    onBoldToggle: () -> Unit,
    onUnderlineToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit = {}
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, if (isFocused) AppColor else com.urdufonts.app.ui.theme.LineColor, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(
            text = "Type your own text",
            fontSize = 12.sp,
            color = GreyColor,
            fontFamily = NunitoFontFamily
        )
        Spacer(modifier = Modifier.height(4.dp))

        AnimatedVisibility(
            visible = isFocused,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(AppColor.copy(alpha = 0.07f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Go to Settings → Language → Add Urdu keyboard",
                        fontSize = 11.sp,
                        color = AppColor,
                        lineHeight = 16.sp,
                        fontFamily = NunitoFontFamily
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // ── Editable text field ──────────────────────────────────────
        val focusManager = LocalFocusManager.current
        // TextFieldValue so the cursor can be put at the end when the field is tapped
        var fieldValue by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(previewText)) }
        if (fieldValue.text != previewText) fieldValue = fieldValue.copy(text = previewText)
        LaunchedEffect(isFocused) {
            if (isFocused) {
                delay(60) // after the tap has placed its own cursor
                fieldValue = fieldValue.copy(selection = androidx.compose.ui.text.TextRange(fieldValue.text.length))
            }
        }

        BasicTextField(
            value = fieldValue,
            onValueChange = {
                fieldValue = it
                if (it.text != previewText) onPreviewTextChange(it.text)
            },
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Normal,
                textDecoration = TextDecoration.None,
                color = com.urdufonts.app.ui.theme.DarkGreen,
                textAlign = TextAlign.Right,
                lineHeight = 28.sp
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(
                    width = 0.dp,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .focusRequester(focusRequester)
                .onFocusChanged {
                    if (it.isFocused && !isFocused) onFocused()
                    isFocused = it.isFocused
                },
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (previewText.isEmpty()) {
                        Text(
                            text = "یہاں لکھیں...",
                            fontSize = 16.sp,
                            color = GreyColor.copy(alpha = 0.4f),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    innerTextField()
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Design: a divider under the text, then "Text size" with B / U on the right,
        // then the slider between a small and a large letter
        androidx.compose.material3.HorizontalDivider(color = com.urdufonts.app.ui.theme.LineColor, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Text size ", fontSize = 12.sp, color = GreyColor, fontFamily = NunitoFontFamily)
            Text(text = "${fontSizePx.toInt()}px", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = com.urdufonts.app.ui.theme.DarkGreen, fontFamily = NunitoFontFamily)
            Spacer(modifier = Modifier.weight(1f))
            StyleToggleIcon(
                iconRes = Res.drawable.ic_bold,
                isActive = isBoldEnabled,
                onClick = onBoldToggle
            )
            Spacer(modifier = Modifier.width(8.dp))
            StyleToggleIcon(
                iconRes = Res.drawable.ic_underline,
                isActive = isUnderlineEnabled,
                onClick = onUnderlineToggle
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "اب", fontSize = 12.sp, color = GreyColor)
            Spacer(modifier = Modifier.width(12.dp))
            CustomSlider(
                value = fontSizePx,
                onValueChange = onFontSizeChange,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "اب", fontSize = 22.sp, color = GreyColor)
        }
    }
}

@Composable
private fun StyleToggleIcon(
    iconRes: DrawableResource,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            // Design: outlined circle buttons; filled soft green while on
            .background(if (isActive) com.urdufonts.app.ui.theme.Mint else Color.White)
            .border(1.dp, if (isActive) Color(0xFF00642B).copy(alpha = 0.35f) else com.urdufonts.app.ui.theme.LineColor, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(if (isActive) com.urdufonts.app.ui.theme.DarkGreen else HeadingBlackColor),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun AboutSection(
    aboutText: String,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var cutIndex by remember { mutableStateOf<Int?>(null) }

    val plainText = remember(aboutText) {
        com.urdufonts.app.ui.util.htmlToPlainText(aboutText)
            .trimEnd()
            .replace(Regex("\\n+$"), "")
            .trimEnd()
    }
    val displayText = buildAnnotatedString {
        if (isExpanded) {
            append(plainText)
            withStyle(
                SpanStyle(
                    color = AppColor,
                    fontWeight = FontWeight.Medium,
                    fontFamily = NunitoFontFamily,
                    fontSize = 13.sp
                )
            ) {
                append("  see less")
            }
        } else {
            val cut = cutIndex
            if (cut != null) {
                val trimmed = plainText.take(cut).trimEnd().trimEnd { !it.isWhitespace() }.trimEnd()
                append(trimmed)
                withStyle(
                    SpanStyle(
                        color = AppColor,
                        fontWeight = FontWeight.Medium,
                        fontFamily = NunitoFontFamily,
                        fontSize = 13.sp
                    )
                ) {
                    append("... see more")
                }
            } else {
                append(plainText)
            }
        }
    }

    Column(modifier = modifier
        .animateContentSize(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )) {
        SectionHeading(text = "About")
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = displayText,
            fontSize = 14.5.sp,
            lineHeight = 22.sp,
            color = com.urdufonts.app.ui.theme.Ink,
            fontFamily = NunitoFontFamily,
            maxLines = if (isExpanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Clip,
            onTextLayout = { result ->
                if (!isExpanded && cutIndex == null && result.hasVisualOverflow) {
                    val lastLine = result.lineCount - 1
                    val lineEnd = result.getLineEnd(lastLine, visibleEnd = true)
                    cutIndex = (lineEnd - 25).coerceAtLeast(0)
                }
            },
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onExpandedChange(!isExpanded) }
        )
    }
}

@Composable
private fun InfoSection(detail: FontItem, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        SectionHeading(text = "Info")
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.dp, com.urdufonts.app.ui.theme.LineColor, RoundedCornerShape(16.dp))
                .padding(vertical = 4.dp)
        ) {
            Column {
                InfoRow(
                    iconRes = Res.drawable.ic_weights,
                    label = "Weight",
                    value = detail.weightCount.toString()
                )
                InfoDivider()
                InfoRow(
                    iconRes = Res.drawable.ic_language,
                    label = "Language",
                    value = detail.language
                )
                InfoDivider()
                InfoRow(
                    iconRes = Res.drawable.ic_developer,
                    label = "Font Developer",
                    value = detail.developer
                )
                InfoDivider()
                InfoRow(
                    iconRes = Res.drawable.ic_font_family,
                    label = "Font Family",
                    value = detail.fontFamily
                )
                InfoDivider()
                InfoRow(iconRes = Res.drawable.ic_format, label = "Format", value = "TTF")
            }
        }
    }
}

@Composable
private fun InfoRow(
    iconRes: DrawableResource,
    label: String,
    value: String,
    valueColor: Color = HeadingBlackColor,
    valueFontWeight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = label, fontSize = 14.sp, color = GreyColor, fontFamily = NunitoFontFamily)
        }
        Text(
            text = value,
            fontSize = 14.sp,
            color = valueColor,
            fontWeight = valueFontWeight,
            fontFamily = NunitoFontFamily
        )
    }
}

@Composable
private fun InfoDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = GreyColor.copy(alpha = 0.15f)
    )
}

@Composable
private fun OfflineErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNoInternet = message.contains("internet", ignoreCase = true) ||
            message.contains("connection", ignoreCase = true) ||
            message.contains("timed out", ignoreCase = true)

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AppColor.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AppColor.copy(alpha = 0.12f))
                        .alpha(if (isNoInternet) pulseAlpha else 1f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            if (isNoInternet) Res.drawable.ic_no_wifi
                            else Res.drawable.ic_error
                        ),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(AppColor),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isNoInternet) "You're Offline" else "Something Went Wrong",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = HeadingBlackColor,
                textAlign = TextAlign.Center,
                fontFamily = NunitoFontFamily
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isNoInternet)
                    "Check your connection and tap retry to load the font."
                else message,
                fontSize = 14.sp,
                color = GreyColor.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                fontFamily = NunitoFontFamily
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AppColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onRetry
                    )
                    .padding(horizontal = 36.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Try Again",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontFamily = NunitoFontFamily
                )
            }
        }
    }
}

/** The CSS weight a style name stands for ("SemiBold" → 600), or null when the name says none or has one. */
private fun weightNumber(name: String): Int? {
    // The name already carries a number ("Regular 400"): don't repeat it
    if (name.any { it.isDigit() }) return null
    val n = name.lowercase().replace(" ", "").replace("-", "").replace("_", "")
    return listOf(
        "extralight" to 200, "ultralight" to 200, "semibold" to 600, "demibold" to 600,
        "extrabold" to 800, "ultrabold" to 800, "thin" to 100, "hairline" to 100, "light" to 300,
        "regular" to 400, "normal" to 400, "book" to 400, "medium" to 500, "bold" to 700,
        "black" to 900, "heavy" to 900
    ).firstOrNull { n.contains(it.first) }?.second
}

/**
 * Design: the top bar's wash carries on behind the tab row and fades out to almost white at its bottom,
 * so the font card below starts as its own band instead of merging with the header.
 */
internal fun Modifier.fadingHeaderWash(): Modifier = this.drawBehind {
    drawRect(Color.White)
    drawRect(
        androidx.compose.ui.graphics.Brush.horizontalGradient(
            listOf(
                com.urdufonts.app.ui.theme.HeaderWash.copy(alpha = 0.7f),
                com.urdufonts.app.ui.theme.CreamWash /* full strength: at 70% its yellow washes out to white and the wash reads green */
            )
        )
    )
    drawRect(
        androidx.compose.ui.graphics.Brush.verticalGradient(
            0f to Color.Transparent, 1f to Color.White.copy(alpha = 0.85f)
        )
    )
}
