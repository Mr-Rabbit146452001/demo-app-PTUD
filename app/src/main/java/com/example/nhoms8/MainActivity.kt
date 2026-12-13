package com.example.nhoms8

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
import com.example.nhoms8.ui.theme.SpendlyTheme
import com.example.nhoms8.viewmodel.SpendTogetherViewModel

class MainActivity : ComponentActivity() {
    /**
     * Khởi tạo Activity chính, bật chế độ hiển thị tràn viền (edge-to-edge)
     * và gắn giao diện Compose [SpendTogetherApp] bên trong [SpendlyTheme].
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        // Khởi tạo vòng đời Activity và bật chế độ hiển thị tràn viền toàn màn hình
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Gắn cây giao diện Compose chính của ứng dụng bọc trong chủ đề SpendlyTheme
        setContent {
            SpendlyTheme {
                SpendTogetherApp()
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
    // Dựng bề mặt nền toàn màn hình và kết nối đồ thị điều hướng SpendlyNavHost với ViewModel chung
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
    // Khởi chạy toàn bộ ứng dụng trong chủ đề SpendlyTheme để xem trước giao diện
    SpendlyTheme {
        SpendTogetherApp()
    }
}
