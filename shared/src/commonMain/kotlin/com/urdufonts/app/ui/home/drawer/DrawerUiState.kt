package com.urdufonts.app.ui.home.drawer

import com.urdufonts.app.domain.models.MoreAppItem

data class DrawerUiState(
    val isLoggedIn: Boolean = false,
    // False until the session has been read once, so screens don't flash the logged-out state first
    val sessionLoaded: Boolean = false,
    val userName: String? = null,
    val userSubtitle: String = "Access premium Urdu fonts",
    val profileImageUrl: String? = null,
    val selectedItem: DrawerMenuItem? = null,
    val menuItems: List<DrawerMenuItem> = DrawerMenuItem.all,
    val appVersion: String = "1.0.0",
    val moreApps: List<MoreAppItem> = emptyList(),
    // False until the more-apps request finishes, so the defaults don't flash before the API list
    val moreAppsLoaded: Boolean = false
)