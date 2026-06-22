package com.navin.luxegems.presentation.storelocator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.navin.luxegems.domain.model.StoreInfo
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.LuxeIntents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreLocatorScreen(
    onBack: () -> Unit,
    viewModel: StoreLocatorViewModel = hiltViewModel(),
) {
    val storeInfo by viewModel.storeInfo.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val info = storeInfo ?: StoreInfo(
        storeName = "LuxeGems",
        tagline = "",
        address = "",
        phoneNumber = "",
        whatsappNumber = "",
        email = "",
        storeHours = "",
        mapLat = 19.0760,
        mapLng = 72.8777,
    )

    val location = LatLng(info.mapLat, info.mapLng)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(location, 15f)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Store Locator",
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
        bottomBar = {
            StoreBottomSheet(
                storeInfo = info,
                onDirections = { LuxeIntents.openDirections(context, info.mapLat, info.mapLng) },
                onCall = { LuxeIntents.dialPhone(context, info.phoneNumber) },
                onWhatsApp = {
                    LuxeIntents.openWhatsApp(
                        context,
                        info.whatsappNumber,
                        "Hi LuxeGems, I'd like to visit your store.",
                    )
                },
            )
        },
    ) { padding ->
        GoogleMap(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            cameraPositionState = cameraPositionState,
        ) {
            Marker(
                state = MarkerState(position = location),
                title = info.storeName,
                snippet = info.address,
            )
        }
    }
}

@Composable
private fun StoreBottomSheet(
    storeInfo: StoreInfo,
    onDirections: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = storeInfo.storeName,
                fontFamily = CormorantGaramond,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = DeepNavy,
            )
            Text(
                text = storeInfo.address,
                fontFamily = DMSans,
                fontSize = 14.sp,
                color = WarmGray,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Store Hours",
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = CharcoalDark,
            )
            Text(
                text = storeInfo.storeHours.ifBlank { "Mon–Sat 10:00 AM – 8:00 PM" },
                fontFamily = DMSans,
                fontSize = 13.sp,
                color = RoseGold,
            )
            Text(
                text = "Sunday: 11:00 AM – 6:00 PM",
                fontFamily = DMSans,
                fontSize = 12.sp,
                color = WarmGray,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onDirections,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = Champagne),
            ) {
                Text("Get Directions", fontFamily = DMSans, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Call Store", fontFamily = DMSans)
                }
                Button(
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = CharcoalDark),
                ) {
                    Text("WhatsApp", fontFamily = DMSans, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
