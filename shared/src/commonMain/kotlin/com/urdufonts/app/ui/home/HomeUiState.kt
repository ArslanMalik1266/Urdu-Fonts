package com.urdufonts.app.ui.home

import com.urdufonts.app.domain.models.FontClassifier
import com.urdufonts.app.domain.models.FontItem

data class HomeUiState(
    val allFonts: List<FontItem> = emptyList(),
    val fonts: List<FontItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // ── Filter sheet ───────────────────────────────────────────────────────
    val isFilterSheetVisible: Boolean = false,
    val expandedFilterSection: FilterSection = FilterSection.CATEGORIES,
    val isCategoriesGridExpanded: Boolean = false,
    val isStylesGridExpanded: Boolean = false,

    // ── Dynamic filter options derived from API data ───────────────────────
    val availableCategories: List<FontClassifier> = emptyList(),
    val availableStyles: List<FontClassifier> = emptyList(),

    // ── Selected filter slugs ──────────────────────────────────────────────
    val selectedCategories: Set<String> = emptySet(),
    val selectedStyles: Set<String> = emptySet(),
    val appliedCategories: Set<String> = emptySet(),
    val appliedStyles: Set<String> = emptySet(),
    // ── Sort + weight count (null = Any) ───────────────────────────────────
    val selectedSort: FontSort = FontSort.POPULAR,
    val appliedSort: FontSort = FontSort.POPULAR,
    val selectedWeight: Int? = null,
    val appliedWeight: Int? = null,
) {
    val hasActiveFilters: Boolean
        get() = appliedCategories.isNotEmpty() || appliedStyles.isNotEmpty() ||
                appliedSort != FontSort.POPULAR || appliedWeight != null

    val totalSelectedFilters: Int
        get() = selectedCategories.size + selectedStyles.size +
                (if (selectedSort != FontSort.POPULAR) 1 else 0) + (if (selectedWeight != null) 1 else 0)
}

enum class FontSort(val label: String) { POPULAR("Popular"), NEWEST("Newest"), A_TO_Z("A to Z") }
