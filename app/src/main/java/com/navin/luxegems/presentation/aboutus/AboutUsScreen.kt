package com.navin.luxegems.presentation.aboutus

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.NavyDark
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.LuxeIntents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutUsScreen(
    onBack: () -> Unit,
    viewModel: AboutUsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "About Us",
                        fontFamily = CormorantGaramond,
                        fontWeight = FontWeight.SemiBold,
                        color = RoseGold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Champagne)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TopBarBg),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?w=800",
                    contentDescription = "Fine jewelry",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NavyDark.copy(alpha = 0.1f),
                                    DeepNavy.copy(alpha = 0.65f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp),
                ) {
                    Text(
                        text = uiState.storeName,
                        fontFamily = CormorantGaramond,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Champagne,
                    )
                    Text(
                        text = uiState.tagline,
                        fontFamily = DMSans,
                        fontSize = 14.sp,
                        color = Champagne.copy(alpha = 0.9f),
                    )
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                SectionTitle("Our Story")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.story,
                    fontFamily = DMSans,
                    fontSize = 15.sp,
                    color = CharcoalDark,
                    lineHeight = 22.sp,
                )

                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("Our Promise")
                Spacer(modifier = Modifier.height(12.dp))
                PromiseItem("💎", "Hallmark Certified", "Every piece verified for purity and authenticity.")
                PromiseItem("🎨", "Unique Designs", "Exclusive collections crafted by master artisans.")
                PromiseItem("♻️", "Ethically Sourced", "Responsible sourcing with full traceability.")
                PromiseItem("🎁", "Gift Packaging", "Premium packaging for every special occasion.")

                if (uiState.certifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionTitle("Certifications")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.certifications.forEach { cert ->
                            CertificationBadge(label = cert)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("Follow Us")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (uiState.instagramUrl.isNotBlank()) {
                        SocialChip("Instagram") { LuxeIntents.openUrl(context, uiState.instagramUrl) }
                    }
                    if (uiState.facebookUrl.isNotBlank()) {
                        SocialChip("Facebook") { LuxeIntents.openUrl(context, uiState.facebookUrl) }
                    }
                    if (uiState.youtubeUrl.isNotBlank()) {
                        SocialChip("YouTube") { LuxeIntents.openUrl(context, uiState.youtubeUrl) }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontFamily = CormorantGaramond,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = DeepNavy,
    )
}

@Composable
private fun PromiseItem(emoji: String, title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Text(text = emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Column {
                Text(title, fontFamily = DMSans, fontWeight = FontWeight.SemiBold, color = CharcoalDark)
                Text(description, fontFamily = DMSans, fontSize = 13.sp, color = WarmGray)
            }
        }
    }
}

@Composable
private fun CertificationBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(RoseGold.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = DeepNavy)
    }
}

@Composable
private fun SocialChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(DeepNavy)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(label, fontFamily = DMSans, fontSize = 13.sp, color = Champagne)
    }
}
