package com.urdufonts.app.ui.home

import androidx.compose.foundation.horizontalScroll
import com.urdufonts.app.resources.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urdufonts.app.domain.models.FontClassifier
import com.urdufonts.app.ui.theme.DarkGreen as AppColor
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.addPressEffect

import androidx.compose.foundation.layout.heightIn

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay

// ─── Enum: which accordion section is open ────────────────────────────────────

enum class FilterSection { NONE, CATEGORIES, STYLES }

// ─── Bottom Sheet ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    uiState: HomeUiState,
    onDismiss: () -> Unit,
    onToggleCategory: (String) -> Unit,
    onToggleStyle: (String) -> Unit,
    onToggleSection: (FilterSection) -> Unit,
    onClearAll: () -> Unit,
    onApplyFilters: () -> Unit,
    onSelectSort: (FontSort) -> Unit,
    onSelectWeight: (Int?) -> Unit,
    onToggleCategoriesGrid: () -> Unit, // Add state handler callback
    onToggleStylesGrid: () -> Unit,     // Add state handler callback
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {

    val targetSheetHeight = com.urdufonts.app.ui.util.screenHeightDp() * 0.75f
    val scrollState = rememberScrollState()

    // Independent expand states so Categories and Styles can both be open at the same time
    var isCategoriesOpen by remember { mutableStateOf(true) }
    var isStylesOpen by remember { mutableStateOf(true) }
    // Full-list picker shown inside the sheet: "category", "style" or null
    var picker by remember { mutableStateOf<String?>(null) }
    // No fades: the view switches at once and only the sheet's height animates
    val displayed = picker
    // Natural height of the filters view, measured once before "See all" is ever opened
    var filtersHeight by remember { mutableStateOf(androidx.compose.ui.unit.Dp.Unspecified) }
    val density = androidx.compose.ui.platform.LocalDensity.current

    // Option 2 (Sequential): When Styles grid expands, wait for expansion animation to finish, then smoothly auto-scroll down
    LaunchedEffect(uiState.isStylesGridExpanded) {
        if (uiState.isStylesGridExpanded) {
            delay(280)
            scrollState.animateScrollTo(
                value = scrollState.maxValue,
                animationSpec = tween(
                    durationMillis = 700,
                    easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1.0f)
                )
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        // The handle is drawn inside the sheet, so the green wash starts at the very top edge
        dragHandle = null,
        // The sheet's own white reaches under the navigation bar
        contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0) }
    ) {
        val sheetHeight by androidx.compose.animation.core.animateDpAsState(
            targetValue = if (picker != null) targetSheetHeight else filtersHeight.takeIf { it != androidx.compose.ui.unit.Dp.Unspecified } ?: targetSheetHeight,
            animationSpec = androidx.compose.animation.core.tween(SHEET_RESIZE_MS, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            label = "sheetHeight"
        )
        val washEnd = with(androidx.compose.ui.platform.LocalDensity.current) { 120.dp.toPx() }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged {
                    if (displayed == null && picker == null && filtersHeight == androidx.compose.ui.unit.Dp.Unspecified) {
                        filtersHeight = with(density) { it.height.toDp() }
                    }
                }
                .then(
                    if (filtersHeight == androidx.compose.ui.unit.Dp.Unspecified) Modifier
                    else Modifier.height(sheetHeight)
                )
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                // Design: #E8F5EB at the top edge to white at 120dp
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to com.urdufonts.app.ui.theme.HeaderWash, 1f to Color.White, endY = washEnd
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF91B99C))
            )
            // All three views stay composed; only the one on screen is placed and drawn.
            // Nothing is built when switching, so the new view can fade in right away.
            val resizing = filtersHeight != androidx.compose.ui.unit.Dp.Unspecified
            Box(Modifier.fillMaxWidth().then(if (resizing) Modifier.weight(1f) else Modifier)) {
            listOf("category", "style").forEach { kind ->
                val isCategory = kind == "category"
                Box(
                    if (displayed == kind) Modifier.fillMaxWidth().fillMaxHeight()
                   else Modifier.hiddenButComposed()
                ) {
                    ClassifierPicker(
                        title = if (isCategory) "Category" else "Style",
                        items = if (isCategory) uiState.availableCategories else uiState.availableStyles,
                        selected = if (isCategory) uiState.selectedCategories else uiState.selectedStyles,
                        onToggle = if (isCategory) onToggleCategory else onToggleStyle,
                        onBack = { picker = null }
                    )
                }
            }
            Column(
                if (displayed == null) Modifier
               else Modifier.hiddenButComposed()
            ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filters",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = HeadingBlackColor,
                    fontFamily = NunitoFontFamily
                )
                Text(
                    text = "Reset",
                    color = GreyColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = NunitoFontFamily,
                    modifier = Modifier
                        .addPressEffect(onClick = onClearAll)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }

            Column(modifier = Modifier.verticalScroll(scrollState, enabled = false)) {
                PillRowSection(title = "Sort by") {
                    FontSort.entries.forEach { sort ->
                        PillChip(sort.label, uiState.selectedSort == sort) { onSelectSort(sort) }
                    }
                }
                PillRowSection(
                    title = "Category",
                    seeAll = uiState.availableCategories.size to { picker = "category" }
                ) {
                    uiState.availableCategories
                        .sortedByDescending { it.slug in uiState.selectedCategories }
                        .forEach { c ->
                            PillChip(c.title, c.slug in uiState.selectedCategories) { onToggleCategory(c.slug) }
                        }
                }
                PillRowSection(
                    title = "Style",
                    seeAll = uiState.availableStyles.size to { picker = "style" }
                ) {
                    uiState.availableStyles
                        .sortedByDescending { it.slug in uiState.selectedStyles }
                        .forEach { st ->
                            PillChip(st.title, st.slug in uiState.selectedStyles) { onToggleStyle(st.slug) }
                        }
                }
                PillRowSection(title = "Weights") {
                    PillChip("Any", uiState.selectedWeight == null) { onSelectWeight(null) }
                    (1..5).forEach { w ->
                        PillChip("$w", uiState.selectedWeight == w, square = true) { onSelectWeight(w) }
                    }
                }
            }

            }
            }

            // One button for both views, always at the bottom of the sheet; only its text changes
            val pickerSelected = when (displayed) {
                "category" -> uiState.selectedCategories.size
                "style" -> uiState.selectedStyles.size
                else -> 0
            }
            val total = uiState.totalSelectedFilters
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .addPressEffect { if (displayed != null) picker = null else onApplyFilters() }
                        .clip(RoundedCornerShape(28.dp))
                        .background(AppColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            displayed != null -> if (pickerSelected == 0) "Done" else "Done ($pickerSelected)"
                            total > 0 -> "Show fonts ($total ${if (total == 1) "filter" else "filters"})"
                            else -> "Show all fonts"
                        },
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NunitoFontFamily
                    )
                }
            }
        }
    }
}


// ─── Section header with ic_arrow_up / ic_arrow_down drawable ─────────────────

/** Composed and measured (so it stays ready), but takes no space and is never drawn. */
private fun Modifier.hiddenButComposed(): Modifier = this.layout { m, c ->
    m.measure(c.copy(minHeight = 0, maxHeight = if (c.hasBoundedHeight) c.maxHeight else 2000))
    layout(0, 0) {}
}

private const val SHEET_RESIZE_MS = 280

@Composable
private fun FilterSectionHeader(
    title: String,
    isExpanded: Boolean,
    selectedCount: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .addPressEffect(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily
            )
            if (selectedCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AppColor)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$selectedCount",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NunitoFontFamily
                    )
                }
            }
        }

        Image(
            painter = painterResource(
                if (isExpanded) Res.drawable.ic_arrow_up else Res.drawable.ic_arrow_down
            ),
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            modifier = Modifier.size(22.dp),
            contentScale = ContentScale.Fit
        )
    }
}

// ─── 3-column grid — receives real FontClassifier list from API ───────────────

private sealed class GridItem {
    data class Classifier(val data: FontClassifier) : GridItem()
    data class MoreButton(val count: Int) : GridItem()
    object LessButton : GridItem()
}

@Composable
private fun FilterOptionGrid(
    classifiers: List<FontClassifier>,
    selectedSlugs: Set<String>,
    onToggle: (String) -> Unit,
    isExpanded: Boolean,
    onExpandToggle: () -> Unit,
    initialFullRows: Int = 3
) {
    if (classifiers.isEmpty()) return

    val initialItemsCount = (initialFullRows * 3) + 1

    if (classifiers.size <= initialItemsCount) {
        val rows = classifiers.map { GridItem.Classifier(it) }.chunked(3)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        Box(modifier = Modifier.weight(1f)) {
                            RenderGridItem(item, selectedSlugs, onToggle, onExpandToggle)
                        }
                    }
                    if (rowItems.size < 3) {
                        repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
        return
    }

    val allExpandedItems = remember(classifiers) {
        classifiers.map { GridItem.Classifier(it) } + GridItem.LessButton
    }
    val allExpandedRows = remember(allExpandedItems) { allExpandedItems.chunked(3) }

    val staticRows = remember(allExpandedRows, initialFullRows) { allExpandedRows.take(initialFullRows) }

    val partialRowFirstItemIndex = initialFullRows * 3
    val partialRowFirstItem = classifiers.getOrNull(partialRowFirstItemIndex)
    val partialRowSecondItemIndex = partialRowFirstItemIndex + 1
    val partialRowThirdItemIndex = partialRowFirstItemIndex + 2

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // --- STATIC FULL ROWS ---
        staticRows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f)) {
                        RenderGridItem(item, selectedSlugs, onToggle, onExpandToggle)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // --- PARTIAL ROW (Slot 1 = Item, Slot 2 = +More/Item, Slot 3 = Blank/Item) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Slot 1
            Box(modifier = Modifier.weight(1f)) {
                partialRowFirstItem?.let {
                    RenderGridItem(GridItem.Classifier(it), selectedSlugs, onToggle, onExpandToggle)
                }
            }

            // Slot 2
            Box(modifier = Modifier.weight(1f)) {
                Crossfade(targetState = isExpanded, label = "slot2_crossfade") { expanded ->
                    if (expanded) {
                        classifiers.getOrNull(partialRowSecondItemIndex)?.let {
                            RenderGridItem(GridItem.Classifier(it), selectedSlugs, onToggle, onExpandToggle)
                        } ?: Spacer(modifier = Modifier.fillMaxWidth())
                    } else {
                        RenderGridItem(
                            GridItem.MoreButton(classifiers.size - initialItemsCount),
                            selectedSlugs,
                            onToggle,
                            onExpandToggle
                        )
                    }
                }
            }

            // Slot 3
            Box(modifier = Modifier.weight(1f)) {
                Crossfade(targetState = isExpanded, label = "slot3_crossfade") { expanded ->
                    if (expanded) {
                        classifiers.getOrNull(partialRowThirdItemIndex)?.let {
                            RenderGridItem(GridItem.Classifier(it), selectedSlugs, onToggle, onExpandToggle)
                        } ?: Spacer(modifier = Modifier.fillMaxWidth())
                    } else {
                        Spacer(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // --- COLLAPSIBLE EXTRA ROWS ---
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = spring(dampingRatio = 0.8f, stiffness = 120f)) +
                    fadeIn(animationSpec = spring(dampingRatio = 0.8f, stiffness = 120f)),
            exit = shrinkVertically(animationSpec = spring(dampingRatio = 0.8f, stiffness = 120f)) +
                    fadeOut(animationSpec = spring(dampingRatio = 0.8f, stiffness = 120f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(8.dp))

                val collapsibleRows = remember(allExpandedRows, initialFullRows) {
                    allExpandedRows.drop(initialFullRows + 1)
                }

                collapsibleRows.forEachIndexed { index, rowItems ->
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            Box(modifier = Modifier.weight(1f)) {
                                RenderGridItem(item, selectedSlugs, onToggle, onExpandToggle)
                            }
                        }
                        if (rowItems.size < 3) {
                            repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

// --- REUSABLE COMPOSABLE FOR INDIVIDUAL GRID CHIPS ---
@Composable
private fun RenderGridItem(
    item: GridItem,
    selectedSlugs: Set<String>,
    onToggle: (String) -> Unit,
    onExpandToggle: () -> Unit
) {
    when (item) {
        is GridItem.Classifier -> {
            FilterChipItem(
                label = item.data.title,
                slug = item.data.slug,
                isSelected = item.data.slug in selectedSlugs,
                onToggle = { onToggle(item.data.slug) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        is GridItem.MoreButton -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .addPressEffect { onExpandToggle() }
                    .clip(RoundedCornerShape(20.dp))
                    .background(com.urdufonts.app.ui.theme.Mint)
                    .border(1.dp, AppColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            ) {
                Text(
                    text = "+${item.count} More",
                    color = AppColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = NunitoFontFamily
                )
            }
        }
        is GridItem.LessButton -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .addPressEffect { onExpandToggle() }
                    .clip(RoundedCornerShape(20.dp))
                    .background(com.urdufonts.app.ui.theme.Mint)
                    .border(1.dp, AppColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            ) {
                Text(
                    text = "Show Less",
                    color = AppColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = NunitoFontFamily
                )
            }
        }
    }
}




// ─── Single chip — solid AppColor circle, no icon ─────────────────────────────

@Composable
private fun FilterChipItem(
    label: String,
    slug: String,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) AppColor else com.urdufonts.app.ui.theme.LineColor
    val textColor = HeadingBlackColor

    Row(
        modifier = modifier
            .addPressEffect {
                onToggle()
            }
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) com.urdufonts.app.ui.theme.Mint else Color.White)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
            maxLines = 1,
            textAlign = TextAlign.Center,
            fontFamily = NunitoFontFamily
        )
    }
}


@Composable
private fun PillRowSection(
    title: String,
    seeAll: Pair<Int, () -> Unit>? = null,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily,
                modifier = Modifier.weight(1f)
            )
            if (seeAll != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .addPressEffect(onClick = seeAll.second)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "See all ${seeAll.first}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColor,
                        fontFamily = NunitoFontFamily
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    androidx.compose.material3.Icon(
                        painter = org.jetbrains.compose.resources.painterResource(com.urdufonts.app.resources.Res.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = AppColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) { content() }
    }
}

@Composable
private fun PillChip(label: String, selected: Boolean, square: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) com.urdufonts.app.ui.theme.Mint else Color.White)
            // Design: selected pills get a soft green border, like Home's chips
            .border(1.dp, if (selected) Color(0xFF94CDA3) else com.urdufonts.app.ui.theme.LineColor, shape)
            .addPressEffect(onClick = onClick)
            .then(if (square) Modifier.size(width = 40.dp, height = 36.dp) else Modifier.height(36.dp).padding(horizontal = 16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) com.urdufonts.app.ui.theme.DarkGreen else HeadingBlackColor,
            fontFamily = NunitoFontFamily
        )
    }
}


@Composable
private fun SeeAllLink(count: Int, onClick: () -> Unit) {
    Text(
        text = "See all $count \u203A",
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColor,
        fontFamily = NunitoFontFamily,
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .addPressEffect(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
    )
}

@Composable
private fun ClassifierPicker(
    title: String,
    items: List<com.urdufonts.app.domain.models.FontClassifier>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val shown = remember(items, query) {
        items.sortedBy { it.title.lowercase() }.filter { query.isBlank() || it.title.contains(query.trim(), ignoreCase = true) }
    }
    val context = coil3.compose.LocalPlatformContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\u2039",
                fontSize = 30.sp,
                color = HeadingBlackColor,
                modifier = Modifier.clip(RoundedCornerShape(20.dp)).addPressEffect(onClick = onBack).padding(horizontal = 12.dp)
            )
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Clear", color = if (selected.isNotEmpty()) AppColor else GreyColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = NunitoFontFamily,
                modifier = Modifier
                    .addPressEffect(enabled = selected.isNotEmpty()) { selected.toList().forEach(onToggle) }
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            )
        }
        val fieldShape = RoundedCornerShape(24.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(48.dp)
                .clip(fieldShape)
                .border(1.dp, com.urdufonts.app.ui.theme.LineColor, fieldShape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Design: search icon at the start of the field
            androidx.compose.foundation.Image(
                painter = org.jetbrains.compose.resources.painterResource(com.urdufonts.app.resources.Res.drawable.ic_search),
                contentDescription = null,
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(GreyColor),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = HeadingBlackColor, fontFamily = NunitoFontFamily),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (query.isEmpty()) Text(if (title == "Category") "Search ${items.size} categories" else "Search ${items.size} styles", fontSize = 15.sp, color = GreyColor, fontFamily = NunitoFontFamily)
                    inner()
                }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.weight(1f)) {
            items(shown.size, key = { shown[it].slug }) { i ->
                val item = shown[i]
                val isOn = item.slug in selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .addPressEffect { onToggle(item.slug) }
                        .padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        color = HeadingBlackColor,
                        fontFamily = NunitoFontFamily,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.thumbnailUrl != null) {
                        coil3.compose.AsyncImage(
                            model = remember(item.thumbnailUrl) { com.urdufonts.app.ui.util.CardImageRequests.style(context, item.thumbnailUrl) },
                            contentDescription = null,
                            modifier = Modifier.height(28.dp).width(72.dp),
                            alignment = Alignment.CenterEnd,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(AppColor)
                        )
                    }
                    androidx.compose.material3.Checkbox(
                        checked = isOn,
                        onCheckedChange = { onToggle(item.slug) },
                        colors = androidx.compose.material3.CheckboxDefaults.colors(
                            checkedColor = AppColor,
                            uncheckedColor = Color(0xFFC8C8C8)
                        )
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = com.urdufonts.app.ui.theme.LineColor, modifier = Modifier.padding(start = 20.dp))
            }
        }
    }
}
