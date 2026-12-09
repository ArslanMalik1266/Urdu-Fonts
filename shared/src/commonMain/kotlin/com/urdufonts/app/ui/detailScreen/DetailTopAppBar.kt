package com.urdufonts.app.ui.detailScreen

import com.urdufonts.app.resources.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urdufonts.app.ui.components.TopBarButton
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTopAppBar(
    title: String,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = HeadingBlackColor,
                fontFamily = NunitoFontFamily
            )
        },
        navigationIcon = {
            Box(modifier = Modifier.padding(start = 8.dp, end = 8.dp)) {
                TopBarButton(
                    iconRes = Res.drawable.ic_back,
                    onClick = { onBackClick() },
                    contentDescription = "ic_back"
                )
            }
        },
        actions = {
            Box(modifier = Modifier.padding(end = 8.dp)) {
                TopBarButton(
                    iconRes = Res.drawable.ic_upload,
                    onClick = { onShareClick() },
                    contentDescription = "Share"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ),
        // Same side padding as the Home and simple bars
        modifier = modifier.padding(horizontal = 4.dp)
    )
}