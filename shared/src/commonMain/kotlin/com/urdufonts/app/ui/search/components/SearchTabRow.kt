package com.urdufonts.app.ui.search.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urdufonts.app.ui.search.SearchTab
import com.urdufonts.app.ui.theme.DarkGreen
import com.urdufonts.app.ui.theme.Dimens
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTabRow(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    fontCount: Int,
    styleCount: Int,
    categoryCount: Int,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(SearchTab.FONTS, SearchTab.STYLES, SearchTab.CATEGORIES)

    androidx.compose.foundation.layout.Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.space16, vertical = 4.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = index == selectedTabIndex
            val count = when (tab) {
                SearchTab.FONTS -> fontCount
                SearchTab.STYLES -> styleCount
                SearchTab.CATEGORIES -> categoryCount
            }
            val shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (isSelected) com.urdufonts.app.ui.theme.Mint else Color.White)
                    .border(1.dp, if (isSelected) androidx.compose.ui.graphics.Color(0xFF00642B).copy(alpha = 0.35f) else com.urdufonts.app.ui.theme.LineColor, shape)
                    .clickable { onTabSelected(index) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "${tab.label} ($count)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = NunitoFontFamily,
                    color = if (isSelected) DarkGreen else HeadingBlackColor,
                    maxLines = 1
                )
            }
        }
    }
}
