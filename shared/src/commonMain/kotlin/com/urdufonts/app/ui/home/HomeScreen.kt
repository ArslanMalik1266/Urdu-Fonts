package com.urdufonts.app.ui.home

import androidx.compose.ui.graphics.drawscope.rotate

import androidx.compose.ui.draw.clip

import androidx.compose.foundation.clickable

import androidx.compose.foundation.border

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.urdufonts.app.ui.components.AppTopBar
import com.urdufonts.app.ui.components.CustomSearchBar
import com.urdufonts.app.ui.components.FilterButton
import com.urdufonts.app.ui.components.FontItemCard
import com.urdufonts.app.ui.components.FontListSkeleton
import com.urdufonts.app.ui.components.OfflineErrorState
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.BlurOverlay
import com.urdufonts.app.ui.util.StaggeredFadeIn
import com.urdufonts.app.ui.util.springOverscroll
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMenuClick: () -> Unit,
    onFontClick: (fontId: String) -> Unit,
    onSearchClick: () -> Unit = {},
    onSubscriptionClick: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val seenItems = viewModel.seenItems
    val listState = rememberLazyListState()


    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        HeaderPattern(modifier = Modifier.fillMaxWidth().height(260.dp))
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    onMenuClick = onSearchClick,
                    onCartClick = { },
                    onSubscriptionClick = onSubscriptionClick,
                    showSubscriptionIcon = true
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)) {
                    HomeHero(
                        categories = uiState.availableCategories,
                        selectedSlug = uiState.appliedCategories.singleOrNull(),
                        onSelect = viewModel::selectQuickCategory
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Explore Fonts",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 20.sp,
                            fontFamily = NunitoFontFamily,
                            color = HeadingBlackColor
                        )
                        FilterButton(
                            onClick = { viewModel.showFilterSheet() },
                            isFilterActive = uiState.hasActiveFilters
                        )
                    }
                }

                // Remember the last error so the fading-out error screen still has text after retry clears it
                var lastErrorMessage by remember { mutableStateOf("") }
                uiState.errorMessage?.let { lastErrorMessage = it }

                Crossfade(
                    targetState = when {
                        uiState.errorMessage != null -> "error"
                        uiState.isLoading -> "loading"
                        else -> "content"
                    },
                    animationSpec = tween(durationMillis = 350),
                    label = "home_screen_transition"
                ) { state ->
                    when (state) {
                        "loading" -> {
                            FontListSkeleton()
                        }
                        "error" -> {
                            OfflineErrorState(
                                message = uiState.errorMessage ?: lastErrorMessage,
                                onRetry = viewModel::retry
                            )
                        }
                        "content" -> {
                            var previousQuery by remember { mutableStateOf(uiState.searchQuery) }
                            var previousCategories by remember { mutableStateOf(uiState.appliedCategories) }
                            var previousStyles by remember { mutableStateOf(uiState.appliedStyles) }
                            LaunchedEffect(
                                uiState.searchQuery,
                                uiState.appliedCategories,
                                uiState.appliedStyles
                            ) {
                                // Only scroll to top if the user actually changed the query or filters
                                if (uiState.searchQuery != previousQuery ||
                                    uiState.appliedCategories != previousCategories ||
                                    uiState.appliedStyles != previousStyles
                                ) {
                                    listState.animateScrollToItem(0)
                                }
                                // Update stored previous values for the next comparison
                                previousQuery = uiState.searchQuery
                                previousCategories = uiState.appliedCategories
                                previousStyles = uiState.appliedStyles
                            }
                            com.urdufonts.app.ui.util.LazyColumnImagePrefetcher(
                                listState = listState,
                                imageUrls = remember(uiState.fonts) { uiState.fonts.mapNotNull { it.featureImageUrl } },
                                requestFor = com.urdufonts.app.ui.util.CardImageRequests::font,
                                bufferAheadCount = 18
                            )
                            Box(modifier = Modifier.clipToBounds()) {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.springOverscroll(),
                                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    itemsIndexed(
                                        items = uiState.fonts,
                                        key = { _, fontItem -> fontItem.id }
                                    ) { index, fontItem ->
                                        val showDivider = index < uiState.fonts.lastIndex
                                        Column(
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            StaggeredFadeIn(
                                                index = index,
                                                seenItems = seenItems
                                            ) {
                                                FontItemCard(
                                                    fontItem = fontItem,
                                                    onDownloadClick = {},
                                                    onFontClick = { onFontClick(fontItem.id.toString()) }
                                                )
                                            }

                                        }

                                        // Small native after the 2nd font, then after every 7 more
                                        if (com.urdufonts.app.ads.isNativeAdSlot(index + 1, first = 2, every = 7)) {
                                            com.urdufonts.app.ads.NativeAdSlot(
                                                placement = com.urdufonts.app.ads.AdPlacement.HOME_NATIVE,
                                                slot = index,
                                                nativeSize = com.urdufonts.app.ads.NativeAdSize.SMALL,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)
                                            )
                                        }
                                    }

                                    item { Spacer(modifier = Modifier.height(88.dp)) }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.isFilterSheetVisible) {
            FilterBottomSheet(
                uiState = uiState,
                sheetState = filterSheetState,
                onDismiss = viewModel::hideFilterSheet,
                onToggleCategory = viewModel::toggleCategory,
                onToggleStyle = viewModel::toggleStyle,
                onToggleSection = viewModel::toggleFilterSection,
                onClearAll = viewModel::clearAllFilters,
                onSelectSort = viewModel::selectSort,
                onSelectWeight = viewModel::selectWeight,
                onApplyFilters = viewModel::applyFiltersAndClose,
                onToggleCategoriesGrid = viewModel::toggleCategoriesGrid,
                onToggleStylesGrid = viewModel::toggleStylesGrid
            )
        }
    }
}


@Composable
private fun HomeHero(
    categories: List<com.urdufonts.app.domain.models.FontClassifier>,
    selectedSlug: String?,
    onSelect: (String?) -> Unit
) {
    Column {
        Text(
            text = "Largest Urdu Fonts Library",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = NunitoFontFamily,
            color = HeadingBlackColor
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            listOf("1000+" to "Urdu fonts", "800+" to "Free fonts", "150+" to "Font families").forEach { (n, l) ->
                Column {
                    Text(n, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = NunitoFontFamily, color = com.urdufonts.app.ui.theme.DarkGreen)
                    Text(l, fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFamily = NunitoFontFamily, color = GreyColor)
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        val priority = remember { listOf("nastaliq", "naskh", "thuluth", "ruqaa", "diwani", "kufic") }
        val ordered = remember(categories) {
            categories.sortedWith(compareBy({ priority.indexOf(it.title.lowercase()).let { i -> if (i < 0) Int.MAX_VALUE else i } }, { it.title.lowercase() }))
        }
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "all") { HomeChip("All", selectedSlug == null) { onSelect(null) } }
            items(ordered.size, key = { ordered[it].slug }) { i ->
                val c = ordered[i]
                HomeChip(c.title, selectedSlug == c.slug) { onSelect(if (selectedSlug == c.slug) null else c.slug) }
            }
        }
    }
}

@Composable
private fun HomeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) com.urdufonts.app.ui.theme.Mint else Color.White)
            .border(1.dp, if (selected) com.urdufonts.app.ui.theme.AppColor else com.urdufonts.app.ui.theme.LineColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = NunitoFontFamily,
            color = if (selected) com.urdufonts.app.ui.theme.DarkGreen else HeadingBlackColor
        )
    }
}


/** Faint geometric (8-point star) pattern behind the Home header, fading downwards. */
@Composable
private fun HeaderPattern(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val cell = 44.dp.toPx()
        val r = cell * 0.32f
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
        var y = cell / 2
        while (y < size.height) {
            val alpha = 0.07f * (1f - y / size.height)
            val color = com.urdufonts.app.ui.theme.DarkGreen.copy(alpha = alpha)
            var x = cell / 2
            while (x < size.width + cell) {
                // Two overlapping squares, one rotated 45 degrees: the classic khatam star
                drawRect(color, topLeft = androidx.compose.ui.geometry.Offset(x - r, y - r), size = androidx.compose.ui.geometry.Size(r * 2, r * 2), style = stroke)
                rotate(45f, pivot = androidx.compose.ui.geometry.Offset(x, y)) {
                    drawRect(color, topLeft = androidx.compose.ui.geometry.Offset(x - r, y - r), size = androidx.compose.ui.geometry.Size(r * 2, r * 2), style = stroke)
                }
                x += cell
            }
            y += cell
        }
    }
}
