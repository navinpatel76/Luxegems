package com.navin.luxegems.presentation.enquiry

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.ui.components.LuxeFilledButton
import com.navin.luxegems.ui.components.SparkleLottie
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.LuxeShapes
import com.navin.luxegems.ui.theme.LightGray
import com.navin.luxegems.ui.theme.PriceColor
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.SageGreen
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.PriceFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EnquiryScreen(
    onBack: () -> Unit,
    onViewEnquiries: () -> Unit,
    onContinueShopping: () -> Unit,
    viewModel: EnquiryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            if (uiState.currentStep != EnquiryStep.SUCCESS) {
                EnquiryTopBar(
                    onBack = {
                        if (uiState.currentStep == EnquiryStep.DETAILS) onBack()
                        else viewModel.goToPreviousStep()
                    },
                )
            }
        },
        bottomBar = {
            if (uiState.currentStep != EnquiryStep.SUCCESS && uiState.product != null) {
                EnquiryBottomBar(
                    step = uiState.currentStep,
                    isSubmitting = uiState.isSubmitting,
                    onAction = viewModel::goToNextStep,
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

            uiState.product == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Product not found",
                        fontFamily = CormorantGaramond,
                        fontSize = 20.sp,
                        color = DeepNavy,
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    if (uiState.currentStep != EnquiryStep.SUCCESS) {
                        EnquiryProgressIndicator(currentStep = uiState.currentStep)
                    }

                    when (uiState.currentStep) {
                        EnquiryStep.DETAILS -> DetailsStep(
                            uiState = uiState,
                            onNameChange = viewModel::updateCustomerName,
                            onPhoneChange = viewModel::updateCustomerPhone,
                            onEmailChange = viewModel::updateCustomerEmail,
                            onRequestChange = viewModel::updateSpecialRequest,
                        )
                        EnquiryStep.PREFERENCE -> PreferenceStep(
                            selected = uiState.deliveryPreference,
                            onSelect = viewModel::selectDeliveryPreference,
                        )
                        EnquiryStep.REVIEW -> ReviewStep(
                            uiState = uiState,
                            submitError = uiState.submitError,
                        )
                        EnquiryStep.SUCCESS -> SuccessStep(
                            uiState = uiState,
                            enquiryIdLabel = viewModel.formatEnquiryId(uiState.submittedEnquiryId),
                            onViewEnquiries = onViewEnquiries,
                            onContinueShopping = onContinueShopping,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnquiryTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Champagne,
            )
        }
        Text(
            text = "Enquire Now",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = Champagne,
        )
    }
}

@Composable
private fun EnquiryProgressIndicator(currentStep: EnquiryStep) {
    val steps = listOf(
        EnquiryStep.DETAILS,
        EnquiryStep.PREFERENCE,
        EnquiryStep.REVIEW,
        EnquiryStep.SUCCESS,
    )
    val currentIndex = steps.indexOf(currentStep)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        steps.forEachIndexed { index, step ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(
                            if (index <= currentIndex) RoseGold else LightGray,
                        ),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(72.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (index <= currentIndex) DeepNavy else LightGray.copy(alpha = 0.5f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = step.emoji, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step.label,
                    fontFamily = DMSans,
                    fontSize = 10.sp,
                    color = if (index <= currentIndex) DeepNavy else WarmGray,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DetailsStep(
    uiState: EnquiryUiState,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRequestChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = "Your Details",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DeepNavy,
        )
        Spacer(modifier = Modifier.height(16.dp))

        EnquiryTextField(
            label = "Full Name",
            value = uiState.customerName,
            onValueChange = onNameChange,
            error = uiState.fieldErrors["name"],
        )
        Spacer(modifier = Modifier.height(12.dp))
        EnquiryTextField(
            label = "Phone Number",
            value = uiState.customerPhone,
            onValueChange = onPhoneChange,
            error = uiState.fieldErrors["phone"],
            placeholder = "10-digit mobile number",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
        )
        Spacer(modifier = Modifier.height(12.dp))
        EnquiryTextField(
            label = "Email (optional)",
            value = uiState.customerEmail,
            onValueChange = onEmailChange,
            error = uiState.fieldErrors["email"],
        )
        Spacer(modifier = Modifier.height(12.dp))
        EnquiryTextField(
            label = "Special Request",
            value = uiState.specialRequest,
            onValueChange = onRequestChange,
            placeholder = "Ring size, customization, gift message…",
            singleLine = false,
            minLines = 3,
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PreferenceStep(
    selected: DeliveryPreference,
    onSelect: (DeliveryPreference) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = "Delivery Preference",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DeepNavy,
        )
        Spacer(modifier = Modifier.height(16.dp))

        DeliveryPreference.entries.forEach { option ->
            val isSelected = option == selected
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onSelect(option) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Champagne.copy(alpha = 0.5f) else CardBg,
                ),
                border = if (isSelected) {
                    androidx.compose.foundation.BorderStroke(1.5.dp, RoseGold)
                } else {
                    androidx.compose.foundation.BorderStroke(1.dp, LightGray)
                },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = option.emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.label,
                            fontFamily = DMSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = CharcoalDark,
                        )
                        Text(
                            text = option.description,
                            fontFamily = DMSans,
                            fontSize = 13.sp,
                            color = WarmGray,
                        )
                    }
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelect(option) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = RoseGold,
                            unselectedColor = WarmGray,
                        ),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ReviewStep(
    uiState: EnquiryUiState,
    submitError: String?,
) {
    val product = uiState.product ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = "Review Your Enquiry",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DeepNavy,
        )
        Spacer(modifier = Modifier.height(16.dp))

        ProductSummaryCard(product = product)
        Spacer(modifier = Modifier.height(16.dp))

        ReviewSection(title = "Your Details") {
            ReviewLine("Name", uiState.customerName)
            ReviewLine("Phone", uiState.customerPhone)
            if (uiState.customerEmail.isNotBlank()) {
                ReviewLine("Email", uiState.customerEmail)
            }
            if (uiState.specialRequest.isNotBlank()) {
                ReviewLine("Request", uiState.specialRequest)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ReviewSection(title = "Preference") {
            ReviewLine("Method", "${uiState.deliveryPreference.emoji} ${uiState.deliveryPreference.label}")
            ReviewLine("Note", uiState.deliveryPreference.description)
        }

        if (submitError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = submitError,
                fontFamily = DMSans,
                fontSize = 13.sp,
                color = androidx.compose.ui.graphics.Color(0xFFC0392B),
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SuccessStep(
    uiState: EnquiryUiState,
    enquiryIdLabel: String,
    onViewEnquiries: () -> Unit,
    onContinueShopping: () -> Unit,
) {
    val product = uiState.product
    val dateLabel = uiState.submittedAt?.let { formatDate(it) } ?: formatDate(System.currentTimeMillis())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Box(contentAlignment = Alignment.Center) {
            SparkleLottie(modifier = Modifier.size(120.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Enquiry Submitted! 💍",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = DeepNavy,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Thank you for your interest in LuxeGems. Our team will contact you within 2 hours.",
            fontFamily = DMSans,
            fontSize = 14.sp,
            color = WarmGray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
        )
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ReviewLine("Enquiry ID", enquiryIdLabel)
                ReviewLine("Date", dateLabel)
                ReviewLine("Response time", "Within 2 hours")
            }
        }

        if (product != null) {
            Spacer(modifier = Modifier.height(16.dp))
            ProductSummaryCard(product = product)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onViewEnquiries,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepNavy,
                contentColor = Champagne,
            ),
        ) {
            Text(
                text = "View My Enquiries →",
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
            )
        }
        TextButton(onClick = onContinueShopping) {
            Text(
                text = "Continue Shopping",
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                color = RoseGold,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ProductSummaryCard(product: JewelryProduct) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = product.thumbnailUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Champagne.copy(alpha = 0.4f)),
                contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontFamily = DMSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = CharcoalDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.brand,
                    fontFamily = DMSans,
                    fontSize = 12.sp,
                    color = WarmGray,
                )
                Text(
                    text = PriceFormatter.format(product.price),
                    fontFamily = DMSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PriceColor,
                )
            }
        }
    }
}

@Composable
private fun ReviewSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = DeepNavy,
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun ReviewLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontFamily = DMSans,
            fontSize = 13.sp,
            color = WarmGray,
            modifier = Modifier.weight(0.35f),
        )
        Text(
            text = value,
            fontFamily = DMSans,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = CharcoalDark,
            modifier = Modifier.weight(0.65f),
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun EnquiryTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    Column {
        Text(
            text = label,
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = CharcoalDark,
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                if (placeholder.isNotEmpty()) {
                    Text(placeholder, fontFamily = DMSans, color = WarmGray)
                }
            },
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            isError = error != null,
            supportingText = error?.let {
                {
                    Text(it, fontFamily = DMSans, color = androidx.compose.ui.graphics.Color(0xFFC0392B))
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoseGold,
                cursorColor = RoseGold,
            ),
            shape = RoundedCornerShape(10.dp),
        )
    }
}

@Composable
private fun EnquiryBottomBar(
    step: EnquiryStep,
    isSubmitting: Boolean,
    onAction: () -> Unit,
) {
    val label = when (step) {
        EnquiryStep.DETAILS -> "Continue →"
        EnquiryStep.PREFERENCE -> "Review Enquiry →"
        EnquiryStep.REVIEW -> "Submit Enquiry"
        EnquiryStep.SUCCESS -> return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IvoryWhite)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        LuxeFilledButton(
            text = label,
            onClick = onAction,
            enabled = !isSubmitting,
            loading = isSubmitting,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return formatter.format(Date(timestamp))
}
