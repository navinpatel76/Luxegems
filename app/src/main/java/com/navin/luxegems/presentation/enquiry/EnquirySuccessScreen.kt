package com.navin.luxegems.presentation.enquiry

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold

@Composable
fun EnquirySuccessScreen(
    onViewEnquiries: () -> Unit,
    onContinueShopping: () -> Unit,
    viewModel: EnquirySuccessViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadEnquiry()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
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

            else -> {
                Box(modifier = Modifier.padding(padding)) {
                    SuccessStep(
                        uiState = uiState.toEnquiryUiState(),
                        enquiryIdLabel = viewModel.formatEnquiryId(uiState.enquiryId),
                        onViewEnquiries = onViewEnquiries,
                        onContinueShopping = onContinueShopping,
                    )
                }
            }
        }
    }
}
