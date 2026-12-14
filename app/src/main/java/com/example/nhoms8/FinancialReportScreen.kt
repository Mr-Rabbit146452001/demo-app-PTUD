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
    val colors = MaterialTheme.spendlyColors
    val hazeState = rememberHazeState()
    val context = LocalContext.current
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    // Khởi tạo các trạng thái giao diện: kỳ đang xem, sheet/dialog/banner và mục đang chọn lọc
    var selectedMonth by rememberSaveable { mutableStateOf(activeMonthLabel) }
    var showMonthSheet by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showComparisonInsight by rememberSaveable { mutableStateOf(false) }
    var selectedCategoryIndex by rememberSaveable { mutableIntStateOf(-1) }
    var selectedNavTab by rememberSaveable { mutableStateOf(BottomNavTab.REPORTS) }

    // Đồng bộ lại tháng đang chọn mỗi khi tham số activeMonthLabel từ ngoài thay đổi
    LaunchedEffect(activeMonthLabel) {
        selectedMonth = activeMonthLabel
    }

    // Đảm bảo kỳ đang chọn luôn nằm trong danh sách các tháng có thể lựa chọn
    val resolvedMonths = remember(availableMonths, selectedMonth) {
        if (selectedMonth in availableMonths) availableMonths else listOf(selectedMonth) + availableMonths
    }

    // Tính tổng chi tiêu từ danh mục, hoặc tách số từ chuỗi tổng chi khi chưa có dữ liệu danh mục
    val parsedTotalSpent = remember(categoryBreakdown, totalSpentFormatted) {
        val catSum = categoryBreakdown.sumOf { it.amount }
        if (catSum > 0L) catSum else parseDigitsAmount(totalSpentFormatted)
    }

    // Chuẩn hóa màu xanh cũ sang bảng màu Spendly mới hoặc dùng danh mục mẫu nếu có tổng chi dương
    val resolvedCategories = remember(categoryBreakdown, parsedTotalSpent) {
        when {
            categoryBreakdown.isNotEmpty() -> {
                categoryBreakdown.map { item ->
                    val mappedColor = LegacyGreenColorMap[item.color] ?: item.color
                    if (mappedColor == item.color) item else item.copy(color = mappedColor)
                }
            }
            parsedTotalSpent > 0L -> buildDefaultPreviewCategories()
            else -> emptyList()
        }
    }

    // Ưu tiên danh sách thành viên truyền vào, nếu rỗng nhưng có phát sinh chi thì dùng dữ liệu mẫu
    val resolvedMembers = remember(memberBreakdown, parsedTotalSpent) {
        when {
            memberBreakdown.isNotEmpty() -> memberBreakdown
            parsedTotalSpent > 0L -> buildDefaultPreviewMembers()
            else -> emptyList()
        }
    }

    // Dùng chuỗi điểm xu hướng thật nếu có, ngược lại tạo chuỗi xu hướng 5 kỳ dự phòng
    val resolvedTrendPoints = remember(monthlyTrendPoints, parsedTotalSpent, selectedMonth) {
        if (monthlyTrendPoints.isNotEmpty()) {
            monthlyTrendPoints
        } else {
            buildSmartFallbackTrend(parsedTotalSpent, selectedMonth)
        }
    }

    // Mặc định chọn mốc cuối cùng trên biểu đồ đường khi bộ dữ liệu xu hướng thay đổi
    var selectedTrendIndex by remember(resolvedTrendPoints) {
        mutableIntStateOf((resolvedTrendPoints.size - 1).coerceAtLeast(0))
    }

    // Tính tỷ lệ biến động chi tiêu so với kỳ liền trước nếu bên gọi chưa truyền sẵn
    val effectiveComparisonPercent = remember(monthComparisonPercent, resolvedTrendPoints) {
        when {
            monthComparisonPercent != null -> monthComparisonPercent
            resolvedTrendPoints.size >= 2 -> {
                val prev = resolvedTrendPoints[resolvedTrendPoints.size - 2].second
                val curr = resolvedTrendPoints.last().second
                if (prev > 0L) {
                    ((curr - prev).toFloat() / prev.toFloat()) * 100f
                } else {
                    null
                }
            }
            else -> null
        }
    }

    // Định dạng văn bản nhãn so sánh tháng trước để dùng cho badge, hero card và báo cáo xuất
    val comparisonText = remember(effectiveComparisonPercent) {
        formatComparisonBadgeText(effectiveComparisonPercent)
    }

    // Xử lý quay lại: dùng backDispatcher hệ thống nếu không truyền callback onBackClicked tùy chỉnh
    val handleBack: () -> Unit = {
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
                        onFilterMonthClicked()
                        showMonthSheet = true
                    },
                    onExportClick = {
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
                    Text(
                        text = groupSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    ComparisonPillBadge(
                        comparisonPercent = effectiveComparisonPercent,
                        label = comparisonText ?: "So sánh kỳ trước",
                        onClick = {
                            showComparisonInsight = !showComparisonInsight
                            onCompareMonthClicked()
                        }
                    )
                }

                // Khung nhận xét đối chiếu kỳ trước xuất hiện mượt khi người dùng bật xem chi tiết
                AnimatedVisibility(visible = showComparisonInsight) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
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

                    Text(
                        text = totalSpentFormatted,
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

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

                    val isNegativeBalance = totalBalanceText.trim().startsWith("-")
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

                Spacer(modifier = Modifier.height(if (showBottomBar) 20.dp else 32.dp))
            }

            // Hiển thị thanh điều hướng đáy dạng kính mờ khi màn hình chạy ở chế độ có bottom bar
            if (showBottomBar) {
                ReportLegacyGlassBottomBar(
                    selectedTab = selectedNavTab,
                    hazeState = hazeState,
                    onTabSelected = { tab ->
                        selectedNavTab = tab
                        onNavTabSelected(tab)
                    }
                )
            }
        }
    }

    // Bảng trượt chọn kỳ báo cáo (ModalBottomSheet) cho phép chuyển tháng xem thống kê
    if (showMonthSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMonthSheet = false },
            sheetState = sheetState,
            shape = SpendlyShapeTokens.BottomSheet,
            containerColor = colors.surfaceElevated,
            contentColor = colors.textPrimary,
            dragHandle = {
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

                resolvedMonths.forEach { month ->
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
                                selectedMonth = month
                                onMonthSelected(month)
                                showMonthSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = month,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) colors.deepLavender else colors.textPrimary
                        )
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
        val exportScope = rememberCoroutineScope()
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
                if (isExportingPdf) return@ExportReportPreviewDialog
                exportScope.launch {
                    isExportingPdf = true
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
                    isExportingPdf = false
                    exportResult.onSuccess { exported ->
                        Toast.makeText(
                            context,
                            "Đã xuất PDF: ${exported.displayLocation}",
                            Toast.LENGTH_LONG
                        ).show()
                        openExportedPdf(context, exported.uri)
                    }.onFailure { err ->
                        Toast.makeText(
                            context,
                            "Xuất file PDF thất bại: ${err.message ?: "Không xác định"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onShareClicked = { summaryText ->
                shareReportViaAndroidSheet(context, selectedMonth, summaryText)
            },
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
    val colors = MaterialTheme.spendlyColors
    val activeCategories = remember(categories) {
        categories.filter { it.sweepAngle > 0f || it.amount > 0L }
    }
    val safeSelectedIndex = if (selectedIndex in activeCategories.indices) selectedIndex else -1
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
                Text(
                    text = "Chi theo danh mục",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 20.dp.toPx()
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
                Box(
                    modifier = Modifier.size(138.dp),
                    contentAlignment = Alignment.Center
                ) {
                    InteractiveDonutChartCanvas(
                        modifier = Modifier.fillMaxSize(),
                        categories = activeCategories,
                        selectedIndex = safeSelectedIndex,
                        onSliceTapped = onCategorySelected
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    ) {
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

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeCategories.forEachIndexed { index, item ->
                        val isSelected = index == safeSelectedIndex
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
    val gapDegrees = if (categories.size > 1) 7f else 0f
    val totalRawSweep = categories.sumOf { it.sweepAngle.toDouble() }.toFloat().coerceAtLeast(1f)
    val sliceAngles = remember(categories) {
        var cursor = -90f
        categories.map { item ->
            val normalizedSweep = (item.sweepAngle / totalRawSweep) * 360f
            val start = cursor
            cursor += normalizedSweep
            start to normalizedSweep
        }
    }

    // Tạo hiệu ứng mở rộng độ dày nét mượt mà cho lát cắt đang được chọn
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
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = offset.x - center.x
                val dy = offset.y - center.y
                val radius = minOf(size.width, size.height) / 2f
                val dist = hypot(dx, dy)
                if (dist in (radius * 0.35f)..(radius * 1.05f)) {
                    var angle = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
                    if (angle < -90f) angle += 360f
                    val hitIndex = sliceAngles.indexOfFirst { (start, sweep) ->
                        angle >= start && angle <= start + sweep
                    }
                    if (hitIndex >= 0) {
                        onSliceTapped(hitIndex)
                    }
                }
            }
        }
    ) {
        // Tính khung vẽ nội tiếp để tránh cắt viền khi nét phóng to; vẽ tròn 360 độ nếu chỉ có 1 danh mục
        val baseStrokePx = 19.dp.toPx()
        val inset = 26.dp.toPx() / 2f
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val arcOffset = Offset(inset, inset)

        if (categories.size == 1) {
            val item = categories.first()
            val strokePx = animatedStrokes.firstOrNull()?.dp?.toPx() ?: baseStrokePx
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
            val item = categories[index]
            val isDimmed = selectedIndex != -1 && selectedIndex != index
            val effectiveAlpha = if (isDimmed) 0.32f else 1f
            val strokePx = animatedStrokes.getOrElse(index) { 19f }.dp.toPx()
            val adjustedSweep = (rawSweep - gapDegrees).coerceAtLeast(3f)
            val adjustedStart = startAngle + gapDegrees / 2f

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
    val colors = MaterialTheme.spendlyColors
    val hasValues = points.any { it.second > 0L }
    val safeIndex = selectedIndex.coerceIn(0, (points.size - 1).coerceAtLeast(0))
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
            val maxAmount = points.maxOf { it.second }.coerceAtLeast(1L)
            val dividerColor = colors.divider.copy(alpha = 0.55f)
            val lineStart = colors.primaryLavender
            val lineMid = colors.indigo
            val lineEnd = colors.sky
            val nodeRing = colors.surface

            // Canvas vẽ đường cong xu hướng mượt, vùng phủ gradient và nhận diện chạm chọn điểm gần nhất
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .pointerInput(points) {
                        detectTapGestures { tapOffset ->
                            val horizontalPad = 14.dp.toPx()
                            val usableW = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
                            val step = usableW / (points.size - 1).coerceAtLeast(1)
                            val tappedIdx = ((tapOffset.x - horizontalPad) / step)
                                .roundToInt()
                                .coerceIn(0, points.lastIndex)
                            onPointSelected(tappedIdx)
                        }
                    }
            ) {
                val horizontalPad = 14.dp.toPx()
                val topPad = 14.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val chartW = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                // Horizontal reference gridlines
                // Vẽ 3 đường lưới tham chiếu ngang (đỉnh, giữa và đáy đồ thị)
                for (i in 0..2) {
                    val y = topPad + (chartH * i / 2f)
                    drawLine(
                        color = dividerColor,
                        start = Offset(horizontalPad, y),
                        end = Offset(size.width - horizontalPad, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Quy đổi danh sách số tiền từng tháng sang tọa độ điểm (x, y) trên Canvas
                val coords = points.mapIndexed { index, (_, value) ->
                    val x = horizontalPad + (chartW * index / (points.size - 1).coerceAtLeast(1))
                    val ratio = (value.toFloat() / maxAmount.toFloat()).coerceIn(0f, 1f)
                    val y = topPad + chartH * (1f - ratio)
                    Offset(x, y)
                }

                // Tạo đường cong cubic Bezier nối mượt các điểm và vùng khép kín bên dưới để tô gradient
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }

                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, topPad + chartH)
                    lineTo(coords.first().x, topPad + chartH)
                    close()
                }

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
                    val isFocused = index == safeIndex
                    if (isFocused) {
                        drawCircle(
                            color = lineStart.copy(alpha = 0.22f),
                            radius = 10.dp.toPx(),
                            center = pt
                        )
                    }
                    drawCircle(
                        color = nodeRing,
                        radius = if (isFocused) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = pt
                    )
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
                    val isSelected = index == safeIndex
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
            val maxAmount = members.maxOf { it.amount }
            val barScrollModifier = if (members.size > 5) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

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
                    val isTopSpender = (maxAmount > 0L && item.amount == maxAmount) ||
                        (maxAmount == 0L && index == 0)
                    val barBrush = if (isTopSpender && item.amount > 0L) {
                        Brush.verticalGradient(listOf(colors.primaryLavender, colors.indigo))
                    } else {
                        Brush.verticalGradient(listOf(colors.mint, colors.sky.copy(alpha = 0.85f)))
                    }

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
    val colors = MaterialTheme.spendlyColors
    val animatedRatio by animateFloatAsState(
        targetValue = heightRatio.coerceIn(0.08f, 1.0f),
        animationSpec = tween(durationMillis = 360),
        label = "member_bar_$name"
    )
    val maxBarHeight = 88.dp

    // Sắp xếp dọc gồm nhãn số tiền trên đỉnh, thanh cột bo góc chuyển sắc và tên viết tắt bên dưới
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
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
    val colors = MaterialTheme.spendlyColors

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
                    SummaryMetricRow("Tổng thu", totalIncomeText, colors.mintDeep)
                    SummaryMetricRow("Tổng chi", "$totalSpentFormatted ($totalExpenseText)", colors.coralDeep)
                    SummaryMetricRow("Số dư quỹ", totalBalanceText, colors.deepLavender)
                    if (!comparisonText.isNullOrBlank()) {
                        SummaryMetricRow("Xu hướng", comparisonText, colors.textMuted)
                    }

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
                            .weight(1.22f)
                            .height(44.dp)
                            .clip(SpendlyShapeTokens.Pill)
                            .background(
                                color = colors.lavenderContainer.copy(alpha = if (colors.isDark) 0.25f else 0.45f),
                                shape = SpendlyShapeTokens.Pill
                            )
                            .border(
                                width = 1.25.dp,
                                color = colors.primaryLavender.copy(alpha = 0.65f),
                                shape = SpendlyShapeTokens.Pill
                            )
                            .clickable(
                                enabled = !isExportingPdf,
                                role = Role.Button,
                                onClick = onExportPdfClicked
                            )
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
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
    val activeCats = categories.filter { it.amount > 0L || it.percentage > 0f }
    val now = Date()
    val exportedAt = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(now)
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(now)
    val receiptCode = "SP-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault()).format(now)}"
    val reportTypeLabel = groupTitle.trim().ifBlank { "Báo cáo tài chính" }

    // Thiết lập kích thước tờ biên lai (khổ giấy cuộn 380pt, chiều cao tự khớp nội dung)
    val pageWidth = 380
    val outerMargin = 14f
    val toothW = 11f
    val toothH = 6f
    val paperLeft = outerMargin
    val paperRight = pageWidth - outerMargin // 366f -> rộng 352f = 32 răng cưa chuẩn
    val paperTop = outerMargin + toothH
    val contentLeft = paperLeft + 20f
    val contentRight = paperRight - 20f
    val contentWidth = contentRight - contentLeft
    val centerX = pageWidth / 2f

    // Tính chính xác tổng chiều cao tờ biên lai trước khi khởi tạo trang PDF
    val trendText = comparisonText?.takeIf { it.isNotBlank() }
    var estimatedY = paperTop + 18f
    estimatedY += 116f // Đầu biên lai (huy hiệu + thương hiệu + tiêu đề + đường nét đứt)
    estimatedY += 86f // Khối thông tin mã biên lai (4 dòng + đường nét đứt)
    estimatedY += if (trendText != null) 170f else 144f // Số tiền chính + xu hướng + khung thu/chi/số dư + nét đứt
    if (activeCats.isNotEmpty()) {
        estimatedY += 182f + activeCats.size * 22f // Biểu đồ tròn + chú giải + bảng chi tiết danh mục + nét đứt
    }
    if (members.isNotEmpty()) {
        estimatedY += 54f + members.size * 22f + if (highestSpenderNote.isNotBlank()) 24f else 0f
    }
    estimatedY += 114f // Chân biên lai (mã vạch + mã số + lời cảm ơn)
    val paperBottom = estimatedY + 8f
    val pageHeight = (paperBottom + toothH + outerMargin).toInt().coerceAtLeast(520)

    val document = PdfDocument()
    val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
    val canvas = page.canvas

    // Định nghĩa bộ bút vẽ (Paint) cho biên lai
    val paintBackdrop = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#F2EEF9")
        style = Paint.Style.FILL
    }
    val paintPaper = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val paintPaperBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#DDD5EC")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    val paintBadgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6B4FB3")
        style = Paint.Style.FILL
    }
    val paintCheckmark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val paintBrand = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6B4FB3")
        textSize = 17f
        letterSpacing = 0.14f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val paintReceiptTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 10.5f
        letterSpacing = 0.05f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val paintSubCenter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6D677E")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    val paintDashedLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#CFC7E0")
        style = Paint.Style.STROKE
        strokeWidth = 1f
        pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
    }
    val paintSolidLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#E4DDF2")
        style = Paint.Style.STROKE
        strokeWidth = 0.9f
    }
    val paintDoubleLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6B4FB3")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    val paintMetaLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#736C85")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    val paintMetaValue = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    val paintMetaValueSans = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    val paintHeroCaption = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6D677E")
        textSize = 9f
        letterSpacing = 0.08f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val paintHeroAmount = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 23f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val paintSection = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#302B3D")
        textSize = 10f
        letterSpacing = 0.05f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val paintColHead = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#8A839E")
        textSize = 8.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val paintItemLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#302B3D")
        textSize = 10f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    val paintItemRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        textSize = 10f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    val paintItemPct = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#736C85")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.RIGHT
    }
    val paintBarcode = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#241F31")
        style = Paint.Style.FILL
    }
    val paintSerial = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#5C566E")
        textSize = 9f
        letterSpacing = 0.14f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    val paintThanks = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#302B3D")
        textSize = 10f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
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
        if (paint.measureText(text) <= maxWidth) return text
        val suffix = "..."
        val targetWidth = (maxWidth - paint.measureText(suffix)).coerceAtLeast(10f)
        val count = paint.breakText(text, true, targetWidth, null)
        return text.take(count.coerceAtLeast(1)).trimEnd() + suffix
    }

    /**
     * Kẻ đường nét đứt ngang mô phỏng đường phân vùng trên giấy biên lai in nhiệt.
     */
    fun drawDashedDivider(y: Float) {
        // Dùng Android Path thay vì drawLine để DashPathEffect hiển thị chuẩn xác trên PDF Canvas
        val linePath = android.graphics.Path().apply {
            moveTo(contentLeft, y)
            lineTo(contentRight, y)
        }
        canvas.drawPath(linePath, paintDashedLine)
    }

    /**
     * Vẽ mã vạch vector mô phỏng chuẩn biên lai từ chuỗi mã biên lai.
     */
    fun drawReceiptBarcode(code: String, topY: Float, barHeight: Float) {
        // Sinh các vạch dọc đen/trắng nhất quán theo từng ký tự trong mã biên lai
        val totalBarWidth = 220f
        val startX = centerX - totalBarWidth / 2f
        val endX = centerX + totalBarWidth / 2f
        var x = startX

        // Cụm vạch mở đầu chuẩn hóa đơn
        canvas.drawRect(x, topY, x + 2.2f, topY + barHeight, paintBarcode)
        x += 4.2f
        canvas.drawRect(x, topY, x + 1.2f, topY + barHeight, paintBarcode)
        x += 3.6f

        val patternSource = "$code-SPENDLY"
        var index = 0
        while (x < endX - 10f) {
            val ch = patternSource[index % patternSource.length].code
            val bits = (ch * 31 + index * 17)
            val barW = when (bits and 3) {
                0 -> 1.1f
                1 -> 2.1f
                2 -> 2.9f
                else -> 1.5f
            }
            val gapW = when ((bits shr 2) and 3) {
                0 -> 1.5f
                1 -> 2.3f
                2 -> 1.2f
                else -> 2.8f
            }
            if (x + barW <= endX - 8f) {
                canvas.drawRect(x, topY, x + barW, topY + barHeight, paintBarcode)
            }
            x += barW + gapW
            index++
        }

        // Cụm vạch kết thúc chuẩn hóa đơn
        canvas.drawRect(endX - 6.4f, topY, endX - 5.2f, topY + barHeight, paintBarcode)
        canvas.drawRect(endX - 3.2f, topY, endX - 1.0f, topY + barHeight, paintBarcode)
    }

    try {
        // 0. Vẽ nền xám-tím nhạt và tờ giấy biên lai trắng có răng cưa xé giấy trên/dưới
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), paintBackdrop)

        val receiptPath = android.graphics.Path().apply {
            moveTo(paperLeft, paperTop)
            // Cạnh răng cưa phía trên
            var tx = paperLeft
            while (tx < paperRight - 0.5f) {
                val midX = (tx + toothW / 2f).coerceAtMost(paperRight)
                val nextX = (tx + toothW).coerceAtMost(paperRight)
                lineTo(midX, paperTop - toothH)
                lineTo(nextX, paperTop)
                tx = nextX
            }
            // Cạnh phải
            lineTo(paperRight, paperBottom)
            // Cạnh răng cưa phía dưới
            var bx = paperRight
            while (bx > paperLeft + 0.5f) {
                val midX = (bx - toothW / 2f).coerceAtLeast(paperLeft)
                val nextX = (bx - toothW).coerceAtLeast(paperLeft)
                lineTo(midX, paperBottom + toothH)
                lineTo(nextX, paperBottom)
                bx = nextX
            }
            close()
        }
        canvas.drawPath(receiptPath, paintPaper)
        canvas.drawPath(receiptPath, paintPaperBorder)

        var cursorY = paperTop + 18f

        // 1. Đầu biên lai (Huy hiệu xác nhận, thương hiệu SPENDLY, tiêu đề & tên quỹ)
        val badgeRadius = 17f
        val badgeCy = cursorY + badgeRadius
        canvas.drawCircle(centerX, badgeCy, badgeRadius, paintBadgeBg)
        val checkPath = android.graphics.Path().apply {
            moveTo(centerX - 6.5f, badgeCy + 0.5f)
            lineTo(centerX - 1.5f, badgeCy + 5.5f)
            lineTo(centerX + 7.5f, badgeCy - 5.0f)
        }
        canvas.drawPath(checkPath, paintCheckmark)
        cursorY += 50f

        canvas.drawText("SPENDLY", centerX, cursorY, paintBrand)
        cursorY += 18f
        canvas.drawText("BIÊN LAI BÁO CÁO TÀI CHÍNH", centerX, cursorY, paintReceiptTitle)
        cursorY += 15f
        canvas.drawText(ellipsize(groupSubtitle, paintSubCenter, contentWidth), centerX, cursorY, paintSubCenter)
        cursorY += 15f
        drawDashedDivider(cursorY)
        cursorY += 18f

        // 2. Khối thông tin mã biên lai (kiểu hóa đơn ngân hàng / POS)
        val metaRows = listOf(
            Triple("Mã biên lai", "#$receiptCode", true),
            Triple("Ngày lập", exportedAt, false),
            Triple("Kỳ báo cáo", activeMonth, false),
            Triple("Loại chứng từ", reportTypeLabel, false)
        )
        metaRows.forEach { (label, value, useMono) ->
            val valuePaint = if (useMono) paintMetaValue else paintMetaValueSans
            canvas.drawText(label, contentLeft, cursorY, paintMetaLabel)
            canvas.drawText(ellipsize(value, valuePaint, contentWidth * 0.62f), contentRight, cursorY, valuePaint)
            cursorY += 17f
        }
        cursorY += 2f
        drawDashedDivider(cursorY)
        cursorY += 18f

        // 3. Khối số tiền chính nổi bật + xu hướng + tóm tắt thu/chi/số dư
        canvas.drawText("TỔNG CHI TIÊU TRONG KỲ", centerX, cursorY, paintHeroCaption)
        cursorY += 26f
        canvas.drawText(ellipsize(totalSpentFormatted, paintHeroAmount, contentWidth), centerX, cursorY, paintHeroAmount)
        cursorY += 10f

        if (trendText != null) {
            val isDown = trendText.contains("↓")
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor(if (isDown) "#E1F5EE" else "#FCE8E8")
            }
            val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor(if (isDown) "#2E8B6E" else "#D95B5B")
                textSize = 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val safeTrend = ellipsize(trendText, pillTextPaint, contentWidth - 24f)
            val pillW = (pillTextPaint.measureText(safeTrend) + 22f).coerceAtMost(contentWidth)
            val pillRect = RectF(centerX - pillW / 2f, cursorY, centerX + pillW / 2f, cursorY + 18f)
            canvas.drawRoundRect(pillRect, 9f, 9f, pillBg)
            canvas.drawText(safeTrend, centerX, cursorY + 12.2f, pillTextPaint)
            cursorY += 26f
        } else {
            cursorY += 6f
        }

        // Khung tóm tắt 3 dòng Thu vào / Chi ra / Số dư quỹ
        val summaryBoxBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FAF8FE")
            style = Paint.Style.FILL
        }
        val summaryRect = RectF(contentLeft, cursorY, contentRight, cursorY + 66f)
        canvas.drawRoundRect(summaryRect, 8f, 8f, summaryBoxBg)
        canvas.drawRoundRect(summaryRect, 8f, 8f, paintSolidLine)

        val summaryEntries = listOf(
            Triple("Tổng thu vào", totalIncomeText, "#2E8B6E"),
            Triple("Tổng chi ra", "$totalSpentFormatted ($totalExpenseText)", "#D95B5B"),
            Triple("Số dư quỹ còn lại", totalBalanceText, "#6B4FB3")
        )
        var sY = cursorY + 18f
        summaryEntries.forEach { (label, value, hexColor) ->
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor(hexColor)
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(label, contentLeft + 10f, sY, paintMetaLabel)
            canvas.drawText(ellipsize(value, valPaint, contentWidth * 0.58f), contentRight - 10f, sY, valPaint)
            sY += 19f
        }
        cursorY += 80f
        drawDashedDivider(cursorY)
        cursorY += 18f

        // 4. Biểu đồ tròn (Donut) + Bảng chi tiết theo danh mục (định dạng 3 cột chuẩn hóa đơn)
        if (activeCats.isNotEmpty()) {
            canvas.drawText("CHI TIẾT THEO DANH MỤC", contentLeft, cursorY, paintSection)
            cursorY += 12f

            // Vẽ khối biểu đồ tròn bên trái và danh sách chú giải màu sắc bên phải
            val chartBlockHeight = 112f
            val donutRadius = 42f
            val donutStroke = 15f
            val donutCx = contentLeft + 54f
            val donutCy = cursorY + chartBlockHeight / 2f
            val donutRect = RectF(
                donutCx - donutRadius,
                donutCy - donutRadius,
                donutCx + donutRadius,
                donutCy + donutRadius
            )

            // Vòng nền nhạt phía sau biểu đồ tròn
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#EFEBF8")
                style = Paint.Style.STROKE
                strokeWidth = donutStroke
            }
            canvas.drawOval(donutRect, trackPaint)

            // Vẽ từng lát cung màu tương ứng với tỷ trọng chi tiêu từng danh mục
            val totalWeight = activeCats.sumOf {
                if (it.sweepAngle > 0f) it.sweepAngle.toDouble() else it.percentage.toDouble()
            }.toFloat().coerceAtLeast(1f)
            val gapDeg = if (activeCats.size > 1) 3f else 0f
            var startAngle = -90f

            activeCats.forEach { cat ->
                val rawWeight = if (cat.sweepAngle > 0f) cat.sweepAngle else cat.percentage
                val fullSweep = (rawWeight / totalWeight) * 360f
                val drawSweep = (fullSweep - gapDeg).coerceAtLeast(if (activeCats.size == 1) 360f else 2f)
                val slicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cat.color.toArgb()
                    style = Paint.Style.STROKE
                    strokeWidth = donutStroke
                    strokeCap = if (activeCats.size == 1) Paint.Cap.BUTT else Paint.Cap.ROUND
                }
                canvas.drawArc(
                    donutRect,
                    startAngle + gapDeg / 2f,
                    drawSweep,
                    false,
                    slicePaint
                )
                startAngle += fullSweep
            }

            // Hiển thị tổng chi rút gọn ở tâm biểu đồ tròn
            val centerAmtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#241F31")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val centerCapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#736C85")
                textSize = 8f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(ellipsize(totalExpenseText, centerAmtPaint, 62f), donutCx, donutCy + 1f, centerAmtPaint)
            canvas.drawText("Tổng chi", donutCx, donutCy + 12f, centerCapPaint)

            // Vẽ chú giải màu sắc bên phải biểu đồ tròn (tối đa 5 dòng để luôn vừa vặn)
            val legendLeft = contentLeft + 118f
            val legendItems = if (activeCats.size <= 5) activeCats else activeCats.take(4)
            val hasMoreLegend = activeCats.size > 5
            val legendRowCount = legendItems.size + if (hasMoreLegend) 1 else 0
            val legendRowH = 18f
            var legendY = donutCy - ((legendRowCount - 1) * legendRowH) / 2f + 3f

            legendItems.forEach { cat ->
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cat.color.toArgb()
                    style = Paint.Style.FILL
                }
                canvas.drawCircle(legendLeft + 4f, legendY - 3.2f, 3.8f, dotPaint)
                canvas.drawText(
                    ellipsize(cat.categoryName, paintMetaLabel, contentRight - legendLeft - 52f),
                    legendLeft + 13f,
                    legendY,
                    paintMetaLabel
                )
                canvas.drawText(
                    "${formatPercent(cat.percentage)}%",
                    contentRight,
                    legendY,
                    paintItemRight
                )
                legendY += legendRowH
            }
            if (hasMoreLegend) {
                val extraCount = activeCats.size - 4
                canvas.drawText("+$extraCount danh mục khác", legendLeft + 13f, legendY, paintMetaLabel)
            }

            cursorY += chartBlockHeight + 14f

            // Bảng kê 3 cột chi tiết từng danh mục kèm chấm màu đồng bộ biểu đồ tròn
            val pctRightX = contentRight - 88f
            val colHeadRight = Paint(paintColHead).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("MỤC CHI", contentLeft, cursorY, paintColHead)
            canvas.drawText("TỶ LỆ", pctRightX, cursorY, colHeadRight)
            canvas.drawText("THÀNH TIỀN", contentRight, cursorY, colHeadRight)
            cursorY += 6f
            canvas.drawLine(contentLeft, cursorY, contentRight, cursorY, paintSolidLine)
            cursorY += 15f

            activeCats.forEach { cat ->
                val pctStr = "${formatPercent(cat.percentage)}%"
                val rowDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cat.color.toArgb()
                    style = Paint.Style.FILL
                }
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
            drawDashedDivider(cursorY - 6f)
            cursorY += 14f
        }

        // 5. Bảng phân bổ chi tiêu theo thành viên
        if (members.isNotEmpty()) {
            canvas.drawText("CHI TIÊU THEO THÀNH VIÊN", contentLeft, cursorY, paintSection)
            cursorY += 16f

            val colHeadRight = Paint(paintColHead).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("THÀNH VIÊN", contentLeft, cursorY, paintColHead)
            canvas.drawText("SỐ TIỀN ĐÃ CHI", contentRight, cursorY, colHeadRight)
            cursorY += 6f
            canvas.drawLine(contentLeft, cursorY, contentRight, cursorY, paintSolidLine)
            cursorY += 15f

            members.forEach { member ->
                canvas.drawText(ellipsize(member.memberName, paintItemLeft, 200f), contentLeft, cursorY, paintItemLeft)
                canvas.drawText(ellipsize(member.amountFormatted, paintItemRight, 100f), contentRight, cursorY, paintItemRight)
                cursorY += 22f
            }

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
        canvas.drawLine(contentLeft, cursorY - 2f, contentRight, cursorY - 2f, paintDoubleLine)
        canvas.drawLine(contentLeft, cursorY + 1.5f, contentRight, cursorY + 1.5f, paintDoubleLine)
        cursorY += 16f

        // 6. Chân biên lai: Mã vạch vector, mã chứng từ và lời cảm ơn
        drawReceiptBarcode(receiptCode, topY = cursorY, barHeight = 34f)
        cursorY += 48f
        canvas.drawText(receiptCode, centerX, cursorY, paintSerial)
        cursorY += 20f
        canvas.drawText("Cảm ơn bạn đã sử dụng Spendly!", centerX, cursorY, paintThanks)
        cursorY += 14f
        canvas.drawText("Biên lai điện tử tạo tự động · Nhóm 08", centerX, cursorY, paintFooterSub)

        document.finishPage(page)

        // Tạo tên file biên lai an toàn không dấu/ký tự đặc biệt
        val safePeriod = activeMonth
            .replace("/", "_")
            .replace(" ", "_")
            .replace(Regex("[^A-Za-z0-9_\\-]"), "")
            .ifBlank { "TatCa" }
        val fileName = "Spendly_BienLai_${safePeriod}_$stamp.pdf"

        // Lưu vào Downloads/Spendly trên Android 10+ qua MediaStore (không cần quyền lưu trữ)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Spendly")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Không thể tạo file trong thư mục Tải xuống")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    document.writeTo(out)
                } ?: throw IllegalStateException("Không thể mở luồng ghi PDF")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                ExportedPdfInfo(uri = uri, displayLocation = "Tải xuống/Spendly/$fileName")
            } catch (writeErr: Throwable) {
                resolver.delete(uri, null, null)
                throw writeErr
            }
        } else {
            // Dự phòng trên Android 9 trở xuống: lưu vào cache/reports/ và cấp URI qua FileProvider
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val pdfFile = File(dir, fileName)
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
            ExportedPdfInfo(uri = uri, displayLocation = fileName)
        }
    } finally {
        document.close()
    }
}

/**
 * Mở file PDF vừa xuất bằng trình xem PDF cài sẵn trên thiết bị;
 * nếu máy chưa có ứng dụng đọc PDF thì mở bảng chia sẻ file PDF dự phòng.
 */
private fun openExportedPdf(context: Context, pdfUri: Uri) {
    // Ưu tiên mở trực tiếp file PDF bằng Intent ACTION_VIEW kèm quyền đọc URI tạm thời
    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(pdfUri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(viewIntent)
    } catch (_: Throwable) {
        // Nếu thiết bị không có trình đọc PDF mặc định thì chuyển sang chia sẻ file PDF
        val sharePdfIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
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
