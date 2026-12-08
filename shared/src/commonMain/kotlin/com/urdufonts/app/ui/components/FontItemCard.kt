package com.urdufonts.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import coil3.compose.LocalPlatformContext
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.urdufonts.app.domain.models.FontItem
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.addPressEffect

@Composable
fun FontItemCard(
    fontItem: FontItem,
    onDownloadClick: (FontItem) -> Unit,
    onFontClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    patternIndex: Int = 0
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .addPressEffect { onFontClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(1.dp, com.urdufonts.app.ui.theme.LineColor)
    ) {
      // The design's off-white fill and faint star pattern
      androidx.compose.foundation.layout.Box(modifier = Modifier.cardPattern(patternIndex)) {
        Column(
            modifier = Modifier
                .padding(
                    top = 12.dp,
                    bottom = 12.dp,
                    start = 12.dp,
                    end = 12.dp
                )
        ) {
            FontItemHeader(fontItem = fontItem)
            FontItemPreview(fontItem = fontItem, onDownloadClick = onDownloadClick)
        }
      }
    }
}

@Composable
private fun FontItemHeader(fontItem: FontItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = fontItem.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = HeadingBlackColor,
                modifier = Modifier.weight(1f, fill = false),
                fontFamily = NunitoFontFamily,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            if (fontItem.isPremium) PremiumBadge()
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = fontItem.primaryStyleName,
                fontSize = 10.sp,
                color = GreyColor,
                fontWeight = FontWeight.Medium,
                fontFamily = NunitoFontFamily
            )
            Text(
                text = "·",
                fontSize = 10.sp,
                color = GreyColor,
                fontWeight = FontWeight.Medium,
                fontFamily = NunitoFontFamily
            )
            Text(
                text = fontItem.primaryCategoryName,
                fontSize = 10.sp,
                color = GreyColor,
                fontWeight = FontWeight.Medium,
                fontFamily = NunitoFontFamily
            )
            Text(
                text = "|",
                fontSize = 10.sp,
                color = GreyColor,
                fontWeight = FontWeight.Medium,
                fontFamily = NunitoFontFamily
            )
            Text(
                text = "Weights: ${fontItem.weightCount}",
                fontSize = 10.sp,
                color = GreyColor,
                fontWeight = FontWeight.Medium,
                fontFamily = NunitoFontFamily
            )
        }
    }
}

@Composable
private fun FontItemPreview(
    fontItem: FontItem,
    onDownloadClick: (FontItem) -> Unit
) {
    val context = LocalPlatformContext.current
    Row(
        modifier = Modifier.padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DownloadBox(
            onDownloadClick = false,
            onClick = { onDownloadClick(fontItem) }
        )
        AsyncImage(
            model = remember(fontItem.featureImageUrl) {
                com.urdufonts.app.ui.util.CardImageRequests.font(context, fontItem.featureImageUrl)
            },
            contentDescription = fontItem.name,
            modifier = Modifier
                .weight(1f)
                .height(36.dp),
            alignment = Alignment.CenterEnd,
            // Same green as the Styles and Categories samples
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(com.urdufonts.app.ui.theme.DarkGreen)
        )
    }
}