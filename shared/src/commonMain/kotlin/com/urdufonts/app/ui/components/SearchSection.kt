package com.urdufonts.app.ui.components

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import com.urdufonts.app.resources.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.theme.HeadingBlackColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.addPressEffect // Imported your custom press effect modifier
import com.urdufonts.app.ui.util.softShadow

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

@Composable
fun CustomSearchBar(
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    placeholderText: String = "Search fonts, categories, styles...",
    focusRequester: FocusRequester? = null,
    onClick: (() -> Unit)? = null,
    onDone: () -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) com.urdufonts.app.ui.theme.DarkGreen else com.urdufonts.app.ui.theme.LineColor
    val borderWidth = if (isFocused) 1.5.dp else 1.dp

    val rowModifier = if (readOnly && onClick != null) {
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .softShadow(
                shadowColor = HeadingBlackColor.copy(0.02f),
                offsetY = (0).dp,
                blurValue = 6.dp,
                borderRadius = 999.dp
            )
            .clip(CircleShape)
            .background(Color.White)
            .border(borderWidth, borderColor, CircleShape)
            // Plain tap, no press/scale effect on the search bar
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp)
    } else {
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .softShadow(
                shadowColor = HeadingBlackColor.copy(0.02f),
                offsetY = (0).dp,
                blurValue = 6.dp,
                borderRadius = 999.dp
            )
            .clip(CircleShape)
            .background(Color.White)
            .border(borderWidth, borderColor, CircleShape)
            .padding(horizontal = 14.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_search),
            contentDescription = null,
            tint = GreyColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        if (readOnly) {
            Text(
                text = if (query.isEmpty()) placeholderText else query,
                color = if (query.isEmpty()) GreyColor.copy(alpha = 0.6f) else HeadingBlackColor,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontFamily = NunitoFontFamily,
                modifier = Modifier.weight(1f)
            )
        } else {
            val textModifier = Modifier
                .weight(1f)
                .onFocusChanged { isFocused = it.isFocused }
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = textModifier,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onDone() })
            ) { innerTextField ->
                if (query.isEmpty()) {
                    Text(
                        placeholderText,
                        color = GreyColor.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontFamily = NunitoFontFamily
                    )
                }
                innerTextField()
            }
        }

        if (!readOnly && query.isNotEmpty()) {
            Icon(
                painter = painterResource(Res.drawable.ic_close),
                contentDescription = "Clear text",
                tint = GreyColor,
                modifier = Modifier
                    .size(22.dp)
                    .addPressEffect {
                        onQueryChange("")
                    }
            )
        }
    }
}
