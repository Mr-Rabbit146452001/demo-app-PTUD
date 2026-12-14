package com.example.nhoms8

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nhoms8.algorithm.FintechAlgorithm
import com.example.nhoms8.core.designsystem.GlassCard
import com.example.nhoms8.core.designsystem.GradientCard
import com.example.nhoms8.core.designsystem.OrganicBackground
import com.example.nhoms8.core.designsystem.spendlyGlassSurface
import com.example.nhoms8.model.CategoryReportItem
import com.example.nhoms8.model.MemberReportItem
import com.example.nhoms8.ui.theme.Nhoms8Theme
import com.example.nhoms8.ui.theme.SpendlyAmber
import com.example.nhoms8.ui.theme.SpendlyIndigo
import com.example.nhoms8.ui.theme.SpendlyLavender
import com.example.nhoms8.ui.theme.SpendlyMintDeep
import com.example.nhoms8.ui.theme.SpendlyShapeTokens
import com.example.nhoms8.ui.theme.SpendlySky
import com.example.nhoms8.ui.theme.SpendlyTextStyles
import com.example.nhoms8.ui.theme.SpendlyTheme
import com.example.nhoms8.ui.theme.spendlyColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

private val DefaultReportBackAction: () -> Unit = {}

private val LegacyGreenColorMap = mapOf(
    Color(0xFF14382C) to SpendlyLavender,
    Color(0xFF6E9882) to SpendlyMintDeep,
    Color(0xFFDCE8AC) to SpendlySky,
    Color(0xFFD6B98C) to SpendlyAmber
)

/**
 * 14 · Màn hình Báo cáo tài chính (Financial Report / Analytics Screen)
 * Giao diện Spendly Lavender / Organic / Haze 2.1.0 Glassmorphism với:
 * - Top bar gồm nút Back, tiêu đề, bộ chọn tháng và nút Xuất/Chia sẻ báo cáo
 * - Hero GradientCard + 3 thẻ KPI GlassCard (Tổng thu Mint, Tổng chi Coral, Số dư Lavender) + badge so sánh tháng trước
 * - Biểu đồ Donut Canvas bo tròn đầu (chạm để xem chi tiết từng danh mục)
 * - Biểu đồ đường xu hướng theo tháng (Monthly Trend Line Chart)
 * - Biểu đồ cột chi tiêu theo thành viên
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialReportScreen(
    groupTitle: String = "Báo cáo",
    groupSubtitle: String = "Phân tích Quỹ Chi Tiêu Nhóm 08",
    totalIncomeText: String = "10,00 tr",
    totalExpenseText: String = "1,51 tr",
    totalBalanceText: String = "8,49 tr",
    totalSpentFormatted: String = "1.510.000 đ",
    categoryBreakdown: List<CategoryReportItem> = emptyList(),
    memberBreakdown: List<MemberReportItem> = emptyList(),
    highestSpenderNote: String = "Lê Văn Hùng chi nhiều nhất",
    onExportReportClicked: () -> Unit = {},
    onFilterMonthClicked: () -> Unit = {},
    onCompareMonthClicked: () -> Unit = {},
    onNavTabSelected: (BottomNavTab) -> Unit = {},
    monthlyTrendPoints: List<Pair<String, Long>> = emptyList(),
    monthComparisonPercent: Float? = null,
    activeMonthLabel: String = "Tháng 11/2026",
    availableMonths: List<String> = listOf("Tháng 11/2026", "Tháng 10/2026", "Tất cả"),
    onMonthSelected: (String) -> Unit = {},
    onBackClicked: () -> Unit = DefaultReportBackAction,
    showBackButton: Boolean = true,
    showBottomBar: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Lấy bảng màu chủ đề, trạng thái kính mờ Haze, Context và bộ điều phối nút quay lại hệ thống
    // Lấy bộ màu tùy biến Spendly từ MaterialTheme hiện tại
    val colors = MaterialTheme.spendlyColors
    // Khởi tạo trạng thái kính mờ Haze dùng chung cho nền và các thẻ GlassCard
    val hazeState = rememberHazeState()
    // Lấy Android Context để hiển thị Toast, gọi Intent chia sẻ và lưu file PDF
    val context = LocalContext.current
    // Lấy bộ điều phối nút quay lại hệ thống phòng trường hợp không truyền callback riêng
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    // Khởi tạo các trạng thái giao diện: kỳ đang xem, sheet/dialog/banner và mục đang chọn lọc
    // Lưu kỳ/tháng đang xem (giữ nguyên giá trị khi xoay màn hình hoặc tái tạo cấu hình)
    var selectedMonth by rememberSaveable { mutableStateOf(activeMonthLabel) }
    // Cờ điều khiển đóng/mở bảng trượt chọn kỳ báo cáo (ModalBottomSheet)
    var showMonthSheet by remember { mutableStateOf(false) }
    // Cờ điều khiển đóng/mở hộp thoại xem trước để xuất PDF hoặc chia sẻ
    var showExportDialog by remember { mutableStateOf(false) }
    // Cờ điều khiển bật/tắt khung nhận xét so sánh chi tiêu kỳ trước
    var showComparisonInsight by rememberSaveable { mutableStateOf(false) }
    // Lưu chỉ số danh mục đang lọc trên biểu đồ Donut (-1 nghĩa là không lọc, xem toàn bộ)
    var selectedCategoryIndex by rememberSaveable { mutableIntStateOf(-1) }
    // Lưu tab đang chọn trên thanh điều hướng đáy (mặc định là tab Báo cáo)
    var selectedNavTab by rememberSaveable { mutableStateOf(BottomNavTab.REPORTS) }

    // Đồng bộ lại tháng đang chọn mỗi khi tham số activeMonthLabel từ ngoài thay đổi
    LaunchedEffect(activeMonthLabel) {
        // Cập nhật trạng thái nội bộ khớp với kỳ báo cáo mới từ ViewModel/màn hình cha
        selectedMonth = activeMonthLabel
    }

    // Đảm bảo kỳ đang chọn luôn nằm trong danh sách các tháng có thể lựa chọn
    val resolvedMonths = remember(availableMonths, selectedMonth) {
        // Nếu selectedMonth chưa có trong danh sách thì chèn vào vị trí đầu tiên
        if (selectedMonth in availableMonths) availableMonths else listOf(selectedMonth) + availableMonths
    }

    // Tính tổng chi tiêu từ danh mục, hoặc tách số từ chuỗi tổng chi khi chưa có dữ liệu danh mục
    val parsedTotalSpent = remember(categoryBreakdown, totalSpentFormatted) {
        // Cộng dồn số tiền của tất cả hạng mục chi tiêu truyền vào
        val catSum = categoryBreakdown.sumOf { it.amount }
        // Ưu tiên tổng từ danh mục nếu lớn hơn 0, ngược lại trích chữ số từ chuỗi đã định dạng
        if (catSum > 0L) catSum else parseDigitsAmount(totalSpentFormatted)
    }

    // Chuẩn hóa màu xanh cũ sang bảng màu Spendly mới hoặc dùng danh mục mẫu nếu có tổng chi dương
    val resolvedCategories = remember(categoryBreakdown, parsedTotalSpent) {
        when {
            // Khi có dữ liệu danh mục thực tế thì ánh xạ lại màu cũ sang bảng màu Spendly mới
            categoryBreakdown.isNotEmpty() -> {
                categoryBreakdown.map { item ->
                    // Tra cứu màu thay thế trong bảng ánh xạ cũ -> mới; giữ nguyên nếu không khớp
                    val mappedColor = LegacyGreenColorMap[item.color] ?: item.color
                    // Chỉ tạo bản sao đối tượng khi màu sắc thực sự cần chuyển đổi
                    if (mappedColor == item.color) item else item.copy(color = mappedColor)
                }
            }
            // Khi chưa truyền chi tiết danh mục nhưng tổng chi dương thì hiển thị bộ danh mục mẫu
            parsedTotalSpent > 0L -> buildDefaultPreviewCategories()
            // Khi chưa phát sinh chi tiêu thì trả về danh sách rỗng để hiện trạng thái trống
            else -> emptyList()
        }
    }

    // Ưu tiên danh sách thành viên truyền vào, nếu rỗng nhưng có phát sinh chi thì dùng dữ liệu mẫu
    val resolvedMembers = remember(memberBreakdown, parsedTotalSpent) {
        when {
            // Dùng dữ liệu chi tiêu thành viên thật khi đã được truyền vào
            memberBreakdown.isNotEmpty() -> memberBreakdown
            // Hiển thị dữ liệu thành viên mẫu khi có tổng chi dương nhưng chưa có chi tiết thành viên
            parsedTotalSpent > 0L -> buildDefaultPreviewMembers()
            // Trả về danh sách rỗng khi tổng chi bằng 0
            else -> emptyList()
        }
    }

    // Dùng chuỗi điểm xu hướng thật nếu có, ngược lại tạo chuỗi xu hướng 5 kỳ dự phòng
    val resolvedTrendPoints = remember(monthlyTrendPoints, parsedTotalSpent, selectedMonth) {
        if (monthlyTrendPoints.isNotEmpty()) {
            // Giữ nguyên dữ liệu xu hướng nhiều tháng thực tế từ bên gọi
            monthlyTrendPoints
        } else {
            // Tự nội suy 5 kỳ gần nhất kết thúc ở selectedMonth làm dữ liệu dự phòng
            buildSmartFallbackTrend(parsedTotalSpent, selectedMonth)
        }
    }

    // Mặc định chọn mốc cuối cùng trên biểu đồ đường khi bộ dữ liệu xu hướng thay đổi
    var selectedTrendIndex by remember(resolvedTrendPoints) {
        // Lấy chỉ số phần tử cuối (kỳ mới nhất) và đảm bảo không âm khi danh sách rỗng
        mutableIntStateOf((resolvedTrendPoints.size - 1).coerceAtLeast(0))
    }

    // Tính tỷ lệ biến động chi tiêu so với kỳ liền trước nếu bên gọi chưa truyền sẵn
    val effectiveComparisonPercent = remember(monthComparisonPercent, resolvedTrendPoints) {
        when {
            // Ưu tiên dùng phần trăm so sánh được truyền trực tiếp từ ViewModel
            monthComparisonPercent != null -> monthComparisonPercent
            // Nếu có ít nhất 2 kỳ xu hướng thì tự tính tỷ lệ tăng/giảm giữa 2 kỳ cuối
            resolvedTrendPoints.size >= 2 -> {
                // Lấy tổng chi của kỳ liền trước (phần tử kế cuối)
                val prev = resolvedTrendPoints[resolvedTrendPoints.size - 2].second
                // Lấy tổng chi của kỳ hiện tại (phần tử cuối cùng)
                val curr = resolvedTrendPoints.last().second
                // Chỉ chia khi kỳ trước > 0 để tránh lỗi chia cho 0
                if (prev > 0L) {
                    // Công thức tỷ lệ biến động phần trăm: ((hiện tại - trước) / trước) * 100
                    ((curr - prev).toFloat() / prev.toFloat()) * 100f
                } else {
                    null
                }
            }
            // Không đủ 2 kỳ dữ liệu để so sánh
            else -> null
        }
    }

    // Định dạng văn bản nhãn so sánh tháng trước để dùng cho badge, hero card và báo cáo xuất
    val comparisonText = remember(effectiveComparisonPercent) {
        // Chuyển số phần trăm thành chuỗi kèm mũi tên tăng/giảm (hoặc null nếu chưa có)
        formatComparisonBadgeText(effectiveComparisonPercent)
    }

    // Xử lý quay lại: dùng backDispatcher hệ thống nếu không truyền callback onBackClicked tùy chỉnh
    val handleBack: () -> Unit = {
        // Kiểm tra tham chiếu (===) với lambda mặc định để chọn điều hướng hệ thống hay callback riêng
        if (onBackClicked === DefaultReportBackAction) {
            backDispatcher?.onBackPressed()
        } else {
            onBackClicked()
        }
    }

    // Dựng nền hữu cơ kính mờ chứa phần nội dung báo cáo cuộn dọc và thanh điều hướng đáy tùy chọn
    OrganicBackground(
        modifier = modifier.fillMaxSize(),
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // ---------- 1. TOP BAR ----------
                // Thanh tiêu đề với nút quay lại, tên báo cáo, chip chọn tháng và nút xuất báo cáo
                ReportTopBar(
                    title = groupTitle,
                    activeMonth = selectedMonth,
                    showBackButton = showBackButton,
                    hazeState = hazeState,
                    onBackClick = handleBack,
                    onMonthSelectorClick = {
                        // Ghi nhận sự kiện lọc tháng và mở bảng trượt chọn kỳ báo cáo
                        onFilterMonthClicked()
                        showMonthSheet = true
                    },
                    onExportClick = {
                        // Ghi nhận sự kiện xuất báo cáo và mở hộp thoại xem trước
                        onExportReportClicked()
                        showExportDialog = true
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ---------- 2. SUBTITLE + SO SÁNH THÁNG TRƯỚC ----------
                // Hàng phụ đề quỹ và nhãn biến động nhấn được để bật/tắt khung nhận xét chi tiết
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Phụ đề tên quỹ nhóm, tự cắt gọn bằng dấu ba chấm nếu quá dài
                    Text(
                        text = groupSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Nhãn viên thuốc so sánh kỳ trước: nhấn để bật/tắt khung nhận xét chi tiết
                    ComparisonPillBadge(
                        comparisonPercent = effectiveComparisonPercent,
                        label = comparisonText ?: "So sánh kỳ trước",
                        onClick = {
                            // Đảo trạng thái mở/đóng khung nhận xét và báo callback ra ngoài
                            showComparisonInsight = !showComparisonInsight
                            onCompareMonthClicked()
                        }
                    )
                }

                // Khung nhận xét đối chiếu kỳ trước xuất hiện mượt khi người dùng bật xem chi tiết
                AnimatedVisibility(visible = showComparisonInsight) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        // Hiển thị câu phân tích tăng/giảm chi tiêu giữa kỳ hiện tại và kỳ liền trước
                        ComparisonDetailBanner(
                            trendPoints = resolvedTrendPoints,
                            comparisonPercent = effectiveComparisonPercent,
                            activeMonth = selectedMonth,
                            hazeState = hazeState
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ---------- 3. HERO GRADIENT CARD ----------
                // Thẻ nổi bật chuyển sắc hiển thị tổng chi tiêu kỳ chọn, số dư quỹ và ghi chú chi nhiều nhất
                GradientCard(
                    modifier = Modifier.fillMaxWidth(),
                    gradientColors = listOf(colors.primaryLavender, colors.indigo, colors.sky),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    // Hàng đầu hiển thị nhãn kỳ báo cáo bên trái và viên thuốc xu hướng bên phải
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tổng chi tiêu · $selectedMonth",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.88f)
                        )

                        // Viên thuốc bán trong suốt hiển thị chuỗi biến động hoặc nhãn kỳ đang xem
                        Box(
                            modifier = Modifier
                                .clip(SpendlyShapeTokens.Pill)
                                .background(Color.White.copy(alpha = 0.20f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = comparisonText ?: selectedMonth,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Giá trị tổng chi tiêu cỡ lớn nổi bật nhất trên thẻ Hero
                    Text(
                        text = totalSpentFormatted,
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Hàng chân thẻ hiển thị số dư quỹ hiện tại và ghi chú người chi nhiều nhất
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Số dư quỹ: $totalBalanceText",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White.copy(alpha = 0.90f)
                        )
                        Text(
                            text = highestSpenderNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ---------- 4. 3 KPI GLASSCARDS (THU / CHI / SỐ DƯ) ----------
                // Hàng 3 thẻ chỉ số kính mờ tóm tắt Tổng thu, Tổng chi và Số dư hiện tại (đổi màu nếu âm quỹ)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Thẻ KPI 1: Tổng thu quỹ (tông màu xanh Mint)
                    ReportKpiGlassCard(
                        modifier = Modifier.weight(1f),
                        title = "TỔNG THU",
                        amount = totalIncomeText,
                        subtitle = "Nạp quỹ",
                        accentColor = colors.mintDeep,
                        badgeBg = colors.mintContainer,
                        icon = Icons.Rounded.ArrowDownward,
                        hazeState = hazeState
                    )

                    // Thẻ KPI 2: Tổng chi quỹ (tông màu san hô Coral kèm phần trăm tăng/giảm rút gọn)
                    ReportKpiGlassCard(
                        modifier = Modifier.weight(1f),
                        title = "TỔNG CHI",
                        amount = totalExpenseText,
                        subtitle = formatCompactDelta(effectiveComparisonPercent) ?: "Đã chi",
                        accentColor = colors.coralDeep,
                        badgeBg = colors.coralContainer,
                        icon = Icons.Rounded.ArrowUpward,
                        hazeState = hazeState
                    )

                    // Kiểm tra chuỗi số dư có dấu trừ để nhận diện trạng thái âm quỹ và đổi màu cảnh báo
                    val isNegativeBalance = totalBalanceText.trim().startsWith("-")
                    // Thẻ KPI 3: Số dư khả dụng hoặc cảnh báo âm quỹ
                    ReportKpiGlassCard(
                        modifier = Modifier.weight(1f),
                        title = "SỐ DƯ",
                        amount = totalBalanceText,
                        subtitle = if (isNegativeBalance) "Âm quỹ" else "Khả dụng",
                        accentColor = if (isNegativeBalance) colors.coralDeep else colors.deepLavender,
                        badgeBg = if (isNegativeBalance) colors.coralContainer else colors.lavenderContainer,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        hazeState = hazeState
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ---------- 5. DONUT CHART: CHI THEO DANH MỤC ----------
                // Thẻ biểu đồ Donut tương tác cho phép chạm bật/tắt lọc từng danh mục chi tiêu
                CategoryDonutAnalyticsCard(
                    categories = resolvedCategories,
                    totalExpenseText = totalExpenseText,
                    totalSpentFormatted = totalSpentFormatted,
                    selectedIndex = selectedCategoryIndex,
                    hazeState = hazeState,
                    onCategorySelected = { index ->
                        // Nhấn lại đúng danh mục đang chọn sẽ bỏ lọc (-1); ngược lại chọn danh mục mới
                        selectedCategoryIndex = if (selectedCategoryIndex == index) -1 else index
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ---------- 6. MONTHLY TREND LINE CHART ----------
                // Thẻ biểu đồ đường xu hướng chi tiêu nhiều tháng hỗ trợ chọn mốc xem số tiền
                MonthlyTrendLineChartCard(
                    points = resolvedTrendPoints,
                    selectedIndex = selectedTrendIndex,
                    comparisonPercent = effectiveComparisonPercent,
                    hazeState = hazeState,
                    onPointSelected = { index ->
                        // Cập nhật chỉ số mốc tháng đang xem khi người dùng chạm điểm hoặc nhãn tháng
                        selectedTrendIndex = index
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ---------- 7. MEMBER SPENDING BAR CHART ----------
                // Thẻ biểu đồ cột so sánh tổng chi tiêu giữa các thành viên trong nhóm
                MemberSpendingBarChartCard(
                    members = resolvedMembers,
                    highestSpenderNote = highestSpenderNote,
                    hazeState = hazeState
                )

                // Khoảng đệm đáy co giãn tùy thuộc có hiển thị thanh điều hướng dưới hay không
                Spacer(modifier = Modifier.height(if (showBottomBar) 20.dp else 32.dp))
            }

            // Hiển thị thanh điều hướng đáy dạng kính mờ khi màn hình chạy ở chế độ có bottom bar
            if (showBottomBar) {
                ReportLegacyGlassBottomBar(
                    selectedTab = selectedNavTab,
                    hazeState = hazeState,
                    onTabSelected = { tab ->
                        // Cập nhật tab đang chọn và thông báo điều hướng sang màn hình tương ứng
                        selectedNavTab = tab
                        onNavTabSelected(tab)
                    }
                )
            }
        }
    }

    // Bảng trượt chọn kỳ báo cáo (ModalBottomSheet) cho phép chuyển tháng xem thống kê
    if (showMonthSheet) {
        // Mở thẳng sheet ở trạng thái đầy đủ (bỏ qua trạng thái mở một nửa)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            // Đóng sheet khi người dùng kéo xuống hoặc chạm vùng nền mờ bên ngoài
            onDismissRequest = { showMonthSheet = false },
            sheetState = sheetState,
            shape = SpendlyShapeTokens.BottomSheet,
            containerColor = colors.surfaceElevated,
            contentColor = colors.textPrimary,
            dragHandle = {
                // Thanh nắm kéo ở đỉnh sheet theo màu đường phân cách của chủ đề
                BottomSheetDefaults.DragHandle(color = colors.divider)
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tiêu đề và hướng dẫn của bảng chọn kỳ báo cáo
                Text(
                    text = "Chọn kỳ báo cáo",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "Xem số liệu thu chi và biểu đồ theo tháng",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )

                // Liệt kê từng kỳ báo cáo có sẵn dưới dạng thẻ chọn radio
                resolvedMonths.forEach { month ->
                    // Kiểm tra xem kỳ hiện tại trong vòng lặp có đang được chọn không
                    val isSelected = month == selectedMonth
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SpendlyShapeTokens.CardMedium)
                            .background(if (isSelected) colors.lavenderContainer else colors.surface)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) colors.primaryLavender else colors.divider,
                                shape = SpendlyShapeTokens.CardMedium
                            )
                            .clickable(role = Role.RadioButton) {
                                // Cập nhật tháng đã chọn, báo cho màn hình cha tải lại số liệu và đóng sheet
                                selectedMonth = month
                                onMonthSelected(month)
                                showMonthSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tên kỳ báo cáo (in đậm và đổi màu tím nếu đang được chọn)
                        Text(
                            text = month,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) colors.deepLavender else colors.textPrimary
                        )
                        // Hiện biểu tượng dấu tích tròn tím ở bên phải cho mục đang chọn
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(colors.deepLavender),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Đã chọn",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Hộp thoại xem trước báo cáo hỗ trợ xuất file PDF A4 thật hoặc chia sẻ qua Android share sheet
    if (showExportDialog) {
        // Khởi tạo phạm vi coroutine gắn với Composable để thực thi tác vụ xuất PDF bất đồng bộ
        val exportScope = rememberCoroutineScope()
        // Trạng thái đang xử lý xuất PDF nhằm hiển thị vòng xoay tải và chống bấm đúp
        var isExportingPdf by remember { mutableStateOf(false) }

        ExportReportPreviewDialog(
            groupTitle = groupTitle,
            groupSubtitle = groupSubtitle,
            activeMonth = selectedMonth,
            totalIncomeText = totalIncomeText,
            totalExpenseText = totalExpenseText,
            totalBalanceText = totalBalanceText,
            totalSpentFormatted = totalSpentFormatted,
            comparisonText = comparisonText,
            categories = resolvedCategories,
            members = resolvedMembers,
            highestSpenderNote = highestSpenderNote,
            isExportingPdf = isExportingPdf,
            onExportPdfClicked = {
                // Chặn kích hoạt lại nếu tiến trình xuất file PDF hiện tại chưa hoàn tất
                if (isExportingPdf) return@ExportReportPreviewDialog
                // Chạy luồng coroutine trên Main để cập nhật UI trước/sau khi ghi file ở luồng nền
                exportScope.launch {
                    // Bật cờ đang xuất để hiện vòng quay loading và khóa các nút thao tác
                    isExportingPdf = true
                    // Đẩy toàn bộ công việc vẽ PDF và ghi file sang Dispatchers.IO tránh giật lag UI
                    val exportResult = withContext(Dispatchers.IO) {
                        exportFinancialReportToPdf(
                            context = context,
                            groupTitle = groupTitle,
                            groupSubtitle = groupSubtitle,
                            activeMonth = selectedMonth,
                            totalIncomeText = totalIncomeText,
                            totalExpenseText = totalExpenseText,
                            totalBalanceText = totalBalanceText,
                            totalSpentFormatted = totalSpentFormatted,
                            comparisonText = comparisonText,
                            categories = resolvedCategories,
                            members = resolvedMembers,
                            highestSpenderNote = highestSpenderNote
                        )
                    }
                    // Tắt trạng thái đang xuất ngay khi tác vụ I/O hoàn tất (thành công hoặc lỗi)
                    isExportingPdf = false
                    // Xử lý kết quả trả về: hiện Toast đường dẫn rồi mở PDF, hoặc báo lỗi nếu thất bại
                    exportResult.onSuccess { exported ->
                        // Thông báo vị trí lưu file PDF vừa xuất cho người dùng
                        Toast.makeText(
                            context,
                            "Đã xuất PDF: ${exported.displayLocation}",
                            Toast.LENGTH_LONG
                        ).show()
                        // Mở ngay file PDF vừa tạo bằng ứng dụng đọc PDF (hoặc bảng chia sẻ dự phòng)
                        openExportedPdf(context, exported.uri)
                    }.onFailure { err ->
                        // Hiển thị thông báo lỗi cụ thể nếu không tạo hoặc không ghi được file PDF
                        Toast.makeText(
                            context,
                            "Xuất file PDF thất bại: ${err.message ?: "Không xác định"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onShareClicked = { summaryText ->
                // Mở bảng chia sẻ văn bản thuần hệ thống Android với nội dung tóm tắt báo cáo
                shareReportViaAndroidSheet(context, selectedMonth, summaryText)
            },
            // Chỉ cho phép đóng hộp thoại khi không đang trong quá trình ghi file PDF
            onDismiss = { if (!isExportingPdf) showExportDialog = false }
        )
    }
}

/**
 * Hiển thị thanh tiêu đề phía trên của màn hình Báo cáo, gồm nút quay lại (tùy chọn),
 * tiêu đề màn hình, chip kính mờ chọn kỳ báo cáo và nút xuất/chia sẻ báo cáo.
 */
@Composable
private fun ReportTopBar(
    title: String,
    activeMonth: String,
    showBackButton: Boolean,
    hazeState: HazeState,
    onBackClick: () -> Unit,
    onMonthSelectorClick: () -> Unit,
    onExportClick: () -> Unit
) {
    // Lấy bảng màu và bố trí các thành phần trên thanh tiêu đề báo cáo
    val colors = MaterialTheme.spendlyColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Nút tròn kính mờ quay lại màn hình trước khi cờ showBackButton bật
        if (showBackButton) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .spendlyGlassSurface(
                        hazeState = hazeState,
                        shape = CircleShape,
                        tintColor = colors.glassContainer
                    )
                    .clickable(role = Role.Button, onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Tiêu đề chính màn hình báo cáo tự cắt gọn nếu vượt quá chiều rộng
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        // Chip kính mờ dạng viên thuốc hiển thị nhãn tháng rút gọn và mở bộ chọn kỳ
        Row(
            modifier = Modifier
                .height(38.dp)
                .spendlyGlassSurface(
                    hazeState = hazeState,
                    shape = SpendlyShapeTokens.Pill,
                    tintColor = colors.lavenderContainer,
                    borderBrush = Brush.linearGradient(
                        listOf(
                            colors.primaryLavender.copy(alpha = 0.75f),
                            colors.indigo.copy(alpha = 0.45f)
                        )
                    )
                )
                .clickable(role = Role.Button, onClick = onMonthSelectorClick)
                .padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = colors.deepLavender,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = compactMonthChipLabel(activeMonth),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.deepLavender,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Chọn tháng",
                tint = colors.deepLavender,
                modifier = Modifier.size(15.dp)
            )
        }

        // Nút tròn kính mờ mở hộp thoại xem trước để xuất hoặc chia sẻ báo cáo
        Box(
            modifier = Modifier
                .size(42.dp)
                .spendlyGlassSurface(
                    hazeState = hazeState,
                    shape = CircleShape,
                    tintColor = colors.glassContainer
                )
                .clickable(role = Role.Button, onClick = onExportClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.FileDownload,
                contentDescription = "Xuất và chia sẻ báo cáo",
                tint = colors.deepLavender,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Hiển thị nhãn dạng viên thuốc so sánh biến động chi tiêu so với kỳ trước
 * (màu xanh mint khi giảm, cam san hô khi tăng, tím lavender khi ổn định/chưa có dữ liệu)
 * và cho phép nhấn để bật/tắt khung nhận xét chi tiết.
 */
@Composable
private fun ComparisonPillBadge(
    comparisonPercent: Float?,
    label: String,
    onClick: () -> Unit
) {
    // Chọn màu nền và chữ theo chiều biến động: giảm (xanh mint), tăng (san hô), ổn định/trống (tím)
    val colors = MaterialTheme.spendlyColors
    val (bg, fg) = when {
        comparisonPercent == null -> colors.lavenderContainer to colors.deepLavender
        comparisonPercent < 0f -> colors.mintContainer to colors.mintDeep
        comparisonPercent > 0f -> colors.coralContainer to colors.coralDeep
        else -> colors.lavenderContainer to colors.deepLavender
    }

    // Dựng nhãn viên thuốc nhấn được để bật/tắt khung nhận xét chi tiết
    Box(
        modifier = Modifier
            .clip(SpendlyShapeTokens.Pill)
            .background(bg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Hiển thị thẻ kính mờ chứa nhận xét chi tiết về mức tăng hoặc giảm chi tiêu
 * của kỳ đang chọn so với kỳ liền trước (theo số tiền VND hoặc phần trăm).
 */
@Composable
private fun ComparisonDetailBanner(
    trendPoints: List<Pair<String, Long>>,
    comparisonPercent: Float?,
    activeMonth: String,
    hazeState: HazeState
) {
    // Tính mức chênh lệch số tiền giữa kỳ hiện tại với kỳ liền trước để sinh câu nhận xét
    val colors = MaterialTheme.spendlyColors
    val currentVal = trendPoints.lastOrNull()?.second ?: 0L
    val prevVal = trendPoints.getOrNull(trendPoints.size - 2)?.second ?: 0L
    val deltaVal = currentVal - prevVal
    val deltaAmountText = FintechAlgorithm.formatVnd(abs(deltaVal))
    val advice = when {
        comparisonPercent == null -> "Chưa đủ dữ liệu kỳ trước để đối chiếu chi tiết."
        comparisonPercent < 0f && deltaVal < 0L -> "Chi tiêu $activeMonth giảm $deltaAmountText so với kỳ liền trước — quỹ đang kiểm soát tốt."
        comparisonPercent < 0f -> "Chi tiêu $activeMonth giảm ${formatPercent(comparisonPercent)}% so với kỳ liền trước — quỹ đang kiểm soát tốt."
        comparisonPercent > 0f && deltaVal > 0L -> "Chi tiêu $activeMonth tăng $deltaAmountText so với kỳ liền trước — nên theo dõi các khoản lớn."
        comparisonPercent > 0f -> "Chi tiêu $activeMonth tăng ${formatPercent(comparisonPercent)}% so với kỳ liền trước — nên theo dõi các khoản lớn."
        else -> "Mức chi tiêu giữ ổn định tương đương tháng trước."
    }

    // Hiển thị thông điệp nhận xét chi tiêu trong thẻ kính mờ
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        shape = SpendlyShapeTokens.CardMedium,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = advice,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary
        )
    }
}

/**
 * Hiển thị một thẻ chỉ số tài chính (KPI) dạng kính mờ gồm tiêu đề, biểu tượng tròn,
 * số tiền nổi bật theo màu nhấn và dòng phụ chú bên dưới.
 */
@Composable
private fun ReportKpiGlassCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    subtitle: String,
    accentColor: Color,
    badgeBg: Color,
    icon: ImageVector,
    hazeState: HazeState
) {
    // Lấy bảng màu và dựng thẻ KPI kính mờ cho một chỉ số thu/chi/số dư
    val colors = MaterialTheme.spendlyColors

    GlassCard(
        modifier = modifier,
        hazeState = hazeState,
        shape = SpendlyShapeTokens.CardMedium,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    ) {
        // Hàng đầu gồm nhãn chỉ số và biểu tượng tròn theo màu nhấn
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = colors.textMuted,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Giá trị số tiền nổi bật và dòng phụ chú mô tả trạng thái bên dưới
        Text(
            text = amount,
            style = SpendlyTextStyles.moneyMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Hiển thị thẻ phân tích chi tiêu theo danh mục với biểu đồ Donut tương tác,
 * thông tin tổng hợp ở tâm, danh sách chú giải lọc được và trạng thái rỗng khi chưa có dữ liệu.
 */
@Composable
private fun CategoryDonutAnalyticsCard(
    categories: List<CategoryReportItem>,
    totalExpenseText: String,
    totalSpentFormatted: String,
    selectedIndex: Int,
    hazeState: HazeState,
    onCategorySelected: (Int) -> Unit
) {
    // Lọc các danh mục có giá trị dương và chuẩn hóa chỉ số danh mục đang chọn
    // Lấy bảng màu chủ đề Spendly hiện tại
    val colors = MaterialTheme.spendlyColors
    // Giữ lại những danh mục có góc quét hoặc số tiền dương để đưa vào biểu đồ Donut
    val activeCategories = remember(categories) {
        categories.filter { it.sweepAngle > 0f || it.amount > 0L }
    }
    // Bảo vệ chỉ số đang chọn nằm trong biên hợp lệ, nếu vượt phạm vi thì đặt về -1 (xem toàn bộ)
    val safeSelectedIndex = if (selectedIndex in activeCategories.indices) selectedIndex else -1
    // Lấy đối tượng danh mục đang được chọn lọc (hoặc null nếu chưa chọn lát nào)
    val selectedCategory = activeCategories.getOrNull(safeSelectedIndex)

    // Thẻ kính mờ phân tích chi tiêu theo danh mục bằng biểu đồ Donut
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        contentPadding = PaddingValues(18.dp)
    ) {
        // Hàng tiêu đề hiển thị danh mục đang lọc (hoặc gợi ý chạm) cùng viên thuốc tổng tiền
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                // Tiêu đề chính của thẻ biểu đồ tròn
                Text(
                    text = "Chi theo danh mục",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                // Dòng phụ cập nhật động theo danh mục đang chọn hoặc hiển thị gợi ý thao tác
                Text(
                    text = if (selectedCategory != null) {
                        "${selectedCategory.categoryName} · ${formatPercent(selectedCategory.percentage)}%"
                    } else {
                        "Chạm vào biểu đồ hoặc nhãn để lọc"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }

            // Viên thuốc góc phải hiển thị số tiền của danh mục đang chọn hoặc tổng chi toàn kỳ
            Box(
                modifier = Modifier
                    .clip(SpendlyShapeTokens.Pill)
                    .background(colors.lavenderContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = selectedCategory?.amountFormatted ?: totalSpentFormatted,
                    style = SpendlyTextStyles.moneyCaption.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.deepLavender
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Hiển thị vòng tròn trống 0 đ khi chưa có khoản chi; ngược lại hiển thị Donut và bảng chú giải
        if (activeCategories.isEmpty()) {
            // Nhánh trạng thái rỗng khi chưa có danh mục nào phát sinh chi tiêu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Vòng tròn xám rỗng 120dp kèm nhãn "0 đ" ở tâm
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Quy đổi độ dày vành vòng tròn rỗng 20dp sang pixel
                        val strokeW = 20.dp.toPx()
                        // Vẽ cung tròn khép kín 360 độ thụt vào nửa nét để không bị cắt viền
                        drawArc(
                            color = colors.divider,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(strokeW / 2f, strokeW / 2f),
                            size = Size(size.width - strokeW, size.height - strokeW),
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "0 đ",
                        style = SpendlyTextStyles.moneySmall,
                        color = colors.textMuted
                    )
                }

                // Khối mô tả trạng thái chưa có khoản chi bên phải vòng tròn rỗng
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Chưa có khoản chi theo danh mục",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Biểu đồ tròn sẽ tự động cập nhật khi có phát sinh khoản chi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                }
            }
        } else {
            // Bố cục hai phần gồm biểu đồ Donut có nhãn ở tâm bên trái và danh sách chú giải bên phải
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Khung 138dp đặt Canvas Donut ở lớp dưới và chữ tóm tắt ở chính tâm vòng tròn
                Box(
                    modifier = Modifier.size(138.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Biểu đồ Donut Canvas hỗ trợ phóng dày nét và bắt cử chỉ chạm lát cắt
                    InteractiveDonutChartCanvas(
                        modifier = Modifier.fillMaxSize(),
                        categories = activeCategories,
                        selectedIndex = safeSelectedIndex,
                        onSliceTapped = onCategorySelected
                    )

                    // Cụm chữ ở lỗ tròn giữa Donut hiển thị số tiền và tên danh mục đang chọn (hoặc tổng chi)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    ) {
                        // Số tiền ở tâm tự đổi theo màu lát cắt đang chọn để đồng bộ thị giác
                        Text(
                            text = selectedCategory?.amountFormatted ?: totalExpenseText,
                            style = SpendlyTextStyles.moneySmall.copy(
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = selectedCategory?.color ?: colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        // Nhãn tên danh mục đang lọc hoặc chữ "Tổng chi" khi xem toàn bộ
                        Text(
                            text = selectedCategory?.categoryName ?: "Tổng chi",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Cột danh sách chú giải bên phải cho phép nhấn từng dòng để bật/tắt lọc tương ứng
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeCategories.forEachIndexed { index, item ->
                        // Đánh dấu dòng chú giải hiện tại có trùng với danh mục đang chọn không
                        val isSelected = index == safeSelectedIndex
                        // Dựng từng dòng chú giải kèm trạng thái làm mờ (isDimmed) nếu đang chọn danh mục khác
                        DonutLegendRow(
                            color = item.color,
                            label = item.categoryName,
                            percentage = item.percentage,
                            value = item.amountFormatted,
                            isSelected = isSelected,
                            isDimmed = safeSelectedIndex != -1 && !isSelected,
                            onClick = { onCategorySelected(index) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Vẽ biểu đồ Donut bo tròn đầu bằng Canvas có hiệu ứng mở rộng nét khi chọn lát cắt
 * và xử lý cử chỉ chạm theo tọa độ cực để gọi [onSliceTapped].
 */
@Composable
private fun InteractiveDonutChartCanvas(
    modifier: Modifier = Modifier,
    categories: List<CategoryReportItem>,
    selectedIndex: Int,
    onSliceTapped: (Int) -> Unit
) {
    // Chuẩn hóa góc bắt đầu từ đỉnh 12 giờ (-90 độ) và góc quét tương ứng từng danh mục
    // Chừa khe hở 7 độ giữa các lát khi có từ 2 danh mục trở lên; bằng 0 độ nếu chỉ có 1 vòng tròn khép kín
    val gapDegrees = if (categories.size > 1) 7f else 0f
    // Tính tổng góc quét thô của toàn bộ danh mục (ép tối thiểu 1f để tránh lỗi chia cho 0 khi chuẩn hóa)
    val totalRawSweep = categories.sumOf { it.sweepAngle.toDouble() }.toFloat().coerceAtLeast(1f)
    // Ghi nhớ danh sách cặp (góc bắt đầu, góc quét chuẩn hóa) để dùng chung cho cả vẽ và bắt chạm
    val sliceAngles = remember(categories) {
        // Khởi tạo con trỏ góc tại -90 độ (vị trí 12 giờ trên vòng tròn Canvas)
        var cursor = -90f
        categories.map { item ->
            // Quy đổi góc quét thô theo tỷ lệ để tổng tất cả các lát cắt luôn đúng 360 độ
            val normalizedSweep = (item.sweepAngle / totalRawSweep) * 360f
            // Lưu mốc góc bắt đầu của lát cắt hiện tại
            val start = cursor
            // Tịnh tiến con trỏ góc sang điểm bắt đầu của lát cắt kế tiếp
            cursor += normalizedSweep
            // Trả về cặp (góc bắt đầu, góc quét) của lát cắt
            start to normalizedSweep
        }
    }

    // Tạo hiệu ứng mở rộng độ dày nét mượt mà cho lát cắt đang được chọn
    // Nội suy độ dày nét từng lát (25dp khi đang chọn, 19dp khi bình thường) trong 220ms
    val animatedStrokes = categories.indices.map { idx ->
        animateFloatAsState(
            targetValue = if (idx == selectedIndex) 25f else 19f,
            animationSpec = tween(durationMillis = 220),
            label = "donut_stroke_$idx"
        ).value
    }

    // Gắn nhận diện cử chỉ chạm theo bán kính và góc cực để xác định lát cắt người dùng bấm
    Canvas(
        modifier = modifier.pointerInput(categories, sliceAngles) {
            detectTapGestures { offset ->
                // Tính tọa độ tâm (center) của khung vẽ Canvas
                val center = Offset(size.width / 2f, size.height / 2f)
                // Tính hiệu tọa độ theo trục X từ tâm tới điểm người dùng chạm
                val dx = offset.x - center.x
                // Tính hiệu tọa độ theo trục Y từ tâm tới điểm người dùng chạm
                val dy = offset.y - center.y
                // Xác định bán kính tối đa của vòng tròn nội tiếp khung Canvas
                val radius = minOf(size.width, size.height) / 2f
                // Tính khoảng cách Euclid sqrt(dx² + dy²) từ tâm vòng tròn tới điểm chạm
                val dist = hypot(dx, dy)
                // Chỉ xử lý chạm nằm trong vùng vành Donut (từ 35% tới 105% bán kính, bỏ qua lỗ tâm)
                if (dist in (radius * 0.35f)..(radius * 1.05f)) {
                    // Tính góc cực bằng atan2(dy, dx) rồi đổi từ radian sang độ trong khoảng [-180°, 180°]
                    var angle = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
                    // Dịch các góc thuộc góc phần tư trên-trái [-180°, -90°) cộng 360° về miền [-90°, 270°) khớp sliceAngles
                    if (angle < -90f) angle += 360f
                    // Tìm chỉ số lát cắt đầu tiên có dải góc [start, start + sweep] bao trùm góc chạm
                    val hitIndex = sliceAngles.indexOfFirst { (start, sweep) ->
                        angle >= start && angle <= start + sweep
                    }
                    // Gọi callback chọn danh mục nếu xác định được lát cắt bị chạm hợp lệ
                    if (hitIndex >= 0) {
                        onSliceTapped(hitIndex)
                    }
                }
            }
        }
    ) {
        // Tính khung vẽ nội tiếp để tránh cắt viền khi nét phóng to; vẽ tròn 360 độ nếu chỉ có 1 danh mục
        // Quy đổi độ dày nét mặc định 19dp sang pixel làm giá trị dự phòng
        val baseStrokePx = 19.dp.toPx()
        // Thụt lề vào trong bằng nửa độ dày nét lớn nhất (26dp) để nét bo tròn phóng to không bị cắt viền
        val inset = 26.dp.toPx() / 2f
        // Kích thước hình vuông nội tiếp cung tròn sau khi trừ phần lề hai bên
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        // Tọa độ góc trên-trái của khung nội tiếp dùng vẽ cung tròn
        val arcOffset = Offset(inset, inset)

        // Xử lý nhanh khi chỉ có duy nhất 1 danh mục: vẽ nguyên vòng tròn khép kín 360 độ
        if (categories.size == 1) {
            val item = categories.first()
            // Lấy độ dày nét đang hoạt ảnh (đổi sang pixel), fallback về baseStrokePx
            val strokePx = animatedStrokes.firstOrNull()?.dp?.toPx() ?: baseStrokePx
            // Vẽ cung tròn 360° bắt đầu từ đỉnh 12 giờ (-90f), không nối về tâm (useCenter = false)
            drawArc(
                color = item.color,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcOffset,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            return@Canvas
        }

        // Vẽ lần lượt các lát cắt bo tròn đầu có khoảng hở và làm mờ những lát không được chọn
        sliceAngles.forEachIndexed { index, (startAngle, rawSweep) ->
            // Lấy thông tin danh mục tương ứng với lát cắt tại vị trí index
            val item = categories[index]
            // Kiểm tra lát hiện tại có cần làm mờ hay không (khi người dùng đang chọn một lát khác)
            val isDimmed = selectedIndex != -1 && selectedIndex != index
            // Giảm độ mờ xuống 32% cho lát không chọn để làm nổi bật lát đang lọc (100%)
            val effectiveAlpha = if (isDimmed) 0.32f else 1f
            // Lấy độ dày nét đang hoạt ảnh của lát hiện tại và chuyển từ dp sang pixel
            val strokePx = animatedStrokes.getOrElse(index) { 19f }.dp.toPx()
            // Trừ khoảng hở gapDegrees khỏi góc quét gốc nhưng giữ tối thiểu 3 độ để lát nhỏ vẫn hiện rõ
            val adjustedSweep = (rawSweep - gapDegrees).coerceAtLeast(3f)
            // Dịch góc bắt đầu tiến thêm nửa khoảng hở để chia đều khe trống ở cả hai đầu lát
            val adjustedStart = startAngle + gapDegrees / 2f

            // Vẽ cung tròn của lát cắt với màu đã áp alpha, góc hiệu chỉnh và hai đầu nét bo tròn
            drawArc(
                color = item.color.copy(alpha = effectiveAlpha),
                startAngle = adjustedStart,
                sweepAngle = adjustedSweep,
                useCenter = false,
                topLeft = arcOffset,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Hiển thị một dòng chú giải danh mục bên cạnh biểu đồ Donut gồm chấm màu, tên danh mục,
 * tỷ lệ phần trăm, số tiền và trạng thái nổi bật hoặc làm mờ khi người dùng chọn lọc.
 */
@Composable
private fun DonutLegendRow(
    color: Color,
    label: String,
    percentage: Float,
    value: String,
    isSelected: Boolean,
    isDimmed: Boolean,
    onClick: () -> Unit
) {
    // Áp dụng độ mờ khi danh mục khác đang được chọn và dựng hàng chú giải bấm lọc được
    val colors = MaterialTheme.spendlyColors
    val alpha = if (isDimmed) 0.45f else 1f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SpendlyShapeTokens.CardSmall)
            .background(if (isSelected) colors.lavenderContainer.copy(alpha = 0.72f) else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cụm trái gồm chấm màu danh mục và tên danh mục; cụm phải hiển thị phần trăm và số tiền
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = alpha))
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = colors.textPrimary.copy(alpha = alpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = "${formatPercent(percentage)}%",
            style = SpendlyTextStyles.moneyCaption.copy(fontSize = 11.sp),
            color = colors.textMuted.copy(alpha = alpha)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = value,
            style = SpendlyTextStyles.moneyCaption.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary.copy(alpha = alpha),
            maxLines = 1
        )
    }
}

/**
 * Hiển thị thẻ biểu đồ đường xu hướng chi tiêu theo tháng vẽ đường cong mượt kèm vùng chuyển sắc
 * trên Canvas, hỗ trợ chạm điểm hoặc nhấn mốc tháng bên dưới để xem chi tiết từng kỳ.
 */
@Composable
private fun MonthlyTrendLineChartCard(
    points: List<Pair<String, Long>>,
    selectedIndex: Int,
    comparisonPercent: Float?,
    hazeState: HazeState,
    onPointSelected: (Int) -> Unit
) {
    // Kiểm tra có giá trị phát sinh dương hay không và giới hạn chỉ số mốc đang chọn trong vùng hợp lệ
    // Lấy bảng màu chủ đề Spendly
    val colors = MaterialTheme.spendlyColors
    // Xác định xem có ít nhất một kỳ phát sinh số tiền chi tiêu lớn hơn 0 hay không
    val hasValues = points.any { it.second > 0L }
    // Kẹp chỉ số mốc đang chọn vào phạm vi chỉ số hợp lệ [0, size - 1]
    val safeIndex = selectedIndex.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    // Lấy dữ liệu cặp (nhãn kỳ, số tiền) tương ứng với mốc đang được chọn
    val activePoint = points.getOrNull(safeIndex)

    // Thẻ kính mờ chứa biểu đồ đường xu hướng chi tiêu theo từng kỳ
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        contentPadding = PaddingValues(18.dp)
    ) {
        // Hàng tiêu đề gồm biểu tượng đường xu hướng và viên thuốc số tiền của mốc đang chọn
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.lavenderContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                        contentDescription = null,
                        tint = colors.deepLavender,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "Xu hướng theo tháng",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (hasValues) {
                            "${points.size} kỳ gần nhất · Chạm điểm để xem"
                        } else {
                            "Chưa có dữ liệu chi tiêu nhiều tháng"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }

            // Viên thuốc hiển thị chi tiết nhãn tháng và số tiền rút gọn của điểm đang được chọn
            if (activePoint != null) {
                Box(
                    modifier = Modifier
                        .clip(SpendlyShapeTokens.Pill)
                        .background(colors.lavenderContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${activePoint.first}: ${FintechAlgorithm.formatShortVnd(activePoint.second)}",
                        style = SpendlyTextStyles.moneyCaption.copy(fontWeight = FontWeight.Bold),
                        color = colors.deepLavender
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hiển thị trạng thái rỗng nếu có ít hơn 2 mốc hoặc toàn bộ giá trị bằng 0
        if (points.size < 2 || !hasValues) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(SpendlyShapeTokens.CardMedium)
                    .background(colors.surfaceElevated.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Chưa đủ phát sinh chi tiêu để vẽ đường xu hướng.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            // Tính mốc lớn nhất để tỷ lệ hóa trục tung và chuẩn bị bảng màu gradient cho đồ thị
            // Lấy giá trị chi tiêu lớn nhất làm trần trục Y (ép tối thiểu 1L tránh lỗi chia cho 0)
            val maxAmount = points.maxOf { it.second }.coerceAtLeast(1L)
            // Màu kẻ lưới tham chiếu ngang làm mờ 55% để không lấn át đường chính
            val dividerColor = colors.divider.copy(alpha = 0.55f)
            // Bộ 3 màu chuyển sắc ngang cho đường xu hướng (Tím Lavender -> Chàm Indigo -> Xanh Sky)
            val lineStart = colors.primaryLavender
            val lineMid = colors.indigo
            val lineEnd = colors.sky
            // Màu viền nền trung gian tách chấm mốc dữ liệu ra khỏi đường cong
            val nodeRing = colors.surface

            // Canvas vẽ đường cong xu hướng mượt, vùng phủ gradient và nhận diện chạm chọn điểm gần nhất
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .pointerInput(points) {
                        detectTapGestures { tapOffset ->
                            // Đổi khoảng đệm ngang 14dp sang pixel (trùng khớp với lề vẽ đồ thị)
                            val horizontalPad = 14.dp.toPx()
                            // Tính chiều rộng vùng đồ thị thực tế giữa điểm đầu và điểm cuối (tối thiểu 1px)
                            val usableW = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
                            // Khoảng cách ngang đều nhau giữa hai mốc tháng liền kề
                            val step = usableW / (points.size - 1).coerceAtLeast(1)
                            // Quy đổi hoành độ chạm tapOffset.x sang chỉ số mốc gần nhất rồi kẹp trong [0, lastIndex]
                            val tappedIdx = ((tapOffset.x - horizontalPad) / step)
                                .roundToInt()
                                .coerceIn(0, points.lastIndex)
                            // Kích hoạt callback cập nhật điểm đang chọn trên biểu đồ
                            onPointSelected(tappedIdx)
                        }
                    }
            ) {
                // Khoảng đệm trái/phải 14dp cho đường đồ thị và điểm mốc hai đầu
                val horizontalPad = 14.dp.toPx()
                // Khoảng đệm trên 14dp để vòng hào quang của điểm cao nhất không bị cắt mép
                val topPad = 14.dp.toPx()
                // Khoảng đệm dưới 12dp chừa khoảng trống cho chấm mốc có giá trị bằng 0
                val bottomPad = 12.dp.toPx()
                // Chiều rộng khả dụng để dàn đều các mốc theo trục hoành X
                val chartW = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
                // Chiều cao khả dụng để ánh xạ giá trị tiền tệ theo trục tung Y
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                // Horizontal reference gridlines
                // Vẽ 3 đường lưới tham chiếu ngang (đỉnh, giữa và đáy đồ thị)
                for (i in 0..2) {
                    // Tính tung độ Y ứng với 3 mức: i=0 (đỉnh 100%), i=1 (giữa 50%), i=2 (đáy 0%)
                    val y = topPad + (chartH * i / 2f)
                    // Kẻ đường lưới ngang mảnh 1dp trải dài suốt bề rộng vùng đồ thị
                    drawLine(
                        color = dividerColor,
                        start = Offset(horizontalPad, y),
                        end = Offset(size.width - horizontalPad, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Quy đổi danh sách số tiền từng tháng sang tọa độ điểm (x, y) trên Canvas
                val coords = points.mapIndexed { index, (_, value) ->
                    // Tính hoành độ X phân bố đều từ horizontalPad tới horizontalPad + chartW
                    val x = horizontalPad + (chartW * index / (points.size - 1).coerceAtLeast(1))
                    // Chuẩn hóa giá trị số tiền về tỷ lệ [0, 1] so với mốc lớn nhất maxAmount
                    val ratio = (value.toFloat() / maxAmount.toFloat()).coerceIn(0f, 1f)
                    // Đảo trục tung (Y=0 ở trên cùng) sao cho tỷ lệ càng cao thì điểm càng gần topPad
                    val y = topPad + chartH * (1f - ratio)
                    // Trả về tọa độ điểm trên Canvas
                    Offset(x, y)
                }

                // Tạo đường cong cubic Bezier nối mượt các điểm và vùng khép kín bên dưới để tô gradient
                val linePath = Path().apply {
                    // Đặt bút tại tọa độ điểm dữ liệu đầu tiên
                    moveTo(coords.first().x, coords.first().y)
                    // Duyệt qua từng cặp điểm liên tiếp để nối bằng đoạn cong cubic Bezier mượt
                    for (i in 0 until coords.lastIndex) {
                        // Điểm xuất phát của đoạn cong hiện tại
                        val p0 = coords[i]
                        // Điểm đích của đoạn cong hiện tại
                        val p1 = coords[i + 1]
                        // Tính trung điểm theo trục X làm hoành độ cho 2 điểm điều khiển Bezier
                        val midX = (p0.x + p1.x) / 2f
                        // Vẽ đường cong Bezier bậc 3 với tiếp tuyến nằm ngang ở hai đầu tạo dáng sóng êm
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }

                // Dựng vùng khép kín bên dưới đường cong để tô màu chuyển sắc mờ dần về đáy
                val areaPath = Path().apply {
                    // Sao chép biên trên từ toàn bộ đường cong xu hướng linePath
                    addPath(linePath)
                    // Kéo thẳng từ điểm cuối cùng xuống góc dưới-phải trên đường đáy đồ thị
                    lineTo(coords.last().x, topPad + chartH)
                    // Kéo ngang sang góc dưới-trái trên đường đáy đồ thị
                    lineTo(coords.first().x, topPad + chartH)
                    // Khép kín đường bao về lại điểm đầu tiên
                    close()
                }

                // Tô vùng dưới đường cong bằng gradient dọc mờ dần (34% Lavender -> 12% Sky -> trong suốt)
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineStart.copy(alpha = 0.34f),
                            lineEnd.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )

                // Vẽ đường cong xu hướng chính bằng gradient ngang 3 màu với nét dày 3dp bo tròn đầu và khớp nối
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(lineStart, lineMid, lineEnd)),
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Vẽ chấm tròn tại từng mốc tháng kèm vòng hào quang cho điểm đang chọn
                coords.forEachIndexed { index, pt ->
                    // Xác định điểm mốc hiện tại có đang được người dùng chọn xem không
                    val isFocused = index == safeIndex
                    // Nếu đang chọn, vẽ lớp hào quang (halo) mờ 22% bán kính 10dp bao quanh điểm
                    if (isFocused) {
                        drawCircle(
                            color = lineStart.copy(alpha = 0.22f),
                            radius = 10.dp.toPx(),
                            center = pt
                        )
                    }
                    // Vẽ lớp viền nền trung gian (6dp khi chọn, 4.5dp khi thường) để tách chấm khỏi nét vẽ
                    drawCircle(
                        color = nodeRing,
                        radius = if (isFocused) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = pt
                    )
                    // Vẽ lõi chấm màu nhấn ở tâm (3.8dp màu chàm khi chọn, 2.8dp màu tím khi thường)
                    drawCircle(
                        color = if (isFocused) lineMid else lineStart,
                        radius = if (isFocused) 3.8.dp.toPx() else 2.8.dp.toPx(),
                        center = pt
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hàng nhãn các mốc tháng bên dưới cho phép nhấn trực tiếp để chuyển điểm đang xem
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEachIndexed { index, (label, amount) ->
                    // Kiểm tra mốc tháng hiện tại có trùng với safeIndex đang chọn hay không
                    val isSelected = index == safeIndex
                    // Khối cột chứa tên tháng và số tiền ngắn gọn, tô nền tím nhạt khi đang được chọn
                    Column(
                        modifier = Modifier
                            .clip(SpendlyShapeTokens.CardSmall)
                            .background(if (isSelected) colors.lavenderContainer else Color.Transparent)
                            .clickable(role = Role.Button) { onPointSelected(index) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) colors.deepLavender else colors.textMuted
                        )
                        Text(
                            text = FintechAlgorithm.formatShortVnd(amount),
                            style = SpendlyTextStyles.moneyCaption.copy(fontSize = 10.sp),
                            color = if (isSelected) colors.deepLavender else colors.textMuted
                        )
                    }
                }
            }

            // Hiển thị dòng tóm tắt phần trăm biến động so với tháng trước khi có số liệu
            if (comparisonPercent != null) {
                Spacer(modifier = Modifier.height(10.dp))
                // Xác định xu hướng giảm (tốt -> xanh Mint) hay tăng (cảnh báo -> san hô Coral)
                val isDown = comparisonPercent < 0f
                Text(
                    text = formatComparisonBadgeText(comparisonPercent).orEmpty(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isDown) colors.mintDeep else if (comparisonPercent > 0f) colors.coralDeep else colors.deepLavender
                )
            }
        }
    }
}

/**
 * Hiển thị thẻ biểu đồ cột chi tiêu theo từng thành viên kèm huy hiệu người chi nhiều nhất,
 * tự động hỗ trợ cuộn ngang khi có nhiều hơn 5 thành viên.
 */
@Composable
private fun MemberSpendingBarChartCard(
    members: List<MemberReportItem>,
    highestSpenderNote: String,
    hazeState: HazeState
) {
    // Lấy bảng màu và dựng thẻ kính mờ hiển thị biểu đồ cột chi tiêu theo thành viên
    val colors = MaterialTheme.spendlyColors

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        contentPadding = PaddingValues(18.dp)
    ) {
        // Hàng tiêu đề kèm huy hiệu cúp ghi chú người chi tiêu cao nhất
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chi theo thành viên",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .clip(SpendlyShapeTokens.Pill)
                    .background(colors.mintContainer)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = colors.mintDeep,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = highestSpenderNote,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.mintDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Hiển thị thông báo khi danh sách rỗng; ngược lại dựng các cột chi tiêu (cuộn ngang nếu > 5 người)
        if (members.isEmpty()) {
            Text(
                text = "Chưa có dữ liệu chi tiêu theo thành viên.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted
            )
        } else {
            // Tìm số tiền chi tiêu lớn nhất trong danh sách để xác định người chi cao nhất
            val maxAmount = members.maxOf { it.amount }
            // Tự động gắn cuộn ngang khi có nhiều hơn 5 thành viên để các cột không bị bóp hẹp
            val barScrollModifier = if (members.size > 5) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

            // Hàng chứa các cột chi tiêu căn sát đáy (khoảng cách cố định 18dp khi cuộn, giãn đều khi <= 5 người)
            Row(
                modifier = barScrollModifier.height(142.dp),
                horizontalArrangement = if (members.size > 5) {
                    Arrangement.spacedBy(18.dp)
                } else {
                    Arrangement.SpaceAround
                },
                verticalAlignment = Alignment.Bottom
            ) {
                // Tô gradient tím cho người chi nhiều nhất và gradient xanh mint-sky cho các thành viên còn lại
                members.forEachIndexed { index, item ->
                    // Xác định thành viên dẫn đầu chi tiêu (đạt maxAmount > 0, hoặc người đầu tiên khi tất cả bằng 0)
                    val isTopSpender = (maxAmount > 0L && item.amount == maxAmount) ||
                        (maxAmount == 0L && index == 0)
                    // Chọn dải màu dọc nổi bật (tím Lavender -> Indigo) cho người chi cao nhất có số tiền > 0
                    val barBrush = if (isTopSpender && item.amount > 0L) {
                        Brush.verticalGradient(listOf(colors.primaryLavender, colors.indigo))
                    } else {
                        // Thành viên còn lại dùng dải màu dịu (xanh Mint -> xanh Sky mờ 85%)
                        Brush.verticalGradient(listOf(colors.mint, colors.sky.copy(alpha = 0.85f)))
                    }

                    // Vẽ từng cột thành viên kèm tỷ lệ chiều cao, trạng thái nổi bật và cọ màu tương ứng
                    MemberBarColumn(
                        name = item.shortName,
                        amountLabel = item.amountFormatted,
                        heightRatio = item.heightRatio,
                        isHighlighted = isTopSpender && item.amount > 0L,
                        barBrush = barBrush
                    )
                }
            }
        }
    }
}

/**
 * Hiển thị một cột chi tiêu đơn lẻ của thành viên có hiệu ứng chuyển động chiều cao,
 * kèm nhãn số tiền phía trên, thanh cột chuyển sắc và tên viết tắt phía dưới.
 */
@Composable
private fun MemberBarColumn(
    name: String,
    amountLabel: String,
    heightRatio: Float,
    isHighlighted: Boolean,
    barBrush: Brush
) {
    // Tạo hoạt ảnh chuyển đổi chiều cao cột mượt mà trong giới hạn 8% đến 100%
    // Lấy bảng màu chủ đề Spendly
    val colors = MaterialTheme.spendlyColors
    // Nội suy tỷ lệ chiều cao cột trong 360ms, kẹp tối thiểu 8% để cột 0 đ vẫn hiện phần chân thanh
    val animatedRatio by animateFloatAsState(
        targetValue = heightRatio.coerceIn(0.08f, 1.0f),
        animationSpec = tween(durationMillis = 360),
        label = "member_bar_$name"
    )
    // Chiều cao tối đa tương ứng mức 100% của một cột chi tiêu
    val maxBarHeight = 88.dp

    // Sắp xếp dọc gồm nhãn số tiền trên đỉnh, thanh cột bo góc chuyển sắc và tên viết tắt bên dưới
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        // Nhãn số tiền đặt phía trên cột, tô màu tím đậm nếu thuộc thành viên chi cao nhất
        Text(
            text = amountLabel,
            style = SpendlyTextStyles.moneyCaption.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (isHighlighted) colors.deepLavender else colors.textPrimary,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Thanh cột rộng 30dp có chiều cao biến thiên theo animatedRatio, bo góc đỉnh 10dp và chân 6dp
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(maxBarHeight * animatedRatio)
                .clip(
                    RoundedCornerShape(
                        topStart = 10.dp,
                        topEnd = 10.dp,
                        bottomStart = 6.dp,
                        bottomEnd = 6.dp
                    )
                )
                .background(brush = barBrush)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tên rút gọn của thành viên ở chân cột, in đậm và nổi màu tím khi được nhấn mạnh
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isHighlighted) colors.deepLavender else colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Hiển thị hộp thoại xem trước báo cáo tài chính (tổng thu/chi/số dư, xu hướng, phân bổ danh mục
 * và chi tiêu theo thành viên) cùng hai nút Xuất file PDF và Chia sẻ.
 */
@Composable
private fun ExportReportPreviewDialog(
    groupTitle: String,
    groupSubtitle: String,
    activeMonth: String,
    totalIncomeText: String,
    totalExpenseText: String,
    totalBalanceText: String,
    totalSpentFormatted: String,
    comparisonText: String?,
    categories: List<CategoryReportItem>,
    members: List<MemberReportItem>,
    highestSpenderNote: String,
    isExportingPdf: Boolean,
    onExportPdfClicked: () -> Unit,
    onShareClicked: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // Lấy bảng màu và ghi nhớ chuỗi báo cáo văn bản thuần để dùng khi chia sẻ
    // Lấy bảng màu chủ đề Spendly hiện tại
    val colors = MaterialTheme.spendlyColors

    // Tạo sẵn chuỗi văn bản thuần tổng hợp báo cáo, chỉ tính lại khi có dữ liệu đầu vào thay đổi
    val summaryText = remember(
        groupTitle,
        groupSubtitle,
        activeMonth,
        totalIncomeText,
        totalExpenseText,
        totalBalanceText,
        totalSpentFormatted,
        comparisonText,
        categories,
        members,
        highestSpenderNote
    ) {
        buildReportSummaryPlainText(
            groupTitle = groupTitle,
            groupSubtitle = groupSubtitle,
            activeMonth = activeMonth,
            totalIncomeText = totalIncomeText,
            totalExpenseText = totalExpenseText,
            totalBalanceText = totalBalanceText,
            totalSpentFormatted = totalSpentFormatted,
            comparisonText = comparisonText,
            categories = categories,
            members = members,
            highestSpenderNote = highestSpenderNote
        )
    }

    // Hộp thoại xem trước báo cáo chi tiết cùng hai nút Xuất file PDF và Chia sẻ
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textPrimary,
        title = {
            // Tiêu đề hộp thoại kèm tên quỹ và kỳ báo cáo đang xem
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Xuất báo cáo tài chính",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "$groupSubtitle · $activeMonth",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
        },
        text = {
            // Nội dung hộp thoại hỗ trợ cuộn dọc khi danh sách danh mục/thành viên dài
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Khối tóm tắt chỉ số thu/chi/số dư, phân bổ danh mục và chi tiêu từng thành viên
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(SpendlyShapeTokens.CardMedium)
                        .background(colors.surface)
                        .border(1.dp, colors.divider, SpendlyShapeTokens.CardMedium)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Ba chỉ số tài chính tổng quan kèm dòng xu hướng nếu có dữ liệu so sánh
                    SummaryMetricRow("Tổng thu", totalIncomeText, colors.mintDeep)
                    SummaryMetricRow("Tổng chi", "$totalSpentFormatted ($totalExpenseText)", colors.coralDeep)
                    SummaryMetricRow("Số dư quỹ", totalBalanceText, colors.deepLavender)
                    if (!comparisonText.isNullOrBlank()) {
                        SummaryMetricRow("Xu hướng", comparisonText, colors.textMuted)
                    }

                    // Khối phân bổ theo từng danh mục có phát sinh chi tiêu dương
                    if (categories.isNotEmpty()) {
                        HorizontalDivider(color = colors.divider.copy(alpha = 0.65f))
                        Text(
                            text = "Phân bổ danh mục",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary
                        )
                        categories.filter { it.amount > 0L || it.percentage > 0f }.forEach { cat ->
                            SummaryMetricRow(
                                label = cat.categoryName,
                                value = "${cat.amountFormatted} (${formatPercent(cat.percentage)}%)",
                                valueColor = colors.textPrimary
                            )
                        }
                    }

                    // Khối chi tiêu từng thành viên kèm dòng ghi chú người chi nhiều nhất
                    if (members.isNotEmpty()) {
                        HorizontalDivider(color = colors.divider.copy(alpha = 0.65f))
                        Text(
                            text = "Chi theo thành viên",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary
                        )
                        members.forEach { member ->
                            SummaryMetricRow(
                                label = member.memberName,
                                value = member.amountFormatted,
                                valueColor = colors.textPrimary
                            )
                        }
                        Text(
                            text = highestSpenderNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mintDeep
                        )
                    }
                }

                // Hàng nút hành động Xuất file PDF (A4) và Chia sẻ ra ứng dụng khác
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Nút viên thuốc viền tím xuất file PDF gọn để không bị cắt chữ trên màn hình nhỏ
                    Row(
                        modifier = Modifier
                            // Ưu tiên chiều rộng lớn hơn một chút (1.22f) để cụm chữ "Xuất file PDF" hiển thị trọn vẹn
                            .weight(1.22f)
                            .height(44.dp)
                            .clip(SpendlyShapeTokens.Pill)
                            // Điều chỉnh độ mờ nền tím theo chế độ tối/sáng để giữ độ tương phản chữ
                            .background(
                                color = colors.lavenderContainer.copy(alpha = if (colors.isDark) 0.25f else 0.45f),
                                shape = SpendlyShapeTokens.Pill
                            )
                            // Viền tím nổi bật giúp phân biệt rõ với nút Chia sẻ chuyển sắc bên cạnh
                            .border(
                                width = 1.25.dp,
                                color = colors.primaryLavender.copy(alpha = 0.65f),
                                shape = SpendlyShapeTokens.Pill
                            )
                            // Vô hiệu hóa thao tác bấm trong lúc đang xuất PDF để ngăn tạo trùng file
                            .clickable(
                                enabled = !isExportingPdf,
                                role = Role.Button,
                                onClick = onExportPdfClicked
                            )
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Hiển thị vòng quay tải khi đang ghi file PDF; ngược lại hiển thị biểu tượng PDF
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = colors.onLavenderContainer,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = "Xuất file PDF",
                                tint = colors.onLavenderContainer,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        // Đổi nhãn nút tương ứng với trạng thái đang xuất hay sẵn sàng
                        Text(
                            text = if (isExportingPdf) "Đang xuất..." else "Xuất file PDF",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = colors.onLavenderContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Nút chính chia sẻ nội dung báo cáo qua bảng chọn hệ thống Android
                    Row(
                        modifier = Modifier
                            .weight(0.92f)
                            .height(44.dp)
                            .clip(SpendlyShapeTokens.Pill)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(SpendlyLavender, colors.deepLavender, SpendlyIndigo)
                                ),
                                shape = SpendlyShapeTokens.Pill
                            )
                            // Tạm khóa nút chia sẻ khi đang xuất PDF để tránh xung đột thao tác
                            .clickable(
                                enabled = !isExportingPdf,
                                role = Role.Button,
                                onClick = { onShareClicked(summaryText) }
                            )
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Chia sẻ báo cáo",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chia sẻ",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            // Nút đóng hộp thoại cũng bị khóa khi đang xuất file PDF để tránh hủy giữa chừng
            TextButton(enabled = !isExportingPdf, onClick = onDismiss) {
                Text("Đóng", color = colors.deepLavender)
            }
        }
    )
}

/**
 * Hiển thị một hàng thông số dạng nhãn bên trái và giá trị định dạng tiền bên phải
 * trong hộp thoại xem trước báo cáo xuất.
 */
@Composable
private fun SummaryMetricRow(
    label: String,
    value: String,
    valueColor: Color
) {
    // Hiển thị một dòng thống kê gồm nhãn bên trái và giá trị định dạng tiền tệ bên phải
    val colors = MaterialTheme.spendlyColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = SpendlyTextStyles.moneyCaption.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

/**
 * Hiển thị thanh điều hướng dưới dạng kính mờ kiểu cũ gồm 4 tab (Trang chủ, Lịch sử, Báo cáo, Cá nhân)
 * khi bật cờ `showBottomBar`.
 */
@Composable
private fun ReportLegacyGlassBottomBar(
    selectedTab: BottomNavTab,
    hazeState: HazeState,
    onTabSelected: (BottomNavTab) -> Unit
) {
    // Dựng thanh điều hướng đáy dạng kính mờ gồm 4 tab chức năng chính
    val colors = MaterialTheme.spendlyColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(64.dp)
            .spendlyGlassSurface(
                hazeState = hazeState,
                shape = SpendlyShapeTokens.BottomBar,
                tintColor = colors.glassContainer
            )
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Khai báo 4 mục điều hướng và tô nổi nền viên thuốc cho tab đang được chọn
        val tabs = listOf(
            Triple(BottomNavTab.HOME, "Trang chủ", Icons.Rounded.Home),
            Triple(BottomNavTab.HISTORY, "Lịch sử", Icons.Rounded.History),
            Triple(BottomNavTab.REPORTS, "Báo cáo", Icons.Rounded.BarChart),
            Triple(BottomNavTab.PROFILE, "Cá nhân", Icons.Rounded.Person)
        )
        tabs.forEach { (tab, label, icon) ->
            val selected = tab == selectedTab
            val tint = if (selected) colors.deepLavender else colors.textMuted
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(SpendlyShapeTokens.CardMedium)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab
                    ) { onTabSelected(tab) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(SpendlyShapeTokens.Pill)
                        .background(if (selected) colors.lavenderContainer else Color.Transparent)
                        .padding(horizontal = 12.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = tint,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Tạo chuỗi văn bản thuần tóm tắt đầy đủ báo cáo tài chính (thu, chi, số dư, biến động,
 * danh mục và thành viên) để phục vụ sao chép hoặc chia sẻ ra ngoài.
 */
private fun buildReportSummaryPlainText(
    groupTitle: String,
    groupSubtitle: String,
    activeMonth: String,
    totalIncomeText: String,
    totalExpenseText: String,
    totalBalanceText: String,
    totalSpentFormatted: String,
    comparisonText: String?,
    categories: List<CategoryReportItem>,
    members: List<MemberReportItem>,
    highestSpenderNote: String
): String {
    // Ghép tiêu đề, các chỉ số thu chi, phân bổ danh mục và chi tiêu thành viên thành chuỗi văn bản thuần
    return buildString {
        appendLine("=== $groupTitle SPENDLY ($activeMonth) ===")
        appendLine(groupSubtitle)
        appendLine()
        appendLine("• Tổng thu: $totalIncomeText")
        appendLine("• Tổng chi: $totalSpentFormatted ($totalExpenseText)")
        appendLine("• Số dư hiện tại: $totalBalanceText")
        if (!comparisonText.isNullOrBlank()) {
            appendLine("• Biến động: $comparisonText")
        }
        val activeCats = categories.filter { it.amount > 0L || it.percentage > 0f }
        if (activeCats.isNotEmpty()) {
            appendLine()
            appendLine("Chi theo danh mục:")
            activeCats.forEach { cat ->
                appendLine("- ${cat.categoryName}: ${cat.amountFormatted} (${formatPercent(cat.percentage)}%)")
            }
        }
        if (members.isNotEmpty()) {
            appendLine()
            appendLine("Chi theo thành viên:")
            members.forEach { member ->
                appendLine("- ${member.memberName}: ${member.amountFormatted}")
            }
            appendLine("Ghi chú: $highestSpenderNote")
        }
    }.trim()
}

/**
 * Kết quả xuất báo cáo tài chính ra file PDF (URI nội dung và đường dẫn hiển thị cho người dùng).
 */
private data class ExportedPdfInfo(
    val uri: Uri,
    val displayLocation: String
)

/**
 * Tạo file PDF theo phong cách biên lai / hóa đơn thanh toán (khổ giấy cuộn 380pt, viền răng cưa
 * xé giấy trên/dưới, đường nét đứt, mã biên lai, bảng khoản mục chi tiết và mã vạch chân trang),
 * lưu vào `Downloads/Spendly/` trên Android 10+ hoặc vùng cache qua `FileProvider` trên Android thấp hơn.
 */
private fun exportFinancialReportToPdf(
    context: Context,
    groupTitle: String,
    groupSubtitle: String,
    activeMonth: String,
    totalIncomeText: String,
    totalExpenseText: String,
    totalBalanceText: String,
    totalSpentFormatted: String,
    comparisonText: String?,
    categories: List<CategoryReportItem>,
    members: List<MemberReportItem>,
    highestSpenderNote: String
): Result<ExportedPdfInfo> = runCatching {
    // Lọc danh mục có phát sinh chi tiêu và chuẩn bị thông tin mã biên lai
    // Chỉ giữ các danh mục có số tiền hoặc phần trăm > 0 để vẽ biểu đồ và bảng kê
    val activeCats = categories.filter { it.amount > 0L || it.percentage > 0f }
    // Ghi nhận mốc thời gian hiện tại lúc người dùng bấm xuất biên lai
    val now = Date()
    // Định dạng ngày giờ đầy đủ hiển thị trong phần thông tin chứng từ trên biên lai
    val exportedAt = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(now)
    // Định dạng dấu thời gian rút gọn gắn vào tên file PDF để tránh ghi đè file cũ
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(now)
    // Sinh mã biên lai duy nhất theo quy ước SP-yyyyMMdd-HHmmss dùng in tiêu đề và mã vạch
    val receiptCode = "SP-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault()).format(now)}"
    // Chuẩn hóa tên loại chứng từ, dùng mặc định "Báo cáo tài chính" nếu tiêu đề nhóm bị trống
    val reportTypeLabel = groupTitle.trim().ifBlank { "Báo cáo tài chính" }

    // Thiết lập kích thước tờ biên lai (khổ giấy cuộn 380pt, chiều cao tự khớp nội dung)
    // Chiều rộng trang PDF chuẩn 380pt mô phỏng khổ giấy in hóa đơn nhiệt
    val pageWidth = 380
    // Lề màu nền bao quanh tờ giấy trắng ở cả 4 cạnh (14pt)
    val outerMargin = 14f
    // Chiều rộng một răng cưa xé giấy (11pt)
    val toothW = 11f
    // Chiều cao nhô ra của mỗi mũi răng cưa xé giấy (6pt)
    val toothH = 6f
    // Tọa độ mép trái tờ giấy biên lai trắng
    val paperLeft = outerMargin
    // Tọa độ mép phải tờ giấy trắng (chiều rộng 352pt chia chẵn thành đúng 32 răng cưa)
    val paperRight = pageWidth - outerMargin // 366f -> rộng 352f = 32 răng cưa chuẩn
    // Tọa độ mép trên thân giấy (nhường chỗ phía trên cho lề ngoài và chiều cao răng cưa)
    val paperTop = outerMargin + toothH
    // Tọa độ lề trái vùng nội dung bên trong tờ giấy (thụt vào 20pt)
    val contentLeft = paperLeft + 20f
    // Tọa độ lề phải vùng nội dung bên trong tờ giấy (thụt vào 20pt)
    val contentRight = paperRight - 20f
    // Tổng bề rộng khả dụng để vẽ văn bản, khung và bảng kê
    val contentWidth = contentRight - contentLeft
    // Trục tâm ngang của toàn trang dùng để căn giữa tiêu đề, huy hiệu và mã vạch
    val centerX = pageWidth / 2f

    // Tính chính xác tổng chiều cao tờ biên lai trước khi khởi tạo trang PDF
    // Lấy chuỗi xu hướng so sánh nếu có dữ liệu (bỏ qua nếu rỗng/khoảng trắng)
    val trendText = comparisonText?.takeIf { it.isNotBlank() }
    // Khởi tạo bộ ước lượng tọa độ Y bắt đầu từ khoảng đệm đỉnh giấy 18pt
    var estimatedY = paperTop + 18f
    // Cộng chiều cao khối đầu biên lai (huy hiệu tích, SPENDLY, tiêu đề, phụ đề và nét đứt)
    estimatedY += 116f // Đầu biên lai (huy hiệu + thương hiệu + tiêu đề + đường nét đứt)
    // Cộng chiều cao khối metadata 4 dòng (mã biên lai, ngày lập, kỳ báo cáo, loại chứng từ)
    estimatedY += 86f // Khối thông tin mã biên lai (4 dòng + đường nét đứt)
    // Cộng chiều cao khối số tiền chính, viên thuốc xu hướng (nếu có) và khung tóm tắt 3 chỉ số
    estimatedY += if (trendText != null) 170f else 144f // Số tiền chính + xu hướng + khung thu/chi/số dư + nét đứt
    // Nếu có danh mục phát sinh, cộng thêm chiều cao khối Donut (182pt) + mỗi dòng bảng kê 22pt
    if (activeCats.isNotEmpty()) {
        estimatedY += 182f + activeCats.size * 22f // Biểu đồ tròn + chú giải + bảng chi tiết danh mục + nét đứt
    }
    // Nếu có dữ liệu thành viên, cộng chiều cao tiêu đề bảng (54pt) + mỗi thành viên 22pt + dòng ghi chú (nếu có)
    if (members.isNotEmpty()) {
        estimatedY += 54f + members.size * 22f + if (highestSpenderNote.isNotBlank()) 24f else 0f
    }
    // Cộng chiều cao khối chân biên lai gồm đường kẻ đôi, mã vạch vector, mã số và lời cảm ơn
    estimatedY += 114f // Chân biên lai (mã vạch + mã số + lời cảm ơn)
    // Tọa độ đáy thân giấy trắng cộng thêm khoảng đệm thoáng 8pt
    val paperBottom = estimatedY + 8f
    // Tổng chiều cao trang PDF gồm răng cưa đáy + lề dưới, đảm bảo tối thiểu 520pt
    val pageHeight = (paperBottom + toothH + outerMargin).toInt().coerceAtLeast(520)

    // Khởi tạo đối tượng PdfDocument của Android framework
    val document = PdfDocument()
    // Tạo trang PDF số 1 với kích thước động (pageWidth x pageHeight) vừa tính toán
    val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
    // Lấy đối tượng Canvas của trang PDF để vẽ toàn bộ vector và chữ
    val canvas = page.canvas

    // Định nghĩa bộ bút vẽ (Paint) cho biên lai
    // Bút tô nền ngoài màu xám-tím nhạt tạo độ tương phản với tờ giấy biên lai trắng
    val paintBackdrop = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#F2EEF9")
        style = Paint.Style.FILL
    }
    // Bút tô thân giấy biên lai màu trắng tinh
    val paintPaper = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    // Bút kẻ viền mỏng màu tím phấn bao quanh đường răng cưa của tờ giấy
    val paintPaperBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#DDD5EC")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    // Bút tô nền tròn tím đậm cho huy hiệu xác nhận ở đầu biên lai
    val paintBadgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6B4FB3")
        style = Paint.Style.FILL
    }
    // Bút vẽ dấu tích (checkmark) màu trắng nét bo tròn đặt giữa huy hiệu
    val paintCheckmark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    // Bút in tên thương hiệu SPENDLY in đậm, giãn chữ và căn giữa
    val paintBrand = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6B4FB3")
        textSize = 17f
        letterSpacing = 0.14f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    // Bút in tiêu đề chính "BIÊN LAI BÁO CÁO TÀI CHÍNH" căn giữa
    val paintReceiptTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 10.5f
        letterSpacing = 0.05f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    // Bút in dòng phụ đề tên quỹ nhóm cỡ nhỏ màu xám tím căn giữa
    val paintSubCenter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6D677E")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    // Bút kẻ đường nét đứt (5pt vẽ, 4pt trống) phân tách các phần trên biên lai
    val paintDashedLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#CFC7E0")
        style = Paint.Style.STROKE
        strokeWidth = 1f
        pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
    }
    // Bút kẻ đường liền mảnh cho viền khung tóm tắt và gạch chân tiêu đề bảng
    val paintSolidLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#E4DDF2")
        style = Paint.Style.STROKE
        strokeWidth = 0.9f
    }
    // Bút kẻ đường tím đậm cho đường kẻ đôi chốt sổ cuối biên lai
    val paintDoubleLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6B4FB3")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    // Bút in nhãn thông tin căn trái cho khối metadata và khung tóm tắt
    val paintMetaLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#736C85")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    // Bút in giá trị mã biên lai dạng font monospace đậm căn phải kiểu máy POS
    val paintMetaValue = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    // Bút in giá trị thông tin chứng từ dạng sans-serif đậm căn phải
    val paintMetaValueSans = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    // Bút in nhãn nhỏ phía trên tổng chi tiêu cỡ lớn ("TỔNG CHI TIÊU TRONG KỲ")
    val paintHeroCaption = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6D677E")
        textSize = 9f
        letterSpacing = 0.08f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    // Bút in con số tổng chi tiêu nổi bật cỡ lớn 23pt căn giữa
    val paintHeroAmount = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 23f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    // Bút in tiêu đề từng phân mục lớn (Chi tiết theo danh mục, Chi tiêu theo thành viên)
    val paintSection = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#302B3D")
        textSize = 10f
        letterSpacing = 0.05f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    // Bút in tiêu đề các cột bảng cỡ 8.5pt in đậm màu xám tím
    val paintColHead = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#8A839E")
        textSize = 8.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    // Bút in nội dung cột tên (danh mục/thành viên) căn trái
    val paintItemLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#302B3D")
        textSize = 10f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    // Bút in cột số tiền/tỷ trọng in đậm căn phải
    val paintItemRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 10f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    // Bút in cột tỷ lệ phần trăm trong bảng danh mục căn phải
    val paintItemPct = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#736C85")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.RIGHT
    }
    // Bút tô các vạch đen đặc của mã vạch vector ở chân biên lai
    val paintBarcode = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        style = Paint.Style.FILL
    }
    // Bút in chuỗi mã seri chứng từ bên dưới mã vạch kiểu chữ đơn cách căn giữa
    val paintSerial = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#5C566E")
        textSize = 9f
        letterSpacing = 0.14f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    // Bút in dòng lời cảm ơn in đậm căn giữa ở cuối biên lai
    val paintThanks = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#302B3D")
        textSize = 10f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    // Bút in dòng ghi chú phụ chân trang cỡ nhỏ căn giữa
    val paintFooterSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#8A839E")
        textSize = 8.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }

    /**
     * Cắt gọn chuỗi kèm dấu `...` nếu độ rộng vượt quá giới hạn cột trên biên lai.
     */
    fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        // Trả về nguyên chuỗi nếu đã vừa khung; ngược lại rút ngắn dần tới khi khớp độ rộng
        // Đo chiều rộng chữ thực tế; nếu không vượt maxWidth thì giữ nguyên văn bản
        if (paint.measureText(text) <= maxWidth) return text
        // Hậu tố ba chấm chèn vào cuối chuỗi bị cắt
        val suffix = "..."
        // Tính chiều rộng còn lại dành cho phần văn bản gốc sau khi trừ bề rộng dấu "..."
        val targetWidth = (maxWidth - paint.measureText(suffix)).coerceAtLeast(10f)
        // Dùng breakText xác định số lượng ký tự tối đa vừa vặn trong targetWidth
        val count = paint.breakText(text, true, targetWidth, null)
        // Lấy đúng số ký tự vừa khung (tối thiểu 1), bỏ khoảng trắng thừa cuối rồi nối "..."
        return text.take(count.coerceAtLeast(1)).trimEnd() + suffix
    }

    /**
     * Kẻ đường nét đứt ngang mô phỏng đường phân vùng trên giấy biên lai in nhiệt.
     */
    fun drawDashedDivider(y: Float) {
        // Dùng Android Path thay vì drawLine để DashPathEffect hiển thị chuẩn xác trên PDF Canvas
        // Tạo đường thẳng nằm ngang từ lề trái contentLeft tới lề phải contentRight tại cao độ y
        val linePath = android.graphics.Path().apply {
            moveTo(contentLeft, y)
            lineTo(contentRight, y)
        }
        // Vẽ đường path bằng bút nét đứt paintDashedLine
        canvas.drawPath(linePath, paintDashedLine)
    }

    /**
     * Vẽ mã vạch vector mô phỏng chuẩn biên lai từ chuỗi mã biên lai.
     */
    fun drawReceiptBarcode(code: String, topY: Float, barHeight: Float) {
        // Sinh các vạch dọc đen/trắng nhất quán theo từng ký tự trong mã biên lai
        // Tổng chiều rộng cụm mã vạch là 220pt, căn giữa đối xứng quanh trục centerX
        val totalBarWidth = 220f
        // Tọa độ mép trái bắt đầu vẽ cụm mã vạch
        val startX = centerX - totalBarWidth / 2f
        // Tọa độ mép phải kết thúc cụm mã vạch
        val endX = centerX + totalBarWidth / 2f
        // Con trỏ hoành độ hiện tại đang vẽ vạch
        var x = startX

        // Cụm vạch mở đầu chuẩn hóa đơn
        // Vẽ 2 vạch bảo vệ mở đầu (guard bars) ở đầu trái rồi tịnh tiến con trỏ x
        canvas.drawRect(x, topY, x + 2.2f, topY + barHeight, paintBarcode)
        x += 4.2f
        canvas.drawRect(x, topY, x + 1.2f, topY + barHeight, paintBarcode)
        x += 3.6f

        // Ghép hậu tố thương hiệu vào mã biên lai để làm chuỗi nguồn sinh mật độ vạch đều đẹp
        val patternSource = "$code-SPENDLY"
        // Chỉ số ký tự đang duyệt để tạo mẫu vạch tất định (cùng mã luôn ra cùng mã vạch)
        var index = 0
        // Lặp vẽ từng vạch đen xen kẽ khe trắng cho đến sát cụm vạch kết thúc bên phải
        while (x < endX - 10f) {
            // Lấy mã Unicode của ký tự tương ứng (lặp vòng bằng phép chia lấy dư)
            val ch = patternSource[index % patternSource.length].code
            // Trộn mã ký tự với vị trí index thành số nguyên băm đơn giản
            val bits = (ch * 31 + index * 17)
            // Trích 2 bit thấp (0..3) để chọn một trong 4 độ dày vạch đen (1.1pt đến 2.9pt)
            val barW = when (bits and 3) {
                0 -> 1.1f
                1 -> 2.1f
                2 -> 2.9f
                else -> 1.5f
            }
            // Dịch phải 2 bit và lấy 2 bit kế tiếp để chọn độ rộng khe trắng (1.2pt đến 2.8pt)
            val gapW = when ((bits shr 2) and 3) {
                0 -> 1.5f
                1 -> 2.3f
                2 -> 1.2f
                else -> 2.8f
            }
            // Chỉ vẽ vạch đen nếu còn nằm trọn trong ranh giới trước cụm vạch kết thúc
            if (x + barW <= endX - 8f) {
                canvas.drawRect(x, topY, x + barW, topY + barHeight, paintBarcode)
            }
            // Tịnh tiến con trỏ qua cả vạch đen và khe trắng kế tiếp rồi tăng bộ đếm
            x += barW + gapW
            index++
        }

        // Cụm vạch kết thúc chuẩn hóa đơn
        // Vẽ 2 vạch bảo vệ kết thúc ở sát mép phải endX cho đối xứng với đầu trái
        canvas.drawRect(endX - 6.4f, topY, endX - 5.2f, topY + barHeight, paintBarcode)
        canvas.drawRect(endX - 3.2f, topY, endX - 1.0f, topY + barHeight, paintBarcode)
    }

    try {
        // 0. Vẽ nền xám-tím nhạt và tờ giấy biên lai trắng có răng cưa xé giấy trên/dưới
        // Tô nền xám-tím phủ toàn bộ diện tích trang PDF
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), paintBackdrop)

        // Dựng đường bao khép kín của tờ giấy biên lai với cạnh răng cưa zig-zag trên và dưới
        val receiptPath = android.graphics.Path().apply {
            // Đặt điểm bắt đầu tại góc trên-trái thân giấy
            moveTo(paperLeft, paperTop)
            // Cạnh răng cưa phía trên
            var tx = paperLeft
            while (tx < paperRight - 0.5f) {
                // Đỉnh nhọn răng cưa nằm ở giữa bước toothW và mép chân tiếp theo ở cuối bước
                val midX = (tx + toothW / 2f).coerceAtMost(paperRight)
                val nextX = (tx + toothW).coerceAtMost(paperRight)
                // Kẻ nét chéo lên đỉnh nhọn răng cưa rồi kéo xuống lại đường mép trên paperTop
                lineTo(midX, paperTop - toothH)
                lineTo(nextX, paperTop)
                tx = nextX
            }
            // Cạnh phải
            // Kẻ cạnh thẳng đứng bên phải tờ giấy xuống đến tọa độ đáy paperBottom
            lineTo(paperRight, paperBottom)
            // Cạnh răng cưa phía dưới
            var bx = paperRight
            while (bx > paperLeft + 0.5f) {
                // Đi ngược từ phải sang trái: tính đỉnh nhọn hướng xuống và chân răng cưa kế tiếp
                val midX = (bx - toothW / 2f).coerceAtLeast(paperLeft)
                val nextX = (bx - toothW).coerceAtLeast(paperLeft)
                // Kẻ nét chéo xuống đỉnh răng cưa đáy rồi kéo lên lại mép dưới paperBottom
                lineTo(midX, paperBottom + toothH)
                lineTo(nextX, paperBottom)
                bx = nextX
            }
            // Khép kín cạnh trái tờ giấy về lại điểm đầu (paperLeft, paperTop)
            close()
        }
        // Tô màu nền trắng bên trong đường bao răng cưa của tờ biên lai
        canvas.drawPath(receiptPath, paintPaper)
        // Vẽ viền mảnh màu tím phấn theo đúng đường răng cưa để nổi bật trên nền xám-tím
        canvas.drawPath(receiptPath, paintPaperBorder)

        // Con trỏ tung độ Y theo dõi vị trí dòng đang vẽ, khởi đầu cách mép trên giấy 18pt
        var cursorY = paperTop + 18f

        // 1. Đầu biên lai (Huy hiệu xác nhận, thương hiệu SPENDLY, tiêu đề & tên quỹ)
        // Bán kính hình tròn huy hiệu 17pt và tọa độ tâm dọc badgeCy
        val badgeRadius = 17f
        val badgeCy = cursorY + badgeRadius
        // Vẽ hình tròn tím đậm làm nền huy hiệu xác nhận
        canvas.drawCircle(centerX, badgeCy, badgeRadius, paintBadgeBg)
        // Tạo đường gấp khúc chữ V vẽ dấu tích (checkmark) căn giữa trong hình tròn huy hiệu
        val checkPath = android.graphics.Path().apply {
            moveTo(centerX - 6.5f, badgeCy + 0.5f)
            lineTo(centerX - 1.5f, badgeCy + 5.5f)
            lineTo(centerX + 7.5f, badgeCy - 5.0f)
        }
        // Vẽ dấu tích trắng nét bo tròn lên trên nền huy hiệu tím
        canvas.drawPath(checkPath, paintCheckmark)
        cursorY += 50f

        // In tên thương hiệu, tiêu đề biên lai, tên quỹ nhóm (cắt gọn nếu tràn) rồi kẻ đường nét đứt
        canvas.drawText("SPENDLY", centerX, cursorY, paintBrand)
        cursorY += 18f
        canvas.drawText("BIÊN LAI BÁO CÁO TÀI CHÍNH", centerX, cursorY, paintReceiptTitle)
        cursorY += 15f
        canvas.drawText(ellipsize(groupSubtitle, paintSubCenter, contentWidth), centerX, cursorY, paintSubCenter)
        cursorY += 15f
        drawDashedDivider(cursorY)
        cursorY += 18f

        // 2. Khối thông tin mã biên lai (kiểu hóa đơn ngân hàng / POS)
        // Danh sách 4 dòng metadata gồm (nhãn, giá trị, cờ dùng font monospace cho mã biên lai)
        val metaRows = listOf(
            Triple("Mã biên lai", "#$receiptCode", true),
            Triple("Ngày lập", exportedAt, false),
            Triple("Kỳ báo cáo", activeMonth, false),
            Triple("Loại chứng từ", reportTypeLabel, false)
        )
        // Lặp in từng dòng metadata: nhãn căn trái, giá trị căn phải (giới hạn 62% bề rộng)
        metaRows.forEach { (label, value, useMono) ->
            // Chọn bút monospace cho mã biên lai và sans-serif đậm cho các thông tin còn lại
            val valuePaint = if (useMono) paintMetaValue else paintMetaValueSans
            canvas.drawText(label, contentLeft, cursorY, paintMetaLabel)
            canvas.drawText(ellipsize(value, valuePaint, contentWidth * 0.62f), contentRight, cursorY, valuePaint)
            cursorY += 17f
        }
        // Chừa đệm nhỏ rồi kẻ đường nét đứt phân tách sang khối số tiền chính
        cursorY += 2f
        drawDashedDivider(cursorY)
        cursorY += 18f

        // 3. Khối số tiền chính nổi bật + xu hướng + tóm tắt thu/chi/số dư
        // In chú thích và giá trị tổng chi tiêu cỡ lớn căn giữa tờ biên lai
        canvas.drawText("TỔNG CHI TIÊU TRONG KỲ", centerX, cursorY, paintHeroCaption)
        cursorY += 26f
        canvas.drawText(ellipsize(totalSpentFormatted, paintHeroAmount, contentWidth), centerX, cursorY, paintHeroAmount)
        cursorY += 10f

        // Nếu có dữ liệu biến động kỳ trước thì vẽ nhãn viên thuốc xu hướng màu xanh (giảm) hoặc đỏ (tăng)
        if (trendText != null) {
            // Dựa vào ký tự mũi tên giảm "↓" để phân biệt tông màu tích cực hay cảnh báo
            val isDown = trendText.contains("↓")
            // Bút tô nền viên thuốc (xanh ngọc nhạt khi giảm chi, hồng nhạt khi tăng chi)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor(if (isDown) "#E1F5EE" else "#FCE8E8")
            }
            // Bút chữ in đậm căn giữa bên trong viên thuốc xu hướng
            val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor(if (isDown) "#2E8B6E" else "#D95B5B")
                textSize = 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            // Rút gọn chuỗi xu hướng nếu quá rộng và tính chiều rộng viên thuốc theo độ rộng chữ + đệm 22pt
            val safeTrend = ellipsize(trendText, pillTextPaint, contentWidth - 24f)
            val pillW = (pillTextPaint.measureText(safeTrend) + 22f).coerceAtMost(contentWidth)
            // Khung chữ nhật viên thuốc cao 18pt căn giữa quanh trục centerX
            val pillRect = RectF(centerX - pillW / 2f, cursorY, centerX + pillW / 2f, cursorY + 18f)
            // Vẽ hình viên thuốc bo góc 9pt rồi in chữ xu hướng lên giữa
            canvas.drawRoundRect(pillRect, 9f, 9f, pillBg)
            canvas.drawText(safeTrend, centerX, cursorY + 12.2f, pillTextPaint)
            cursorY += 26f
        } else {
            // Chừa khoảng trống nhỏ 6pt khi không có viên thuốc xu hướng
            cursorY += 6f
        }

        // Khung tóm tắt 3 dòng Thu vào / Chi ra / Số dư quỹ
        // Bút tô nền tím rất nhạt (#FAF8FE) cho hộp tóm tắt 3 chỉ số
        val summaryBoxBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FAF8FE")
            style = Paint.Style.FILL
        }
        // Khung hộp cao 66pt trải suốt từ contentLeft tới contentRight
        val summaryRect = RectF(contentLeft, cursorY, contentRight, cursorY + 66f)
        // Tô nền hộp bo góc 8pt rồi kẻ viền liền mảnh bao quanh
        canvas.drawRoundRect(summaryRect, 8f, 8f, summaryBoxBg)
        canvas.drawRoundRect(summaryRect, 8f, 8f, paintSolidLine)

        // Bộ 3 dòng chỉ số tài chính kèm mã màu nhấn tương ứng (Xanh thu, Đỏ chi, Tím số dư)
        val summaryEntries = listOf(
            Triple("Tổng thu vào", totalIncomeText, "#2E8B6E"),
            Triple("Tổng chi ra", "$totalSpentFormatted ($totalExpenseText)", "#D95B5B"),
            Triple("Số dư quỹ còn lại", totalBalanceText, "#6B4FB3")
        )
        // Con trỏ dòng bên trong hộp tóm tắt, bắt đầu cách mép trên hộp 18pt
        var sY = cursorY + 18f
        summaryEntries.forEach { (label, value, hexColor) ->
            // Tạo bút giá trị in đậm căn phải theo mã màu nhấn của từng chỉ số
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor(hexColor)
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            // Vẽ nhãn bên trái (thụt 10pt) và giá trị đã cắt gọn bên phải (cách biên 10pt)
            canvas.drawText(label, contentLeft + 10f, sY, paintMetaLabel)
            canvas.drawText(ellipsize(value, valPaint, contentWidth * 0.58f), contentRight - 10f, sY, valPaint)
            sY += 19f
        }
        // Cập nhật con trỏ xuống dưới khung tóm tắt rồi kẻ đường nét đứt phân vùng
        cursorY += 80f
        drawDashedDivider(cursorY)
        cursorY += 18f

        // 4. Biểu đồ tròn (Donut) + Bảng chi tiết theo danh mục (định dạng 3 cột chuẩn hóa đơn)
        if (activeCats.isNotEmpty()) {
            // In tiêu đề phân mục chi tiết danh mục
            canvas.drawText("CHI TIẾT THEO DANH MỤC", contentLeft, cursorY, paintSection)
            cursorY += 12f

            // Vẽ khối biểu đồ tròn bên trái và danh sách chú giải màu sắc bên phải
            // Chiều cao dành cho khối biểu đồ Donut và chú giải nằm ngang bên cạnh
            val chartBlockHeight = 112f
            // Bán kính đường tròn tim vành Donut (42pt) và độ dày nét cung (15pt)
            val donutRadius = 42f
            val donutStroke = 15f
            // Tâm biểu đồ Donut đặt lệch trái (contentLeft + 54pt) và căn giữa chiều dọc khối
            val donutCx = contentLeft + 54f
            val donutCy = cursorY + chartBlockHeight / 2f
            // Hình chữ nhật vuông ngoại tiếp đường tròn tim dùng làm khung cho drawOval và drawArc
            val donutRect = RectF(
                donutCx - donutRadius,
                donutCy - donutRadius,
                donutCx + donutRadius,
                donutCy + donutRadius
            )

            // Vòng nền nhạt phía sau biểu đồ tròn
            // Bút vẽ vành nền tím nhạt (#EFEBF8) phía sau làm khung nền cho các lát cắt
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#EFEBF8")
                style = Paint.Style.STROKE
                strokeWidth = donutStroke
            }
            // Vẽ vòng tròn nền khép kín trước khi chồng các lát cung màu danh mục lên trên
            canvas.drawOval(donutRect, trackPaint)

            // Vẽ từng lát cung màu tương ứng với tỷ trọng chi tiêu từng danh mục
            // Cộng tổng trọng số (ưu tiên sweepAngle, dự phòng percentage; tối thiểu 1f tránh chia 0)
            val totalWeight = activeCats.sumOf {
                if (it.sweepAngle > 0f) it.sweepAngle.toDouble() else it.percentage.toDouble()
            }.toFloat().coerceAtLeast(1f)
            // Chừa khe hở 3 độ giữa các lát khi có từ 2 danh mục trở lên; bằng 0 độ nếu chỉ 1 danh mục
            val gapDeg = if (activeCats.size > 1) 3f else 0f
            // Con trỏ góc bắt đầu vẽ từ đỉnh 12 giờ (-90 độ)
            var startAngle = -90f

            // Lặp vẽ từng lát cắt cung tròn trên PDF Canvas bằng canvas.drawArc
            activeCats.forEach { cat ->
                // Lấy trọng số góc/phần trăm của danh mục hiện tại
                val rawWeight = if (cat.sweepAngle > 0f) cat.sweepAngle else cat.percentage
                // Chuẩn hóa thành góc quét đầy đủ trên tổng 360 độ
                val fullSweep = (rawWeight / totalWeight) * 360f
                // Trừ khe hở gapDeg để tách lát (giữ nguyên 360° nếu 1 mục, tối thiểu 2° nếu nhiều mục)
                val drawSweep = (fullSweep - gapDeg).coerceAtLeast(if (activeCats.size == 1) 360f else 2f)
                // Tạo bút vẽ cung chuyển màu Compose Color sang ARGB Android (toArgb), đầu phẳng khi 1 lát và bo tròn khi nhiều lát
                val slicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cat.color.toArgb()
                    style = Paint.Style.STROKE
                    strokeWidth = donutStroke
                    strokeCap = if (activeCats.size == 1) Paint.Cap.BUTT else Paint.Cap.ROUND
                }
                // Vẽ cung tròn lát cắt không nối tâm (useCenter = false), dịch góc đầu thêm nửa khe hở
                canvas.drawArc(
                    donutRect,
                    startAngle + gapDeg / 2f,
                    drawSweep,
                    false,
                    slicePaint
                )
                // Tịnh tiến góc bắt đầu cho danh mục kế tiếp
                startAngle += fullSweep
            }

            // Hiển thị tổng chi rút gọn ở tâm biểu đồ tròn
            // Bút vẽ con số tổng chi in đậm cỡ 11pt căn giữa tâm Donut
            val centerAmtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#241F31")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            // Bút vẽ dòng nhãn nhỏ "Tổng chi" bên dưới con số ở tâm Donut
            val centerCapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#736C85")
                textSize = 8f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            // In số tiền rút gọn (giới hạn 62pt nằm lọt lỗ tròn) và nhãn "Tổng chi" tại tâm Donut
            canvas.drawText(ellipsize(totalExpenseText, centerAmtPaint, 62f), donutCx, donutCy + 1f, centerAmtPaint)
            canvas.drawText("Tổng chi", donutCx, donutCy + 12f, centerCapPaint)

            // Vẽ chú giải màu sắc bên phải biểu đồ tròn (tối đa 5 dòng để luôn vừa vặn)
            // Mép trái cột chú giải đặt cách contentLeft 118pt để không chạm vào vòng Donut
            val legendLeft = contentLeft + 118f
            // Hiển thị tối đa 5 mục; nếu vượt quá 5 thì lấy 4 mục đầu và gộp phần dư vào dòng thứ 5
            val legendItems = if (activeCats.size <= 5) activeCats else activeCats.take(4)
            // Cờ xác định có cần in dòng "+N danh mục khác" ở cuối chú giải hay không
            val hasMoreLegend = activeCats.size > 5
            // Tổng số dòng chú giải thực tế để tính vị trí căn giữa theo trục dọc với tâm Donut
            val legendRowCount = legendItems.size + if (hasMoreLegend) 1 else 0
            // Chiều cao mỗi dòng chú giải (18pt)
            val legendRowH = 18f
            // Tính tọa độ Y dòng chú giải đầu tiên sao cho toàn bộ cụm chú giải cân đối quanh donutCy
            var legendY = donutCy - ((legendRowCount - 1) * legendRowH) / 2f + 3f

            // Lặp vẽ chấm màu tròn, tên danh mục rút gọn và phần trăm căn phải cho từng mục chú giải
            legendItems.forEach { cat ->
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cat.color.toArgb()
                    style = Paint.Style.FILL
                }
                // Vẽ chấm tròn màu bán kính 3.8pt đầu dòng chú giải
                canvas.drawCircle(legendLeft + 4f, legendY - 3.2f, 3.8f, dotPaint)
                // In tên danh mục (được cắt gọn trừ chỗ cho chấm màu và cột phần trăm bên phải)
                canvas.drawText(
                    ellipsize(cat.categoryName, paintMetaLabel, contentRight - legendLeft - 52f),
                    legendLeft + 13f,
                    legendY,
                    paintMetaLabel
                )
                // In tỷ lệ phần trăm tương ứng căn sát lề phải contentRight
                canvas.drawText(
                    "${formatPercent(cat.percentage)}%",
                    contentRight,
                    legendY,
                    paintItemRight
                )
                legendY += legendRowH
            }
            // Nếu có trên 5 danh mục thì in thêm dòng tóm tắt số danh mục còn lại
            if (hasMoreLegend) {
                val extraCount = activeCats.size - 4
                canvas.drawText("+$extraCount danh mục khác", legendLeft + 13f, legendY, paintMetaLabel)
            }

            // Đẩy con trỏ Y xuống dưới khối biểu đồ tròn + chú giải để bắt đầu bảng kê 3 cột
            cursorY += chartBlockHeight + 14f

            // Bảng kê 3 cột chi tiết từng danh mục kèm chấm màu đồng bộ biểu đồ tròn
            // Trục căn phải cho cột Tỷ lệ (chừa 88pt bên phải cho cột Thành tiền)
            val pctRightX = contentRight - 88f
            // Bản sao bút tiêu đề cột căn phải cho cột Tỷ lệ và cột Thành tiền
            val colHeadRight = Paint(paintColHead).apply { textAlign = Paint.Align.RIGHT }
            // Vẽ dòng tiêu đề 3 cột (MỤC CHI / TỶ LỆ / THÀNH TIỀN) và đường gạch liền ngăn cách
            canvas.drawText("MỤC CHI", contentLeft, cursorY, paintColHead)
            canvas.drawText("TỶ LỆ", pctRightX, cursorY, colHeadRight)
            canvas.drawText("THÀNH TIỀN", contentRight, cursorY, colHeadRight)
            cursorY += 6f
            canvas.drawLine(contentLeft, cursorY, contentRight, cursorY, paintSolidLine)
            cursorY += 15f

            // Duyệt in toàn bộ các danh mục phát sinh chi tiêu vào bảng 3 cột
            activeCats.forEach { cat ->
                // Chuỗi phần trăm đã định dạng dấu phẩy kiểu Việt Nam
                val pctStr = "${formatPercent(cat.percentage)}%"
                // Bút tô chấm màu đồng bộ với màu lát cắt tương ứng trên biểu đồ Donut
                val rowDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cat.color.toArgb()
                    style = Paint.Style.FILL
                }
                // Vẽ chấm màu đầu dòng, tên danh mục (tối đa 144pt), tỷ lệ % và số tiền (tối đa 82pt)
                canvas.drawCircle(contentLeft + 3.5f, cursorY - 3.5f, 3.2f, rowDotPaint)
                canvas.drawText(
                    ellipsize(cat.categoryName, paintItemLeft, 144f),
                    contentLeft + 12f,
                    cursorY,
                    paintItemLeft
                )
                canvas.drawText(pctStr, pctRightX, cursorY, paintItemPct)
                canvas.drawText(ellipsize(cat.amountFormatted, paintItemRight, 82f), contentRight, cursorY, paintItemRight)
                cursorY += 22f
            }
            // Kẻ đường nét đứt kết thúc bảng chi tiết danh mục
            drawDashedDivider(cursorY - 6f)
            cursorY += 14f
        }

        // 5. Bảng phân bổ chi tiêu theo thành viên
        if (members.isNotEmpty()) {
            // In tiêu đề phần chi tiêu theo thành viên
            canvas.drawText("CHI TIÊU THEO THÀNH VIÊN", contentLeft, cursorY, paintSection)
            cursorY += 16f

            // Vẽ tiêu đề 2 cột (THÀNH VIÊN bên trái, SỐ TIỀN ĐÃ CHI bên phải) kèm đường gạch chân liền
            val colHeadRight = Paint(paintColHead).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("THÀNH VIÊN", contentLeft, cursorY, paintColHead)
            canvas.drawText("SỐ TIỀN ĐÃ CHI", contentRight, cursorY, colHeadRight)
            cursorY += 6f
            canvas.drawLine(contentLeft, cursorY, contentRight, cursorY, paintSolidLine)
            cursorY += 15f

            // Lặp in tên đầy đủ và tổng số tiền đã chi của từng thành viên, cách dòng 22pt
            members.forEach { member ->
                canvas.drawText(ellipsize(member.memberName, paintItemLeft, 200f), contentLeft, cursorY, paintItemLeft)
                canvas.drawText(ellipsize(member.amountFormatted, paintItemRight, 100f), contentRight, cursorY, paintItemRight)
                cursorY += 22f
            }

            // Nếu có ghi chú người chi nhiều nhất thì in nổi bật màu xanh ngọc kèm biểu tượng sao ★
            if (highestSpenderNote.isNotBlank()) {
                val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.parseColor("#2E8B6E")
                    textSize = 9.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                canvas.drawText(ellipsize("★ $highestSpenderNote", notePaint, contentWidth), contentLeft, cursorY + 2f, notePaint)
                cursorY += 22f
            }
        }

        // Đường kẻ đôi chốt sổ biên lai
        // Kẻ 2 đường tím song song cách nhau 3.5pt đánh dấu kết thúc phần số liệu biên lai
        canvas.drawLine(contentLeft, cursorY - 2f, contentRight, cursorY - 2f, paintDoubleLine)
        canvas.drawLine(contentLeft, cursorY + 1.5f, contentRight, cursorY + 1.5f, paintDoubleLine)
        cursorY += 16f

        // 6. Chân biên lai: Mã vạch vector, mã chứng từ và lời cảm ơn
        // Vẽ mã vạch vector cao 34pt sinh từ chuỗi receiptCode
        drawReceiptBarcode(receiptCode, topY = cursorY, barHeight = 34f)
        cursorY += 48f
        // In mã số chứng từ bằng font monospace bên dưới mã vạch
        canvas.drawText(receiptCode, centerX, cursorY, paintSerial)
        cursorY += 20f
        // In câu lời cảm ơn và dòng nguồn tạo biên lai điện tử căn giữa chân trang
        canvas.drawText("Cảm ơn bạn đã sử dụng Spendly!", centerX, cursorY, paintThanks)
        cursorY += 14f
        canvas.drawText("Biên lai điện tử tạo tự động · Nhóm 08", centerX, cursorY, paintFooterSub)

        // Kết thúc và đóng gói trang số 1 vào tài liệu PdfDocument trước khi ghi ra file
        document.finishPage(page)

        // Tạo tên file biên lai an toàn không dấu/ký tự đặc biệt
        // Thay dấu "/", khoảng trắng thành "_" và lọc bỏ ký tự ngoài bảng chữ-số ASCII
        val safePeriod = activeMonth
            .replace("/", "_")
            .replace(" ", "_")
            .replace(Regex("[^A-Za-z0-9_\\-]"), "")
            .ifBlank { "TatCa" }
        // Ghép tên file PDF hoàn chỉnh kèm kỳ báo cáo và dấu thời gian tránh trùng tên
        val fileName = "Spendly_BienLai_${safePeriod}_$stamp.pdf"

        // Lưu vào Downloads/Spendly trên Android 10+ qua MediaStore (không cần quyền lưu trữ)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Lấy ContentResolver để tương tác với kho lưu trữ hệ thống MediaStore
            val resolver = context.contentResolver
            // Chuẩn bị siêu dữ liệu file PDF đặt trong Downloads/Spendly và bật IS_PENDING=1 khi đang ghi
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Spendly")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            // Đăng ký mục mới trong MediaStore.Downloads và nhận content:// URI trả về
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Không thể tạo file trong thư mục Tải xuống")
            try {
                // Mở luồng ghi OutputStream theo URI và xuất toàn bộ nội dung tài liệu PDF vào đó
                resolver.openOutputStream(uri)?.use { out ->
                    document.writeTo(out)
                } ?: throw IllegalStateException("Không thể mở luồng ghi PDF")
                // Ghi hoàn tất: xóa cờ chờ (IS_PENDING = 0) để file hiển thị ngay trong ứng dụng Tệp/Tải xuống
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                // Trả về URI và đường dẫn thân thiện để hiển thị thông báo Toast cho người dùng
                ExportedPdfInfo(uri = uri, displayLocation = "Tải xuống/Spendly/$fileName")
            } catch (writeErr: Throwable) {
                // Dọn sạch bản ghi dở dang trong MediaStore nếu ghi file thất bại rồi ném lại lỗi
                resolver.delete(uri, null, null)
                throw writeErr
            }
        } else {
            // Dự phòng trên Android 9 trở xuống: lưu vào cache/reports/ và cấp URI qua FileProvider
            // Tạo thư mục cacheDir/reports/ (đã khai báo trong file_paths.xml) nếu chưa tồn tại
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            // Khởi tạo đối tượng File đích trong thư mục bộ nhớ đệm
            val pdfFile = File(dir, fileName)
            // Ghi dữ liệu PDF xuống đĩa bằng FileOutputStream và tự động đóng luồng sau khi xong
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            // Chuyển đổi File nội bộ sang content:// URI an toàn qua FileProvider để chia sẻ với app đọc PDF
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
            // Trả về thông tin file PDF vừa lưu trong bộ nhớ đệm
            ExportedPdfInfo(uri = uri, displayLocation = fileName)
        }
    } finally {
        // Luôn đóng PdfDocument trong khối finally để giải phóng tài nguyên native kể cả khi có ngoại lệ
        document.close()
    }
}

/**
 * Mở file PDF vừa xuất bằng trình xem PDF cài sẵn trên thiết bị;
 * nếu máy chưa có ứng dụng đọc PDF thì mở bảng chia sẻ file PDF dự phòng.
 */
private fun openExportedPdf(context: Context, pdfUri: Uri) {
    // Ưu tiên mở trực tiếp file PDF bằng Intent ACTION_VIEW kèm quyền đọc URI tạm thời
    // Tạo Intent xem tài liệu để hệ thống chuyển file PDF sang ứng dụng đọc PDF cài sẵn
    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
        // Gắn content:// URI của file PDF kèm loại MIME "application/pdf"
        setDataAndType(pdfUri, "application/pdf")
        // Cấp quyền tạm thời cho ứng dụng bên ngoài đọc dữ liệu từ URI được chia sẻ
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        // Thử khởi chạy trực tiếp ứng dụng xem PDF mặc định trên thiết bị
        context.startActivity(viewIntent)
    } catch (_: Throwable) {
        // Nếu thiết bị không có trình đọc PDF mặc định thì chuyển sang chia sẻ file PDF
        // Khởi tạo Intent chia sẻ tệp (ACTION_SEND) làm phương án dự phòng
        val sharePdfIntent = Intent(Intent.ACTION_SEND).apply {
            // Khai báo định dạng nội dung gửi đi là file PDF
            type = "application/pdf"
            // Đính kèm URI của file PDF vào luồng chia sẻ EXTRA_STREAM
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            // Cấp quyền đọc URI tạm thời cho ứng dụng người dùng chọn nhận file
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        // Mở hộp thoại chọn ứng dụng (chooser) trong runCatching để không gây lỗi nếu máy thiếu app hỗ trợ
        runCatching {
            context.startActivity(Intent.createChooser(sharePdfIntent, "Mở hoặc chia sẻ báo cáo PDF"))
        }
    }
}

/**
 * Sao chép nội dung báo cáo tài chính vào bộ nhớ tạm (Clipboard) của hệ thống Android.
 */
private fun copyReportToClipboard(context: Context, text: String) {
    // Lấy dịch vụ ClipboardManager hệ thống và ghi nội dung báo cáo vào bộ nhớ tạm
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Spendly Report", text))
}

/**
 * Mở bảng chia sẻ hệ thống Android (`ACTION_SEND`) để gửi văn bản báo cáo;
 * nếu không có ứng dụng hỗ trợ sẽ tự sao chép vào clipboard và thông báo Toast.
 */
private fun shareReportViaAndroidSheet(
    context: Context,
    monthLabel: String,
    summaryText: String
) {
    // Khởi tạo Intent chia sẻ văn bản thuần kèm tiêu đề kỳ báo cáo
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Báo cáo tài chính Spendly - $monthLabel")
        putExtra(Intent.EXTRA_TEXT, summaryText)
    }
    // Mở bảng chọn ứng dụng chia sẻ; nếu thiết bị không hỗ trợ thì sao chép clipboard dự phòng
    try {
        context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ báo cáo tài chính"))
    } catch (_: Throwable) {
        copyReportToClipboard(context, summaryText)
        Toast.makeText(
            context,
            "Không tìm thấy ứng dụng chia sẻ, đã sao chép vào clipboard!",
            Toast.LENGTH_SHORT
        ).show()
    }
}

/**
 * Rút gọn nhãn tháng (ví dụ `"Tháng 11/2026"` thành `"T11/2026"`, giữ nguyên `"Tất cả"`)
 * để hiển thị gọn trên chip chọn kỳ ở thanh tiêu đề.
 */
private fun compactMonthChipLabel(monthLabel: String): String {
    // Giữ nguyên nhãn "Tất cả", còn dạng "Tháng MM/YYYY" thì rút gọn thành "TMM/YYYY"
    if (monthLabel.equals("Tất cả", ignoreCase = true)) return "Tất cả"
    val stripped = monthLabel.removePrefix("Tháng ").trim()
    return if (stripped.contains("/")) "T$stripped" else monthLabel
}

/**
 * Định dạng trị tuyệt đối của giá trị phần trăm với tối đa 1 chữ số thập phân dùng dấu phẩy
 * (bỏ phần thập phân nếu là số nguyên).
 */
private fun formatPercent(value: Float): String {
    // Làm tròn trị tuyệt đối tới 1 chữ số thập phân, bỏ phần lẻ nếu nguyên và dùng dấu phẩy
    val rounded = (abs(value) * 10f).roundToInt() / 10f
    return if (rounded % 1f == 0f) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", rounded).replace('.', ',')
    }
}

/**
 * Định dạng tỷ lệ biến động so với tháng trước thành chuỗi nhãn đầy đủ kèm mũi tên tăng/giảm,
 * hoặc trả về `null` nếu không có dữ liệu so sánh.
 */
private fun formatComparisonBadgeText(comparisonPercent: Float?): String? {
    // Trả về null khi chưa có phần trăm, ngược lại ghép mũi tên tăng/giảm cùng mô tả kỳ trước
    if (comparisonPercent == null) return null
    val formatted = formatPercent(comparisonPercent)
    return when {
        comparisonPercent < 0f -> "↓ $formatted% so với tháng trước"
        comparisonPercent > 0f -> "↑ $formatted% so với tháng trước"
        else -> "0% so với tháng trước"
    }
}

/**
 * Định dạng tỷ lệ biến động thành chuỗi ngắn gọn kèm mũi tên (ví dụ `"↓ 12,5%"`)
 * để hiển thị ở dòng phụ thẻ KPI Tổng chi, hoặc trả về `null`.
 */
private fun formatCompactDelta(comparisonPercent: Float?): String? {
    // Định dạng gọn mức thay đổi phần trăm kèm mũi tên để hiển thị ở thẻ KPI Tổng chi
    if (comparisonPercent == null) return null
    val formatted = formatPercent(comparisonPercent)
    return when {
        comparisonPercent < 0f -> "↓ $formatted%"
        comparisonPercent > 0f -> "↑ $formatted%"
        else -> "0%"
    }
}

/**
 * Lọc lấy toàn bộ chữ số trong chuỗi tiền tệ đã định dạng và chuyển đổi sang kiểu `Long`
 * (trả về `0L` nếu không phân tích được).
 */
private fun parseDigitsAmount(formatted: String): Long {
    // Lọc bỏ ký tự định dạng, giữ lại chữ số và chuyển sang kiểu Long (mặc định 0L nếu lỗi)
    val digits = formatted.filter { it.isDigit() }
    return digits.toLongOrNull() ?: 0L
}

/**
 * Tạo chuỗi dữ liệu xu hướng dự phòng gồm 5 kỳ gần nhất kết thúc ở [activeMonthLabel]
 * dựa trên [currentTotal] khi chưa có dữ liệu xu hướng thực tế nhiều tháng.
 */
private fun buildSmartFallbackTrend(
    currentTotal: Long,
    activeMonthLabel: String
): List<Pair<String, Long>> {
    // Tách số tháng từ nhãn kỳ báo cáo và sinh danh sách nhãn 5 tháng liên tiếp kết thúc ở kỳ hiện tại
    val currentMonthNum = activeMonthLabel
        .removePrefix("Tháng ")
        .substringBefore("/")
        .trim()
        .toIntOrNull()
        ?.coerceIn(1, 12) ?: 11

    val labels = (4 downTo 0).map { offset ->
        val m = ((currentMonthNum - 1 - offset + 12) % 12) + 1
        "T$m"
    }

    // Trả về 5 mốc 0 đ nếu chưa có chi tiêu; ngược lại nội suy 4 kỳ trước theo hệ số mẫu làm tròn nghìn đồng
    if (currentTotal <= 0L) {
        return labels.map { it to 0L }
    }

    val multipliers = listOf(0.62f, 0.85f, 0.74f, 1.14f, 1.0f)
    return labels.mapIndexed { idx, label ->
        val amount = if (idx == labels.lastIndex) {
            currentTotal
        } else {
            ((currentTotal * multipliers[idx]) / 1000f).roundToInt() * 1000L
        }
        label to amount
    }
}

/**
 * Tạo danh sách dữ liệu phân bổ danh mục mẫu dùng làm dữ liệu dự phòng hoặc xem trước
 * cho biểu đồ Donut khi danh sách truyền vào rỗng.
 */
private fun buildDefaultPreviewCategories(): List<CategoryReportItem> {
    // Tạo 4 hạng mục chi tiêu mẫu kèm số tiền, tỷ lệ, góc quét và màu Spendly mặc định
    return listOf(
        CategoryReportItem(
            category = ExpenseCategory.OTHER,
            categoryName = "Khác",
            amount = 850_000L,
            amountFormatted = "850k",
            percentage = 56.3f,
            sweepAngle = 56.3f * 3.6f,
            color = SpendlyLavender
        ),
        CategoryReportItem(
            category = ExpenseCategory.HOUSING,
            categoryName = "Nhà ở",
            amount = 330_000L,
            amountFormatted = "330k",
            percentage = 21.9f,
            sweepAngle = 21.9f * 3.6f,
            color = SpendlyMintDeep
        ),
        CategoryReportItem(
            category = ExpenseCategory.FOOD,
            categoryName = "Ăn uống",
            amount = 185_000L,
            amountFormatted = "185k",
            percentage = 12.2f,
            sweepAngle = 12.2f * 3.6f,
            color = SpendlySky
        ),
        CategoryReportItem(
            category = ExpenseCategory.TRANSPORT,
            categoryName = "Di chuyển",
            amount = 145_000L,
            amountFormatted = "145k",
            percentage = 9.6f,
            sweepAngle = 9.6f * 3.6f,
            color = SpendlyAmber
        )
    )
}

/**
 * Tạo danh sách chi tiêu theo thành viên mẫu dùng làm dữ liệu dự phòng hoặc xem trước
 * cho biểu đồ cột khi chưa truyền dữ liệu thật.
 */
private fun buildDefaultPreviewMembers(): List<MemberReportItem> {
    // Tạo danh sách 4 thành viên mẫu kèm tổng chi và tỷ lệ chiều cao cột mặc định
    return listOf(
        MemberReportItem("1", "Lê Văn Hùng", "Hùng", 850_000L, "850k", 1.0f),
        MemberReportItem("2", "Lý Việt Linh", "Linh", 330_000L, "330k", 0.39f),
        MemberReportItem("4", "Lê Trung Bình", "Bình", 185_000L, "185k", 0.22f),
        MemberReportItem("3", "Nguyễn Phan Tấn Đạt", "Đạt", 145_000L, "145k", 0.17f)
    )
}

// ====================== PREVIEW ======================

/**
 * Xem trước màn hình Báo cáo & Thống kê ở chế độ giao diện sáng (Light Mode)
 * với dữ liệu xu hướng 5 tháng và mức giảm -12,5%.
 */
@Preview(
    name = "14 · Báo cáo & Thống kê (Spendly Light)",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun FinancialReportScreenPreview() {
    // Dựng bản xem trước màn hình báo cáo giao diện sáng với dữ liệu xu hướng giảm -12,5%
    Nhoms8Theme {
        FinancialReportScreen(
            monthlyTrendPoints = listOf(
                "T7" to 920_000L,
                "T8" to 1_280_000L,
                "T9" to 1_100_000L,
                "T10" to 1_725_000L,
                "T11" to 1_510_000L
            ),
            monthComparisonPercent = -12.5f
        )
    }
}

/**
 * Xem trước màn hình Báo cáo & Thống kê ở chế độ giao diện tối (Dark Mode)
 * với xu hướng tăng +8,4% và hiển thị thanh điều hướng dưới.
 */
@Preview(
    name = "14b · Báo cáo & Thống kê (Dark Mode)",
    showBackground = true,
    widthDp = 412,
    heightDp = 960
)
@Composable
private fun FinancialReportDarkPreview() {
    // Dựng bản xem trước màn hình báo cáo giao diện tối với xu hướng tăng +8,4% và thanh điều hướng đáy
    SpendlyTheme(darkTheme = true) {
        FinancialReportScreen(
            monthlyTrendPoints = listOf(
                "T7" to 920_000L,
                "T8" to 1_280_000L,
                "T9" to 1_100_000L,
                "T10" to 1_725_000L,
                "T11" to 1_510_000L
            ),
            monthComparisonPercent = 8.4f,
            showBottomBar = true
        )
    }
}
