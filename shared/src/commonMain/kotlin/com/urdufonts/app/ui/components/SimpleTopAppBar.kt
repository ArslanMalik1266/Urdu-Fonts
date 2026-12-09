package com.urdufonts.app.ui.components

import com.urdufonts.app.resources.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTopAppBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    onCartClick: () -> Unit = {},
    onSubscriptionClick: (() -> Unit)? = null,
    showSubscriptionIcon: Boolean = true,
    onSearchClick: (() -> Unit)? = null,
    onCloseClick: (() -> Unit)? = null,
    containerColor: Color = Color.Transparent
) {
    TopAppBar(
        modifier = Modifier.padding(horizontal = 4.dp),
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = containerColor
        ),
        navigationIcon = {
            if (onBackClick != null) {
                // Same 16dp edge inset as the Home bar's right-hand icons
                Box(modifier = Modifier.padding(start = 8.dp, end = 8.dp)) {
                    TopBarButton(
                        iconRes = Res.drawable.ic_back,
                        onClick = onBackClick,
                        contentDescription = "Back"
                    )
                }
            }
        },
        title = {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily
            )
        },
        actions = {
            // Home bar layout: 10dp between icons, 8dp to the bar's end (16dp from the screen edge)
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                if (onSearchClick != null) {
                    TopBarButton(
                        iconRes = Res.drawable.ic_search,
                        onClick = onSearchClick,
                        contentDescription = "Search"
                    )
                }
                if (showSubscriptionIcon && onSubscriptionClick != null) {
                    TopBarButton(
                        iconRes = Res.drawable.ic_crown,
                        onClick = onSubscriptionClick,
                        contentDescription = "Subscription",
                        tint = AppColor
                    )
                }
                if (onCloseClick != null) {
                    androidx.compose.material3.IconButton(onClick = onCloseClick) {
                        androidx.compose.material3.Icon(
                            painter = org.jetbrains.compose.resources.painterResource(Res.drawable.ic_close),
                            contentDescription = "Close",
                            tint = HeadingBlackColor
                        )
                    }
                }
            }
        },
    )
}