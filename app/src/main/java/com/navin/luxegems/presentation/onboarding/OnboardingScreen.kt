package com.navin.luxegems.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.navin.luxegems.ui.components.LuxeGoldButton
import com.navin.luxegems.ui.components.OnboardingPageIndicator
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.WarmGray
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onNavigateToHome: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.navigateHome.collectLatest { onNavigateToHome() }
    }

    val completeOnboarding = { viewModel.completeOnboarding() }
    val skipOnboarding = { viewModel.completeOnboarding() }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (page) {
                0 -> OnboardingPageOne(
                    onGetStarted = {
                        scope.launch { pagerState.animateScrollToPage(1) }
                    },
                )
                1 -> OnboardingPageTwo(
                    onNext = {
                        scope.launch { pagerState.animateScrollToPage(2) }
                    },
                )
                2 -> OnboardingPageThree(
                    onStartExploring = completeOnboarding,
                    onSkip = completeOnboarding,
                )
            }
        }

        Text(
            text = "Skip",
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = when (pagerState.currentPage) {
                1 -> DeepNavy.copy(alpha = 0.55f)
                else -> Champagne.copy(alpha = 0.85f)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 16.dp, end = 24.dp)
                .clickable(onClick = skipOnboarding),
        )
    }
}

@Composable
private fun OnboardingPageOne(
    onGetStarted: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
            .statusBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(56.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(220.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(RoseGold, Champagne, RoseGold)),
                        shape = CircleShape,
                    ),
            )
            AsyncImage(
                model = OnboardingAssets.HERO_IMAGE,
                contentDescription = "Premium jewelry",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(196.dp)
                    .clip(CircleShape),
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "Elevate Your Style",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 34.sp,
            color = Color.White,
            textAlign = TextAlign.Center,
        )

        Text(
            text = "Elevate Your Life",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Italic,
            fontSize = 30.sp,
            color = RoseGold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )

        Text(
            text = "Discover handcrafted pieces that reflect your unique elegance",
            fontFamily = DMSans,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = Champagne.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp, start = 8.dp, end = 8.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        OnboardingPageIndicator(pageCount = 3, currentPage = 0)

        Spacer(modifier = Modifier.height(24.dp))

        LuxeGoldButton(
            text = "Get Started",
            onClick = onGetStarted,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Composable
private fun OnboardingPageTwo(
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryWhite)
            .statusBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(56.dp))

        Text(
            text = buildAnnotatedString {
                append("Jewelry That ")
                withStyle(SpanStyle(color = RoseGold, fontWeight = FontWeight.SemiBold)) {
                    append("Inspires")
                }
            },
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 34.sp,
            color = DeepNavy,
            textAlign = TextAlign.Center,
        )

        Text(
            text = "Curated collections, premium craftsmanship and designs that make you shine",
            fontFamily = DMSans,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = WarmGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))

        AsyncImage(
            model = OnboardingAssets.EDITORIAL_IMAGE,
            contentDescription = "Editorial jewelry",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 120.dp,
                        topEnd = 120.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp,
                    ),
                ),
        )

        Spacer(modifier = Modifier.height(28.dp))

        FeatureRow(
            emoji = "💎",
            title = "Handpicked Collections",
            description = "Every piece selected for exceptional quality and design",
        )
        Spacer(modifier = Modifier.height(16.dp))
        FeatureRow(
            emoji = "✨",
            title = "Hallmark Certified",
            description = "Authentic metals and stones with certified purity",
        )
        Spacer(modifier = Modifier.height(16.dp))
        FeatureRow(
            emoji = "🎁",
            title = "Exclusive Designs",
            description = "Limited-edition styles you won't find anywhere else",
        )

        Spacer(modifier = Modifier.weight(1f))

        OnboardingPageIndicator(
            pageCount = 3,
            currentPage = 1,
            activeColor = RoseGold,
            inactiveColor = WarmGray.copy(alpha = 0.25f),
        )

        Spacer(modifier = Modifier.height(24.dp))

        LuxeGoldButton(
            text = "Next →",
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Composable
private fun OnboardingPageThree(
    onStartExploring: () -> Unit,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
            .statusBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(72.dp))

        Text(
            text = "Discover Timeless Beauty",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 34.sp,
            color = Color.White,
            textAlign = TextAlign.Center,
        )

        Text(
            text = "Explore our curated collection of rings, necklaces, earrings and more — crafted for life's finest moments",
            fontFamily = DMSans,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = Champagne.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )

        Spacer(modifier = Modifier.height(40.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            CategoryPreview(
                imageUrl = OnboardingAssets.RINGS_PREVIEW,
                label = "Rings",
            )
            CategoryPreview(
                imageUrl = OnboardingAssets.NECKLACE_PREVIEW,
                label = "Necklaces",
            )
            CategoryPreview(
                imageUrl = OnboardingAssets.EARRINGS_PREVIEW,
                label = "Earrings",
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        OnboardingPageIndicator(pageCount = 3, currentPage = 2)

        Spacer(modifier = Modifier.height(24.dp))

        LuxeGoldButton(
            text = "Start Exploring →",
            onClick = onStartExploring,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = "Skip",
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = Champagne.copy(alpha = 0.7f),
            modifier = Modifier
                .padding(top = 16.dp, bottom = 36.dp)
                .clickable(onClick = onSkip),
        )
    }
}

@Composable
private fun FeatureRow(
    emoji: String,
    title: String,
    description: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(
                text = title,
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = DeepNavy,
            )
            Text(
                text = description,
                fontFamily = DMSans,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = WarmGray,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun CategoryPreview(
    imageUrl: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .border(1.5.dp, RoseGold.copy(alpha = 0.7f), CircleShape)
                .padding(3.dp),
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        }
        Text(
            text = label,
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Champagne.copy(alpha = 0.9f),
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
