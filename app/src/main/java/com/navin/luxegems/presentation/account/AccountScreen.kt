package com.navin.luxegems.presentation.account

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.R
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.LightGray
import com.navin.luxegems.ui.theme.NavyLight
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.LuxeIntents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountScreen(
    onNavigateToWishlist: () -> Unit,
    onNavigateToEnquiries: () -> Unit,
    onNavigateToRecentlyViewed: () -> Unit,
    onNavigateToStoreLocator: () -> Unit,
    onNavigateToContactUs: () -> Unit,
    onNavigateToAboutUs: () -> Unit,
    viewModel: AccountViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            ProfileHeader(tagline = uiState.tagline)

            MenuSection(title = "My Activity") {
                MenuItem("💎", "My Wishlist", onNavigateToWishlist)
                MenuItem("📋", "My Enquiries", onNavigateToEnquiries)
                MenuItem("👁️", "Recently Viewed", onNavigateToRecentlyViewed)
            }

            MenuSection(title = "Store") {
                MenuItem("🏪", "Visit Our Store", onNavigateToStoreLocator)
                MenuItem("📞", "Contact Us", onNavigateToContactUs)
                MenuItem("ℹ️", "About Us", onNavigateToAboutUs)
            }

            MenuSection(title = "App") {
                MenuItem("⭐", "Rate App") {
                    LuxeIntents.rateApp(context, context.packageName)
                }
                MenuItem("📤", "Share App") {
                    LuxeIntents.shareApp(
                        context,
                        context.getString(R.string.share_message),
                        context.getString(R.string.play_store_url),
                    )
                }
                MenuItem("🔒", "Privacy Policy") {
                    LuxeIntents.openUrl(context, context.getString(R.string.privacy_policy_url))
                }
                MenuItem("📄", "Terms & Conditions") {
                    LuxeIntents.openUrl(context, context.getString(R.string.terms_url))
                }
            }

            AppInfoSection(
                version = uiState.appVersion,
                lastUpdateMillis = uiState.lastCatalogUpdateMillis,
                isRefreshing = uiState.isRefreshing,
                refreshMessage = uiState.refreshMessage,
                onRefresh = viewModel::refreshCatalog,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileHeader(tagline: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(DeepNavy, NavyLight)),
            )
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(RoseGold.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "LG",
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = RoseGold,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Welcome to LuxeGems",
                fontFamily = CormorantGaramond,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Champagne,
            )
            Text(
                text = tagline,
                fontFamily = DMSans,
                fontSize = 14.sp,
                color = Champagne.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun MenuSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = title,
            fontFamily = DMSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = WarmGray,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
        )
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun MenuItem(emoji: String, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = label,
            fontFamily = DMSans,
            fontSize = 15.sp,
            color = CharcoalDark,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = WarmGray,
        )
    }
    HorizontalDivider(color = LightGray.copy(alpha = 0.4f))
}

@Composable
private fun AppInfoSection(
    version: String,
    lastUpdateMillis: Long,
    isRefreshing: Boolean,
    refreshMessage: String?,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Version $version",
            fontFamily = DMSans,
            fontSize = 13.sp,
            color = WarmGray,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Last catalog update: ${formatLastUpdate(lastUpdateMillis)}",
            fontFamily = DMSans,
            fontSize = 12.sp,
            color = WarmGray,
        )
        if (refreshMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(refreshMessage, fontFamily = DMSans, fontSize = 12.sp, color = RoseGold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onRefresh,
            enabled = !isRefreshing,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = Champagne),
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Champagne, strokeWidth = 2.dp)
            } else {
                Text("Refresh Catalog", fontFamily = DMSans, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun formatLastUpdate(millis: Long): String {
    if (millis <= 0L) return "Never"
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}
