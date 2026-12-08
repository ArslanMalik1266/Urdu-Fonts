package com.urdufonts.app.ui.components

import com.urdufonts.app.resources.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.util.addPressEffect

@Composable
fun DownloadBox(
    onDownloadClick: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(com.urdufonts.app.ui.theme.Mint)
            .addPressEffect{ onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_download),
            contentDescription ="Download",
            modifier = Modifier.size(16.dp),
            colorFilter = ColorFilter.tint(com.urdufonts.app.ui.theme.DarkGreen)
        )
    }
}