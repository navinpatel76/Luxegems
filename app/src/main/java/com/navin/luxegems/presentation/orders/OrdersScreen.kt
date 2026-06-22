package com.navin.luxegems.presentation.orders

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.navin.luxegems.ui.theme.PriceColor
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.PriceFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    onBrowseCollections: () -> Unit,
    viewModel: OrdersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TopBarBg)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "My Enquiries",
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Champagne,
                )
            }
        },
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = RoseGold)
                }
            }

            uiState.items.isEmpty() -> {
                OrdersEmptyState(
                    modifier = Modifier.padding(padding),
                    onBrowseCollections = onBrowseCollections,
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = uiState.items,
                        key = { it.enquiry.id },
                    ) { item ->
                        EnquiryHistoryCard(
                            item = item,
                            enquiryIdLabel = viewModel.formatEnquiryId(item.enquiry.id),
                            statusLabel = viewModel.statusLabel(item.enquiry.status),
                            storePhone = uiState.storePhone,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnquiryHistoryCard(
    item: EnquiryHistoryItem,
    enquiryIdLabel: String,
    statusLabel: String,
    storePhone: String,
) {
    val context = LocalContext.current
    val enquiry = item.enquiry

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                AsyncImage(
                    model = item.thumbnailUrl.ifBlank { null },
                    contentDescription = enquiry.productName,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Champagne.copy(alpha = 0.4f)),
                    contentScale = ContentScale.Crop,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = enquiry.productName,
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = CharcoalDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$enquiryIdLabel • ${formatDate(enquiry.createdAt)}",
                        fontFamily = DMSans,
                        fontSize = 12.sp,
                        color = WarmGray,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = statusLabel,
                        fontFamily = DMSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = CharcoalDark,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = PriceFormatter.format(enquiry.productPrice),
                        fontFamily = DMSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = PriceColor,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (storePhone.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$storePhone"))
                        context.startActivity(intent)
                    }
                },
                enabled = storePhone.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepNavy,
                    contentColor = Champagne,
                ),
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Call Now",
                    fontFamily = DMSans,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun OrdersEmptyState(
    modifier: Modifier = Modifier,
    onBrowseCollections: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "No enquiries yet 📋",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DeepNavy,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your enquiry history will appear here",
            fontFamily = DMSans,
            fontSize = 14.sp,
            color = WarmGray,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBrowseCollections,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepNavy,
                contentColor = Champagne,
            ),
        ) {
            Text(
                text = "Browse Collections",
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return formatter.format(Date(timestamp))
}
