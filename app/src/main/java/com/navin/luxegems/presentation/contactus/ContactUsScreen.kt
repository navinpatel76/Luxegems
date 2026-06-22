package com.navin.luxegems.presentation.contactus

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.SageGreen
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.LuxeIntents
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(
    onBack: () -> Unit,
    viewModel: ContactUsViewModel = hiltViewModel(),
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
                        "Contact Us",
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(
                text = "Get In Touch",
                fontFamily = CormorantGaramond,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = DeepNavy,
            )
            Spacer(modifier = Modifier.height(16.dp))

            ContactMethodCard("📞", "Call Us", uiState.phoneNumber) {
                LuxeIntents.dialPhone(context, uiState.phoneNumber)
            }
            ContactMethodCard("💬", "WhatsApp", "Chat with our team") {
                LuxeIntents.openWhatsApp(context, uiState.whatsappNumber, "Hi LuxeGems!")
            }
            ContactMethodCard("📧", "Email", uiState.email) {
                LuxeIntents.sendEmail(context, uiState.email)
            }
            ContactMethodCard("📍", "Address", uiState.address) {
                LuxeIntents.openMaps(context, uiState.mapLat, uiState.mapLng, uiState.storeName)
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Store Hours", fontFamily = DMSans, fontWeight = FontWeight.SemiBold, color = DeepNavy)
            Spacer(modifier = Modifier.height(8.dp))
            StoreHoursTable()

            Spacer(modifier = Modifier.height(24.dp))
            Text("General Enquiry", fontFamily = CormorantGaramond, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DeepNavy)
            Spacer(modifier = Modifier.height(12.dp))

            ContactField("Name", uiState.customerName, viewModel::updateName, uiState.fieldErrors["name"])
            Spacer(modifier = Modifier.height(10.dp))
            ContactField("Phone", uiState.customerPhone, viewModel::updatePhone, uiState.fieldErrors["phone"])
            Spacer(modifier = Modifier.height(10.dp))
            ContactField(
                label = "Message",
                value = uiState.message,
                onValueChange = viewModel::updateMessage,
                error = uiState.fieldErrors["message"],
                singleLine = false,
                minLines = 3,
            )

            if (uiState.submitSuccess) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Enquiry submitted! We'll contact you soon.", fontFamily = DMSans, color = SageGreen, fontSize = 13.sp)
            }
            uiState.submitError?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(error, fontFamily = DMSans, color = RoseGold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = viewModel::submitEnquiry,
                enabled = !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = Champagne),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp), color = Champagne, strokeWidth = 2.dp)
                } else {
                    Text("Submit Enquiry", fontFamily = DMSans, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ContactMethodCard(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Column {
                Text(title, fontFamily = DMSans, fontWeight = FontWeight.SemiBold, color = CharcoalDark)
                Text(subtitle, fontFamily = DMSans, fontSize = 13.sp, color = WarmGray)
            }
        }
    }
}

@Composable
private fun StoreHoursTable() {
    val isSunday = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
    HoursRow("Mon – Sat", "10:00 AM – 8:00 PM", highlighted = !isSunday)
    HoursRow("Sunday", "11:00 AM – 6:00 PM", highlighted = isSunday)
}

@Composable
private fun HoursRow(day: String, hours: String, highlighted: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(
                if (highlighted) RoseGold.copy(alpha = 0.12f) else CardBg,
                RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(day, fontFamily = DMSans, fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal, color = CharcoalDark)
        Text(hours, fontFamily = DMSans, color = if (highlighted) RoseGold else WarmGray)
    }
}

@Composable
private fun ContactField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    Column {
        Text(label, fontFamily = DMSans, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = CharcoalDark)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            minLines = minLines,
            isError = error != null,
            supportingText = error?.let { { Text(it, fontFamily = DMSans) } },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoseGold, cursorColor = RoseGold),
            shape = RoundedCornerShape(10.dp),
        )
    }
}
