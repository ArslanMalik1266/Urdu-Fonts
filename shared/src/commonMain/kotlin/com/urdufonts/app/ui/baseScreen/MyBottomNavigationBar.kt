package com.urdufonts.app.ui.baseScreen

import com.urdufonts.app.resources.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.urdufonts.app.ui.navigation.Screen

@Composable
fun MyBottomNavigationBar(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val items = remember {
        listOf(
            NavBarItem(screen = Screen.Home, icon = Res.drawable.ic_home, selectedIcon = Res.drawable.ic_home_selected, label = "Home"),
            NavBarItem(screen = Screen.styles, icon = Res.drawable.ic_styles, selectedIcon = Res.drawable.ic_styles_selected, label = "Styles"),
            NavBarItem(screen = Screen.categories, icon = Res.drawable.ic_categories, selectedIcon = Res.drawable.ic_categories_selected, label = "Categories"),
            NavBarItem(screen = Screen.Settings, icon = Res.drawable.ic_settings, selectedIcon = Res.drawable.ic_settings_selected, label = "Settings"),
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var activeIndex by remember { mutableStateOf(0) }
    LaunchedEffect(currentRoute) {
        val index = items.indexOfFirst { it.screen.route == currentRoute }
        if (index != -1) {
            activeIndex = index // Only update if it's one of the main tabs, retaining the index on sub-screens!
        }
    }

    SimpleBottomNavigationBar(
        modifier = modifier,
        items = items,
        selectedIndex = activeIndex,
        onItemSelected = { index ->
            val selectedItem = items.getOrNull(index)
            if (selectedItem != null) {
                if (currentRoute == selectedItem.screen.route) {
                    return@SimpleBottomNavigationBar
                }
                com.urdufonts.app.ui.util.PerfDiagnostics.logTabTap(selectedItem.screen.route)
                com.urdufonts.app.ui.util.PerfDiagnostics.logNavStart(selectedItem.screen.route)
                navController.navigate(selectedItem.screen.route) {
                    // The graph starts at Splash, which is removed once Home opens; popping to it found nothing, so
                    // every tab tap stacked a fresh screen + ViewModel (skeleton again). Home is the real root.
                    popUpTo(Screen.Home.route) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    )
}
