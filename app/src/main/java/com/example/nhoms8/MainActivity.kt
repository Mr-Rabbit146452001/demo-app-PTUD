package com.example.nhoms8

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nhoms8.core.navigation.SpendlyNavHost
import com.example.nhoms8.data.bank.MomoReturnBus
import com.example.nhoms8.ui.theme.SpendlyTheme
import com.example.nhoms8.viewmodel.SpendTogetherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleMomoReturnIntent(intent)
        enableEdgeToEdge()
        setContent {
            SpendlyTheme {
                SpendTogetherApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleMomoReturnIntent(intent)
    }

    private fun handleMomoReturnIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme.equals("spendly", ignoreCase = true) &&
            data.host.equals("momo-return", ignoreCase = true)
        ) {
            val orderId = data.getQueryParameter("orderId").orEmpty()
            val resultCode = data.getQueryParameter("resultCode")?.toIntOrNull()
            val transId = data.getQueryParameter("transId").orEmpty()
            if (orderId.isNotBlank()) {
                MomoReturnBus.emit(
                    orderId = orderId,
                    resultCode = resultCode,
                    transId = transId
                )
            }
        }
    }
}

/**
 * Ứng dụng Spendly (SpendTogether) kết nối Navigation Compose 5-tab kính mờ Haze 2.1.0,
 * quản lý đa quỹ Cloud Firestore, chia tiền 3 chế độ và trợ lý FinSprout AI.
 */
@Composable
fun SpendTogetherApp(
    viewModel: SpendTogetherViewModel = viewModel()
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        SpendlyNavHost(spendTogetherViewModel = viewModel)
    }
}

/**
 * Preview toàn bộ luồng hoạt động ứng dụng Spendly trong Android Studio
 */
@Preview(
    name = "Spendly · Luồng ứng dụng chính",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SpendTogetherAppPreview() {
    SpendlyTheme {
        SpendTogetherApp()
    }
}
