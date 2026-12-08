package com.urdufonts.app.ui.onboarding

import com.urdufonts.app.resources.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urdufonts.app.data.local.UserPreferences
import com.urdufonts.app.ui.onboarding.model.OnboardingPage
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val userPreferences: UserPreferences
) : ViewModel() {
    val pages = listOf(
        OnboardingPage(
            Res.drawable.onboarding_one_image,
            "All Your Urdu Fonts",
            "Browse, preview, download and use your favourite Urdu fonts on your phone.",
            dotsImageRes = Res.drawable.dots_image
        ),
        OnboardingPage(
            Res.drawable.onboarding_two_screen,
            "Choose from Categories",
            "Explore a wide variety of Urdu fonts and preview them instantly on your phone.",
            dotsImageRes = Res.drawable.dots_image,
            dotCount = 4
        ),
        OnboardingPage(
            Res.drawable.onboarding_screen_three,
            "Browse Font Styles",
            "Find your perfect font, arranged by style: bold, round, thin, condensed and more.",
            hasFloatingAnimation = true
        )
    )

    fun onContinueClicked(currentPage: Int, onFinished: () -> Unit) {
        if (currentPage == pages.size - 1) {
            viewModelScope.launch {
                userPreferences.saveOnboardingCompleted(true)
                onFinished()
            }
        }
    }

    fun onSkipClicked(onFinished: () -> Unit) {
        viewModelScope.launch {
            userPreferences.saveOnboardingCompleted(true)
            onFinished()
        }
    }
}