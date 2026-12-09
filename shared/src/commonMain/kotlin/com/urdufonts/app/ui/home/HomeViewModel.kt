package com.urdufonts.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urdufonts.app.domain.models.FontClassifier
import com.urdufonts.app.domain.models.FontItem
import com.urdufonts.app.domain.usecases.GetBannersUseCase
import com.urdufonts.app.domain.usecases.GetFontsUseCase
import com.urdufonts.app.domain.usecases.GetUserSessionUseCase
import com.urdufonts.app.ui.home.drawer.DrawerMenuItem
import com.urdufonts.app.ui.home.drawer.DrawerUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import coil3.PlatformContext
import com.urdufonts.app.domain.usecases.GetMoreAppsUseCase
import com.urdufonts.app.ui.util.preloadImageUrls

class HomeViewModel(
    private val getFontsUseCase: GetFontsUseCase,
    private val getUserSessionUseCase: GetUserSessionUseCase,
    private val getMoreAppsUseCase: GetMoreAppsUseCase,
    private val context: PlatformContext
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Survives tab switches (the screen's remember{} doesn't), so revisited items skip the fade-in
    val seenItems: MutableSet<Int> = mutableSetOf()

    private val _drawerUiState = MutableStateFlow(DrawerUiState())
    val drawerUiState: StateFlow<DrawerUiState> = _drawerUiState.asStateFlow()

    private var allFonts: List<FontItem> = emptyList()

    init {
        loadFonts()
        observeUserSession()
        fetchMoreApps()
    }

    private fun observeUserSession() {
        viewModelScope.launch {
            getUserSessionUseCase().collect { session ->
                _drawerUiState.update {
                    it.copy(
                        isLoggedIn = session != null,
                        sessionLoaded = true,
                        userName = session?.name,
                        userSubtitle = session?.email ?: "Access premium Urdu fonts",
                        profileImageUrl = session?.avatar
                    )
                }
            }
        }
    }

    private fun fetchMoreApps() {
        viewModelScope.launch {
            try {
                val appsList = getMoreAppsUseCase()
                _drawerUiState.update { it.copy(moreApps = appsList, moreAppsLoaded = true) }
            } catch (_: Exception) {
                _drawerUiState.update { it.copy(moreAppsLoaded = true) }
            }
        }
    }


    private fun loadFonts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                allFonts = getFontsUseCase()

                val uniqueData = withContext(Dispatchers.Default) {
                    val categories = allFonts
                        .flatMap { it.categories.orEmpty() }
                        .distinctBy { it.slug }

                    val styles = allFonts
                        .flatMap { it.styles.orEmpty() }
                        .distinctBy { it.slug }

                    Pair(categories, styles)
                }

                // Full Atomic Wait: Preload initial visible SVG images while Shimmer is active
                val initialImageUrls = allFonts.take(6).mapNotNull { it.featureImageUrl }
                if (initialImageUrls.isNotEmpty()) {
                    preloadImageUrls(context, initialImageUrls, com.urdufonts.app.ui.util.CardImageRequests::font)
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        allFonts = allFonts,
                        fonts = allFonts,
                        availableCategories = uniqueData.first,
                        availableStyles = uniqueData.second
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = com.urdufonts.app.ui.util.UserMessages.forError(e))
                }
            }
        }
    }


    fun retry() = loadFonts()


    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                fonts = applyFilters(current.allFonts, query, current.selectedCategories, current.selectedStyles, current.appliedSort, current.appliedWeight)
            )
        }
    }

    fun clearSearch() {
        _uiState.update { current ->
            current.copy(
                searchQuery = "",
                fonts = applyFilters(current.allFonts, "", current.selectedCategories, current.selectedStyles, current.appliedSort, current.appliedWeight)
            )
        }
    }


    fun showFilterSheet() {
        _uiState.update {
            it.copy(
                isFilterSheetVisible = true,
                expandedFilterSection = FilterSection.CATEGORIES // By default, open Categories section
            )
        }
    }

    fun hideFilterSheet() {
        _uiState.update {
            it.copy(
                isFilterSheetVisible = false,
                expandedFilterSection = FilterSection.NONE,
                isCategoriesGridExpanded = false, // Reset grid state
                isStylesGridExpanded = false      // Reset grid state
            )
        }
    }


    fun toggleFilterSection(section: FilterSection) {
        _uiState.update { current ->
            val next = if (current.expandedFilterSection == section) FilterSection.NONE else section
            current.copy(expandedFilterSection = next)
        }
    }
    fun toggleCategoriesGrid() {
        _uiState.update { it.copy(isCategoriesGridExpanded = !it.isCategoriesGridExpanded) }
    }
    fun toggleStylesGrid() {
        _uiState.update { it.copy(isStylesGridExpanded = !it.isStylesGridExpanded) }
    }


    fun toggleCategory(slug: String) {
        _uiState.update { current ->
            current.copy(selectedCategories = current.selectedCategories.toggle(slug))
        }
    }

    fun toggleStyle(slug: String) {
        _uiState.update { current ->
            current.copy(selectedStyles = current.selectedStyles.toggle(slug))
        }
    }


    fun selectSort(sort: FontSort) {
        _uiState.update { it.copy(selectedSort = sort) }
    }

    fun selectWeight(weight: Int?) {
        _uiState.update { it.copy(selectedWeight = weight) }
    }

    fun selectQuickCategory(slug: String?) {
        _uiState.update { current ->
            val set = if (slug == null) emptySet() else setOf(slug)
            current.copy(
                selectedCategories = set,
                appliedCategories = set,
                fonts = applyFilters(current.allFonts, current.searchQuery, set, current.appliedStyles, current.appliedSort, current.appliedWeight)
            )
        }
    }

    fun clearAllFilters() {
        _uiState.update { current ->
            current.copy(
                selectedCategories = emptySet(),
                selectedStyles = emptySet(),
                appliedCategories = emptySet(),
                appliedStyles = emptySet(),
                selectedSort = FontSort.POPULAR,
                appliedSort = FontSort.POPULAR,
                selectedWeight = null,
                appliedWeight = null,
                expandedFilterSection = FilterSection.NONE,
                isCategoriesGridExpanded = false, // Collapse categories grid
                isStylesGridExpanded = false,     // Collapse styles grid
                fonts = applyFilters(current.allFonts, current.searchQuery, emptySet(), emptySet())
            )
        }
    }

    fun applyFiltersAndClose() {
        _uiState.update { current ->
            current.copy(
                isFilterSheetVisible = false,
                expandedFilterSection = FilterSection.NONE,
                // ✅ Applied mein save karo — yahan se hasActiveFilters true hoga
                appliedCategories = current.selectedCategories,
                appliedStyles = current.selectedStyles,
                appliedSort = current.selectedSort,
                appliedWeight = current.selectedWeight,
                fonts = applyFilters(
                    current.allFonts,
                    current.searchQuery,
                    current.selectedCategories,
                    current.selectedStyles,
                    current.selectedSort,
                    current.selectedWeight
                )
            )
        }
    }


    fun onDrawerMenuItemSelected(item: DrawerMenuItem) {
        _drawerUiState.update { it.copy(selectedItem = item) }
    }


    private fun applyFilters(
        source: List<FontItem>,
        query: String,
        categories: Set<String>,
        styles: Set<String>,
        sort: FontSort = FontSort.POPULAR,
        weight: Int? = null,
    ): List<FontItem> {
        val filtered = source.filter { font ->
            val matchesQuery = query.isBlank() ||
                    font.name.contains(query, ignoreCase = true)
            val matchesCategory = categories.isEmpty() ||
                    font.categories.orEmpty().any { it.slug in categories }
            val matchesStyle = styles.isEmpty() ||
                    font.styles.orEmpty().any { it.slug in styles }
            val count = font.weightCount.trim().toIntOrNull() ?: 1
            val matchesWeight = weight == null || (if (weight >= 5) count >= 5 else count == weight)
            matchesQuery && matchesCategory && matchesStyle && matchesWeight
        }
        return when (sort) {
            FontSort.POPULAR -> filtered
            FontSort.NEWEST -> filtered.sortedByDescending { it.id }
            FontSort.A_TO_Z -> filtered.sortedBy { it.name.lowercase() }
        }
    }
    private fun Set<String>.toggle(id: String): Set<String> =
        if (id in this) this - id else this + id
}
