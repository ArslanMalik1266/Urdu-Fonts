package com.urdufonts.app.ui.onboarding

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.urdufonts.app.resources.*

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urdufonts.app.ui.onboarding.components.CustomPageIndicator
import com.urdufonts.app.ui.onboarding.components.OnboardingItem
import com.urdufonts.app.ui.theme.AppColor
import com.urdufonts.app.ui.theme.DarkGreen
import com.urdufonts.app.ui.theme.GreyColor
import com.urdufonts.app.ui.theme.NunitoFontFamily
import com.urdufonts.app.ui.util.addPressEffect
import kotlinx.coroutines.launch

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onNavigateToHome: () -> Unit
) {
    val pages = viewModel.pages
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Design: mint on the left to cream on the right (same 60% wash as the other screens),
            // solid over the illustration, then fading to white just above the text
            .drawBehind {
                drawRect(Color.White)
                drawRect(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(
                            com.urdufonts.app.ui.theme.HeaderWash.copy(alpha = 0.7f),
                            com.urdufonts.app.ui.theme.CreamWash /* full strength: at 70% its yellow washes out to white and the wash reads green */
                        )
                    )
                )
                drawRect(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to Color.Transparent, 0.45f to Color.Transparent, 0.62f to Color.White
                    )
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ── 1. Top Bar: wordmark + Skip pill ────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.Image(
                painter = org.jetbrains.compose.resources.painterResource(com.urdufonts.app.resources.Res.drawable.home_logo),
                contentDescription = "Urdu Fonts",
                modifier = Modifier.wrapContentHeight()
            )
            Spacer(modifier = Modifier.weight(1f))
            if (pagerState.currentPage < pages.size - 1) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, com.urdufonts.app.ui.theme.LineColor, RoundedCornerShape(12.dp))
                        .addPressEffect { viewModel.onSkipClicked(onNavigateToHome) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Skip",
                        color = GreyColor,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        fontFamily = NunitoFontFamily
                    )
                }
            }
        }

        // ── 2. Onboarding Page Content ───────────────────────────────────────
        // Where the indicator sits inside a resting page, so the pinned copy lines up with the text
        var indicatorOffset by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.geometry.Offset?>(null) }
        var pagerOrigin by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onGloballyPositioned { pagerOrigin = it.positionInRoot() }
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { position ->
                val pageOffset = (pagerState.currentPage - position) + pagerState.currentPageOffsetFraction
                OnboardingItem(
                    page = pages[position],
                    pageOffset = pageOffset,
                    header = {
                        Box(
                            modifier = Modifier
                                .alpha(0f)
                                .onGloballyPositioned {
                                    if (position == pagerState.currentPage && pagerState.currentPageOffsetFraction == 0f) {
                                        indicatorOffset = it.positionInRoot() - pagerOrigin
                                    }
                                }
                        ) { CustomPageIndicator(pageCount = pages.size, currentPage = position) }
                    }
                )
            }
            indicatorOffset?.let { at ->
                Box(modifier = Modifier.offset { androidx.compose.ui.unit.IntOffset(at.x.toInt(), at.y.toInt()) }) {
                    CustomPageIndicator(pageCount = pages.size, currentPage = pagerState.targetPage)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ── 4. Full-Width Action Button (Continue / Get Started) ─────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(52.dp)
                .addPressEffect {
                    scope.launch {
                        if (pagerState.currentPage < pages.size - 1) {
                            pagerState.animateScrollToPage(
                                page = pagerState.currentPage + 1,
                                animationSpec = tween(
                                    durationMillis = 650,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        } else {
                            viewModel.onContinueClicked(
                                pagerState.currentPage,
                                onNavigateToHome
                            )
                        }
                    }
                }
                .clip(RoundedCornerShape(26.dp))
                .background(DarkGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (pagerState.currentPage == pages.size - 1) "Get started" else "Continue",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                fontFamily = NunitoFontFamily
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}