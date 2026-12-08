package com.urdufonts.app.ui.onboarding.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.GreyColor

@Composable
fun CustomPageIndicator(pageCount: Int, currentPage: Int) {
    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Text(
            text = "0${currentPage + 1} / 0$pageCount",
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = GreyColor,
            fontFamily = com.urdufonts.app.ui.theme.NunitoFontFamily
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(10.dp))
        repeat(pageCount) { index ->
            val color by androidx.compose.animation.animateColorAsState(
                targetValue = if (index <= currentPage) com.urdufonts.app.ui.theme.DarkGreen else com.urdufonts.app.ui.theme.LineColor,
                label = "dash"
            )
            // The active pill grows and the old one shrinks, in place
            val width by androidx.compose.animation.core.animateDpAsState(
                targetValue = if (index == currentPage) 22.dp else 12.dp,
                animationSpec = androidx.compose.animation.core.tween(350),
                label = "dashWidth"
            )
            Box(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .height(3.dp)
                    .width(width)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}
