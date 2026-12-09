package com.urdufonts.app.ui.style

import com.urdufonts.app.ui.components.cardPattern
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.ColorFilter
import coil3.compose.AsyncImage
import com.urdufonts.app.domain.models.StyleItem
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.addPressEffect
import com.urdufonts.app.ui.util.bakedSoftShadow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer

private val StyleCardShape = RoundedCornerShape(16.dp)
private val StyleCardBackgroundBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFFFFFF),
        Color(0xFFFFFFFF),
        Color(0xFFFFFFFF),
        Color(0xFFFFFFFF),
        Color(0xFFF9FEF8),
        Color(0xFFEAFBE6)
    )
)

@Composable
fun StyleItemCard(
    style: StyleItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    patternIndex: Int = 0
) {
    com.urdufonts.app.ui.util.LogItemRender("StylesScreen", style.id, style.title)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .addPressEffect {
                onClick()
            }
            .clip(StyleCardShape)
            .cardPattern(patternIndex)
            .border(
                width = 1.dp,
                color = com.urdufonts.app.ui.theme.LineColor,
                shape = StyleCardShape
            )
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = style.title.replaceFirstChar { it.uppercase() },
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = HeadingBlackColor,
                lineHeight = 20.sp,
                fontFamily = NunitoFontFamily

            )

            val context = coil3.compose.LocalPlatformContext.current
            coil3.compose.AsyncImage(
                model = androidx.compose.runtime.remember(style.thumbnailUrl) {
                    com.urdufonts.app.ui.util.CardImageRequests.style(context, style.thumbnailUrl)
                },
                contentDescription = style.title,
                modifier = Modifier.weight(1f).height(36.dp),
                alignment = Alignment.CenterEnd,
                colorFilter = ColorFilter.tint(com.urdufonts.app.ui.theme.DarkGreen)
            )
            Text(
                text = "›",
                fontSize = 22.sp,
                color = GreyColor,
                // Design: a clear gap between the sample image and the chevron
                modifier = Modifier.padding(start = 24.dp)
            )
        }
    }
}