package com.example.nhoms8

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.nhoms8.core.designsystem.GlassCard
import com.example.nhoms8.core.designsystem.GradientCard
import com.example.nhoms8.core.designsystem.OrganicBackground
import com.example.nhoms8.core.designsystem.spendlyGlassSurface
import com.example.nhoms8.ui.theme.SpendlyIndigo
import com.example.nhoms8.ui.theme.SpendlyLavender
import com.example.nhoms8.ui.theme.SpendlyLavenderDeep
import com.example.nhoms8.ui.theme.SpendlyShapeTokens
import com.example.nhoms8.ui.theme.SpendlyShapeTokens.CardMedium
import com.example.nhoms8.ui.theme.SpendlyShapeTokens.Pill
import com.example.nhoms8.ui.theme.SpendlyTextStyles
import com.example.nhoms8.ui.theme.SpendlyTheme
import com.example.nhoms8.ui.theme.spendlyColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Các Tab của thanh điều hướng đáy (Bottom Navigation)
 */
enum class BottomNavTab {
    HOME,
    HISTORY,
    REPORTS,
    PROFILE
}

/**
 * Dữ liệu đại diện cho 1 giao dịch thu chi gần đây
 */
data class RecentTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountFormatted: String,
    val isIncome: Boolean,
    val iconType: TransactionIconType
)

enum class TransactionIconType {
    GROCERY,
    INTERNET,
    DEPOSIT
}

/**
 * Dữ liệu tóm tắt một quỹ trên màn hình Home V2.
 */
data class HomeFundItem(
    val groupId: String,
    val name: String,
    val balanceFormatted: String,
    val memberCount: Int,
    val transactionCount: Int,
    val budgetRatio: Float
)

/**
 * 07 · Màn hình Tổng quan V2 (Home / Dashboard Screen)
 * Phong cách Spendly Lavender / Organic / Haze 2.1.0 Glassmorphism:
 * 1. Top greeting header + glass notification button
 * 2. Hero GradientCard tối giản hiển thị số dư tài khoản MockBank (VND + quy đổi Token, STK, chủ TK)
 * 3. Lưới 2x2 gồm 4 chức năng lớn GlassCard (Thêm chi, Nạp thu, Đối soát, Báo cáo)
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeScreen(
    userName: String = "Lê Văn Hùng",
    userInitials: String = "VH",
    groupName: String = "Quỹ Chi Tiêu Nhóm 08",
    totalBalance: String = "8.490.000 đ",
    monthLabel: String = "Tháng 11",
    depositedAmount: String = "10.000.000 đ",
    spentAmount: String = "1.510.000 đ",
    recentTransactions: List<RecentTransaction> = emptyList(),
    onNotificationClicked: () -> Unit = {},
    onAddExpenseClicked: () -> Unit = {},
    onTopUpFundClicked: () -> Unit = {},
    onSplitBillClicked: () -> Unit = {},
    onMembersClicked: () -> Unit = {},
    onViewAllTransactionsClicked: () -> Unit = {},
    onTransactionClicked: (RecentTransaction) -> Unit = {},
    onChatbotClicked: () -> Unit = {},
    onNavTabSelected: (BottomNavTab) -> Unit = {},
    showBottomBar: Boolean = true,
    onReportsClicked: () -> Unit = {},
    youOweFormatted: String = "0 đ",
    youAreOwedFormatted: String = "0 đ",
    budgetUsageRatio: Float = 0f,
    fundsList: List<HomeFundItem> = emptyList(),
    aiSuggestionText: String? = null,
    onGroupsClicked: () -> Unit = {},
    onFundClicked: (String) -> Unit = {},
    onSettlementClicked: () -> Unit = {},
    onBudgetsClicked: () -> Unit = {},
    bankAccountNumber: String = "",
    bankOwnerName: String = "",
    bankBalanceVndFormatted: String = "",
    bankTokenBalanceFormatted: String = "",
    isBankLoading: Boolean = false,
    bankErrorMessage: String? = null,
    onRefreshBankClicked: () -> Unit = {},
    onManageBankClicked: () -> Unit = {}
) {
    // Khởi tạo trạng thái kính mờ Haze và 1 Animatable duy nhất chạy thuần trên GPU (0 Recomposition/frame)
    val hazeState = rememberHazeState()
    var selectedTab by remember { mutableStateOf(BottomNavTab.HOME) }
    var launchingTileId by remember { mutableStateOf<String?>(null) }
    val launchProgress = remember { Animatable(0f) }
    val launchScope = rememberCoroutineScope()
    val smoothOutEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    /**
     * Chạy hiệu ứng phóng to nút bấm, đổ bóng mềm và ngả bóng nền thuần GPU rồi gối nhịp chuyển màn liền mạch.
     */
    fun launchFeatureWithEffect(tileId: String, action: () -> Unit) {
        // Bỏ qua nếu đang trong nhịp chuyển màn để tránh bấm trùng
        if (launchingTileId != null) return
        launchingTileId = tileId
        launchScope.launch {
            launchProgress.snapTo(0f)
            // Đẩy hoạt ảnh phóng to - ngả bóng mượt đồng thời kích hoạt điều hướng gối nhịp ở 145ms
            val animJob = launch {
                launchProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = smoothOutEasing)
                )
            }
            delay(145L)
            action()
            animJob.join()
            delay(220L)
            launchProgress.snapTo(0f)
            launchingTileId = null
        }
    }

    // Bố cục toàn màn hình trên nền hữu cơ, gồm lớp ngả bóng vẽ thuần GPU (drawBehind) và vùng nội dung
    OrganicBackground(
        modifier = Modifier.fillMaxSize(),
        hazeState = hazeState
    ) {
        // Lớp ngả bóng tối mềm đọc tiến độ trực tiếp trong pha Draw (không gây Recomposition)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val p = launchProgress.value
                    if (p > 0.001f) {
                        drawRect(color = Color(0xFF140D26).copy(alpha = p * 0.28f))
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // 1. TOP GREETING HEADER (lùi nhẹ & ngả tối thuần GPU trong graphicsLayer)
                Box(
                    modifier = Modifier.graphicsLayer {
                        val p = launchProgress.value
                        alpha = 1f - p * 0.42f
                        val s = 1f - p * 0.025f
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    HomeGreetingHeader(
                        userName = userName,
                        userInitials = userInitials,
                        hazeState = hazeState,
                        onNotificationClicked = onNotificationClicked
                    )
                }

                // 2. HERO MOCKBANK BALANCE CARD (lùi nhẹ & ngả tối thuần GPU trong graphicsLayer)
                Box(
                    modifier = Modifier.graphicsLayer {
                        val p = launchProgress.value
                        alpha = 1f - p * 0.42f
                        val s = 1f - p * 0.025f
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    MockBankHeroBalanceCard(
                        bankAccountNumber = bankAccountNumber,
                        bankOwnerName = bankOwnerName.ifBlank { userName },
                        bankBalanceVndFormatted = bankBalanceVndFormatted,
                        bankTokenBalanceFormatted = bankTokenBalanceFormatted,
                        isLoading = isBankLoading,
                        errorMessage = bankErrorMessage,
                        onManageClicked = onManageBankClicked
                    )
                }

                // 3. FEATURE GRID (2x2 LARGE ACTION TILES WITH SMOOTH GPU ZOOM & SHADOW)
                HomeQuickActionsGrid(
                    hazeState = hazeState,
                    launchingTileId = launchingTileId,
                    launchProgressProvider = { launchProgress.value },
                    onAddExpenseClicked = { launchFeatureWithEffect("expense", onAddExpenseClicked) },
                    onTopUpFundClicked = { launchFeatureWithEffect("income", onTopUpFundClicked) },
                    onSettlementClicked = { launchFeatureWithEffect("settlement", onSettlementClicked) },
                    onReportsClicked = { launchFeatureWithEffect("reports", onReportsClicked) }
                )

                // 4. BOTTOM SPACER FOR OVERLAID 5-TAB SPENDLY BOTTOM BAR
                if (showBottomBar) {
                    Spacer(modifier = Modifier.height(14.dp))
                } else {
                    Spacer(modifier = Modifier.height(108.dp))
                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }

            // Hiển thị thanh điều hướng đáy nội bộ nếu màn hình tự quản lý thanh tab
            if (showBottomBar) {
                HomeLegacyLavenderBottomBar(
                    selectedTab = selectedTab,
                    hazeState = hazeState,
                    onTabSelected = {
                        // Cập nhật tab đang chọn cục bộ và báo sự kiện ra màn hình cha
                        selectedTab = it
                        onNavTabSelected(it)
                    }
                )
            }
        }
    }
}

/**
 * Phần tiêu đề chào mừng đầu trang gồm ảnh đại diện viết tắt, lời chào người dùng và nút thông báo kính mờ.
 */
@Composable
private fun HomeGreetingHeader(
    userName: String,
    userInitials: String,
    hazeState: HazeState,
    onNotificationClicked: () -> Unit
) {
    // Lấy bảng màu theme và tạo dải màu chuyển sắc cho hình đại diện tròn
    val colors = MaterialTheme.spendlyColors
    val avatarGradient = Brush.linearGradient(
        colors = listOf(SpendlyLavender, SpendlyLavenderDeep, SpendlyIndigo)
    )

    // Hàng tiêu đề gồm cụm avatar + lời chào bên trái và nút chuông thông báo bên phải
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cụm ảnh đại diện viết tắt và lời chào người dùng
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(avatarGradient)
                    .border(2.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userInitials,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Xin chào, $userName",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Nút mở màn hình thông báo dạng hình tròn kính mờ
        Box(
            modifier = Modifier
                .size(44.dp)
                .spendlyGlassSurface(
                    hazeState = hazeState,
                    shape = CircleShape,
                    tintColor = colors.glassContainer
                )
                .clickable(role = Role.Button, onClick = onNotificationClicked),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Thông báo",
                tint = colors.textPrimary,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

/**
 * Thẻ số dư MockBank nổi bật dạng chuyển sắc: hiển thị số dư VND/Token có nút ẩn hiện, thông tin chủ tài khoản và nút quản lý/nạp thẻ hoặc mời liên kết khi chưa kết nối.
 */
@Composable
private fun MockBankHeroBalanceCard(
    bankAccountNumber: String,
    bankOwnerName: String,
    bankBalanceVndFormatted: String,
    bankTokenBalanceFormatted: String,
    isLoading: Boolean,
    errorMessage: String?,
    onManageClicked: () -> Unit
) {
    // Kiểm tra trạng thái đã liên kết tài khoản MockBank và lưu cờ ẩn/hiện số dư qua vòng đời
    val isLinked = bankAccountNumber.isNotBlank()
    var isBalanceHidden by rememberSaveable { mutableStateOf(false) }

    // Thẻ chuyển sắc nổi bật cho phép chạm để đi tới màn hình quản lý/liên kết MockBank
    GradientCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SpendlyShapeTokens.CardLarge)
            .clickable(role = Role.Button, onClick = onManageClicked),
        contentPadding = PaddingValues(20.dp)
    ) {
        if (isLinked) {
            // Xác định đã có dữ liệu số dư đồng bộ để quyết định cách hiển thị
            val hasSyncedBalance = bankBalanceVndFormatted.isNotBlank()

            // Header: Icon + tiêu đề MockBank + nút ẩn/hiện số dư
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "Số dư tài khoản MockBank",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Cụm bên phải: vòng xoay tải khi đang đồng bộ và nút đảo trạng thái ẩn/hiện số dư
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = { isBalanceHidden = !isBalanceHidden }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isBalanceHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (isBalanceHidden) "Hiện số dư" else "Ẩn số dư",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Số dư chính (VND làm chữ lớn)
            when {
                isBalanceHidden -> {
                    Text(
                        text = "•••••••• đ",
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                hasSyncedBalance -> {
                    Text(
                        text = bankBalanceVndFormatted,
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                isLoading -> {
                    Text(
                        text = "Đang đồng bộ...",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                else -> {
                    Text(
                        text = "-- đ",
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Dòng quy đổi Token (1 Token = 10 đ) hoặc trạng thái đồng bộ
            when {
                isBalanceHidden -> {
                    Text(
                        text = "≈ •••• Token  ·  1 Token = 10 đ",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                hasSyncedBalance -> {
                    val tokenLabel = bankTokenBalanceFormatted.ifBlank { "0" }
                    Text(
                        text = "≈ $tokenLabel Token  ·  1 Token = 10 đ",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                !errorMessage.isNullOrBlank() -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFFFD6D6),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFE0E0),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                isLoading -> {
                    Text(
                        text = "Đang kết nối máy chủ MockBank...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                else -> {
                    Text(
                        text = "Chạm vào thẻ để kiểm tra số dư MockBank",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Cảnh báo nhẹ nếu làm mới thất bại nhưng vẫn đang hiển thị số dư cũ
            if (hasSyncedBalance && !errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFFFD6D6),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE0E0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Khung thông tin STK & Chủ tài khoản
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SỐ TÀI KHOẢN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White.copy(alpha = 0.76f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "********",
                        style = SpendlyTextStyles.moneySmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(Color.White.copy(alpha = 0.24f))
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHỦ TÀI KHOẢN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White.copy(alpha = 0.76f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = bankOwnerName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nút thao tác: Quản lý / Nạp thẻ
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClick = onManageClicked)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddCard,
                    contentDescription = "Quản lý và nạp thẻ MockBank",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quản lý / Nạp thẻ",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            // Trạng thái chưa liên kết tài khoản MockBank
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
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "Tài khoản MockBank",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(Pill)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), Pill)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Chưa liên kết",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Chưa liên kết ngân hàng",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Liên kết tài khoản MockBank để hiển thị số dư thực tế, nạp thử Token và thanh toán QR nhanh trên Spendly.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Nút kêu gọi hành động điều hướng sang màn hình liên kết tài khoản MockBank
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClick = onManageClicked)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Liên kết tài khoản MockBank",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Lưới 2x2 các chức năng chính trên trang chủ gồm Thêm chi, Nạp thu, Đối soát và Báo cáo.
 */
@Composable
private fun HomeQuickActionsGrid(
    hazeState: HazeState,
    launchingTileId: String?,
    launchProgressProvider: () -> Float,
    onAddExpenseClicked: () -> Unit,
    onTopUpFundClicked: () -> Unit,
    onSettlementClicked: () -> Unit,
    onReportsClicked: () -> Unit
) {
    // Lấy bảng màu theme hiện tại và xác định hàng nào chứa nút đang phóng to để nâng zIndex
    val colors = MaterialTheme.spendlyColors
    val isAnyLaunching = launchingTileId != null
    val row1Launching = launchingTileId == "expense" || launchingTileId == "income"
    val row2Launching = launchingTileId == "settlement" || launchingTileId == "reports"

    // Cột chứa tiêu đề mục và 2 hàng ô chức năng kính mờ dạng lưới 2x2
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Chức năng chính",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier.graphicsLayer {
                alpha = 1f - launchProgressProvider() * 0.42f
            }
        )

        // Hàng 1: Thêm khoản chi mới và Nạp tiền vào quỹ
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(if (row1Launching) 10f else 0f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            QuickActionGlassTile(
                title = "Thêm chi",
                subtitle = "Ghi khoản chi mới",
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                iconTint = colors.coralDeep,
                iconBg = colors.coralContainer,
                hazeState = hazeState,
                isLaunching = launchingTileId == "expense",
                isDimmed = isAnyLaunching && launchingTileId != "expense",
                launchProgressProvider = launchProgressProvider,
                onClick = onAddExpenseClicked,
                modifier = Modifier.weight(1f)
            )
            QuickActionGlassTile(
                title = "Nạp thu",
                subtitle = "Nạp tiền vào quỹ",
                icon = Icons.Rounded.AddCard,
                iconTint = colors.mintDeep,
                iconBg = colors.mintContainer,
                hazeState = hazeState,
                isLaunching = launchingTileId == "income",
                isDimmed = isAnyLaunching && launchingTileId != "income",
                launchProgressProvider = launchProgressProvider,
                onClick = onTopUpFundClicked,
                modifier = Modifier.weight(1f)
            )
        }

        // Hàng 2: Đối soát công nợ và Báo cáo biểu đồ thu chi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(if (row2Launching) 10f else 0f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            QuickActionGlassTile(
                title = "Đối soát",
                subtitle = "Công nợ & thanh toán",
                icon = Icons.Rounded.SwapHoriz,
                iconTint = colors.deepLavender,
                iconBg = colors.lavenderContainer,
                hazeState = hazeState,
                isLaunching = launchingTileId == "settlement",
                isDimmed = isAnyLaunching && launchingTileId != "settlement",
                launchProgressProvider = launchProgressProvider,
                onClick = onSettlementClicked,
                modifier = Modifier.weight(1f)
            )
            QuickActionGlassTile(
                title = "Báo cáo",
                subtitle = "Biểu đồ thu chi",
                icon = Icons.Rounded.BarChart,
                iconTint = colors.sky,
                iconBg = colors.sky.copy(alpha = if (colors.isDark) 0.24f else 0.16f),
                hazeState = hazeState,
                isLaunching = launchingTileId == "reports",
                isDimmed = isAnyLaunching && launchingTileId != "reports",
                launchProgressProvider = launchProgressProvider,
                onClick = onReportsClicked,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Ô chức năng kính mờ có thể bấm gồm biểu tượng nổi bật, tiêu đề và mô tả ngắn,
 * dùng `graphicsLayer` và `drawBehind` đọc tiến độ thuần GPU (không Recomposition) để phóng to và ngả bóng mượt.
 */
@Composable
private fun QuickActionGlassTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    hazeState: HazeState,
    isLaunching: Boolean,
    isDimmed: Boolean,
    launchProgressProvider: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Đọc màu theme và áp dụng biến đổi phóng to + bóng đổ mềm hoàn toàn ở pha Draw/Layer
    val colors = MaterialTheme.spendlyColors

    Box(
        modifier = modifier
            .zIndex(if (isLaunching) 12f else 0f)
            .drawBehind {
                // Vẽ quầng bóng đổ mềm phía dưới thẻ khi nút đang phóng to nổi lên
                if (isLaunching) {
                    val p = launchProgressProvider()
                    if (p > 0.01f) {
                        val corner = 20.dp.toPx()
                        val spread = 6.dp.toPx() * p
                        val offsetY = 12.dp.toPx() * p
                        drawRoundRect(
                            color = Color(0xFF140D26).copy(alpha = 0.22f * p),
                            topLeft = Offset(-spread, offsetY - spread * 0.3f),
                            size = Size(size.width + spread * 2f, size.height + spread * 1.4f),
                            cornerRadius = CornerRadius(corner + spread, corner + spread)
                        )
                        drawRoundRect(
                            color = iconTint.copy(alpha = 0.18f * p),
                            topLeft = Offset(-spread * 0.5f, offsetY * 0.6f),
                            size = Size(size.width + spread, size.height + spread * 0.8f),
                            cornerRadius = CornerRadius(corner, corner)
                        )
                    }
                }
            }
            .graphicsLayer {
                val p = launchProgressProvider()
                when {
                    isLaunching -> {
                        val s = 1f + p * 0.10f
                        scaleX = s
                        scaleY = s
                        translationY = -p * 8.dp.toPx()
                        alpha = 1f
                    }
                    isDimmed -> {
                        val s = 1f - p * 0.04f
                        scaleX = s
                        scaleY = s
                        translationY = 0f
                        alpha = 1f - p * 0.45f
                    }
                    else -> {
                        scaleX = 1f
                        scaleY = 1f
                        translationY = 0f
                        alpha = 1f
                    }
                }
            }
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CardMedium)
                .clickable(role = Role.Button, onClick = onClick),
            hazeState = hazeState,
            shape = CardMedium,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Khung vuông bo góc chứa biểu tượng chức năng phóng to nhẹ thuần GPU khi nhấn mở
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .graphicsLayer {
                            if (isLaunching) {
                                val s = 1f + launchProgressProvider() * 0.10f
                                scaleX = s
                                scaleY = s
                            }
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(32.dp)
                    )
                }
                // Tiêu đề chính và mô tả ngắn căn giữa phía dưới biểu tượng
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Thanh điều hướng đáy kính mờ 4 tab (Trang chủ, Lịch sử, Báo cáo, Cá nhân) dùng khi hiển thị thanh điều hướng nội bộ.
 */
@Composable
private fun HomeLegacyLavenderBottomBar(
    selectedTab: BottomNavTab,
    hazeState: HazeState,
    onTabSelected: (BottomNavTab) -> Unit
) {
    // Lấy bảng màu và hiển thị thanh điều hướng nổi dạng kính mờ gồm 4 tab chính
    val colors = MaterialTheme.spendlyColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
            LegacyBottomTabItem(
                title = "Trang chủ",
                selected = selectedTab == BottomNavTab.HOME,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                onClick = { onTabSelected(BottomNavTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            LegacyBottomTabItem(
                title = "Lịch sử",
                selected = selectedTab == BottomNavTab.HISTORY,
                selectedIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
                unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                onClick = { onTabSelected(BottomNavTab.HISTORY) },
                modifier = Modifier.weight(1f)
            )
            LegacyBottomTabItem(
                title = "Báo cáo",
                selected = selectedTab == BottomNavTab.REPORTS,
                selectedIcon = Icons.Rounded.BarChart,
                unselectedIcon = Icons.Outlined.BarChart,
                onClick = { onTabSelected(BottomNavTab.REPORTS) },
                modifier = Modifier.weight(1f)
            )
            LegacyBottomTabItem(
                title = "Cá nhân",
                selected = selectedTab == BottomNavTab.PROFILE,
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                onClick = { onTabSelected(BottomNavTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Một mục tab trong thanh điều hướng đáy với biểu tượng thay đổi theo trạng thái chọn và nền viên thuốc làm nổi bật.
 */
@Composable
private fun LegacyBottomTabItem(
    title: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Tính màu biểu tượng, màu chữ và nền viên thuốc làm nổi bật khi tab đang được chọn
    val colors = MaterialTheme.spendlyColors
    val activeColor = if (colors.isDark) colors.primaryLavender else colors.deepLavender
    val tint = if (selected) activeColor else colors.textMuted
    val pillBg = if (selected) {
        colors.lavenderContainer.copy(alpha = if (colors.isDark) 0.42f else 0.85f)
    } else {
        Color.Transparent
    }
    val interactionSource = remember { MutableInteractionSource() }

    // Mục tab bấm được không hiệu ứng gợn sóng, gồm biểu tượng trong nền viên thuốc và nhãn tab
    Column(
        modifier = modifier
            .clip(CardMedium)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(Pill)
                .background(pillBg)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = tint,
            maxLines = 1
        )
    }
}

/**
 * Bản xem trước màn hình trang chủ Spendly V2 ở chế độ sáng kèm dữ liệu MockBank và quỹ mẫu.
 */
@Preview(
    name = "07 · Trang chủ Spendly V2 (Light)",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeScreenPreview() {
    // Hiển thị bản xem trước HomeScreen ở chế độ sáng với dữ liệu MockBank, quỹ và giao dịch mẫu
    SpendlyTheme(darkTheme = false) {
        HomeScreen(
            youOweFormatted = "232.500 đ",
            youAreOwedFormatted = "637.500 đ",
            budgetUsageRatio = 0.42f,
            bankAccountNumber = "MB00100024",
            bankOwnerName = "Lê Văn Hùng",
            bankBalanceVndFormatted = "500.000 đ",
            bankTokenBalanceFormatted = "50.000",
            fundsList = listOf(
                HomeFundItem(
                    groupId = "g1",
                    name = "Quỹ Chi Tiêu Nhóm 08",
                    balanceFormatted = "8.490.000 đ",
                    memberCount = 4,
                    transactionCount = 12,
                    budgetRatio = 0.42f
                ),
                HomeFundItem(
                    groupId = "g2",
                    name = "Du Lịch Đà Lạt Cuối Tuần",
                    balanceFormatted = "3.200.000 đ",
                    memberCount = 6,
                    transactionCount = 9,
                    budgetRatio = 0.68f
                )
            ),
            recentTransactions = listOf(
                RecentTransaction(
                    id = "1",
                    title = "Đi chợ nấu lẩu cuối tuần",
                    subtitle = "Hôm nay · Hùng đã trả",
                    amountFormatted = "-480.000 đ",
                    isIncome = false,
                    iconType = TransactionIconType.GROCERY
                ),
                RecentTransaction(
                    id = "2",
                    title = "Nạp quỹ tháng 11",
                    subtitle = "Hôm qua · Việt Linh nạp quỹ",
                    amountFormatted = "+2.500.000 đ",
                    isIncome = true,
                    iconType = TransactionIconType.DEPOSIT
                ),
                RecentTransaction(
                    id = "3",
                    title = "Tiền Internet FPT",
                    subtitle = "2 ngày trước · Đạt đã trả",
                    amountFormatted = "-280.000 đ",
                    isIncome = false,
                    iconType = TransactionIconType.INTERNET
                )
            )
        )
    }
}

/**
 * Bản xem trước màn hình trang chủ Spendly V2 ở chế độ tối.
 */
@Preview(
    name = "07 · Trang chủ Spendly V2 (Dark)",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeScreenDarkPreview() {
    // Hiển thị bản xem trước HomeScreen ở chế độ tối với trạng thái chưa liên kết ngân hàng
    SpendlyTheme(darkTheme = true) {
        HomeScreen(
            youOweFormatted = "0 đ",
            youAreOwedFormatted = "637.500 đ",
            budgetUsageRatio = 0.84f,
            recentTransactions = listOf(
                RecentTransaction(
                    id = "1",
                    title = "Thanh toán tiền nhà tháng 11",
                    subtitle = "Hôm nay · Hùng đã trả",
                    amountFormatted = "-4.500.000 đ",
                    isIncome = false,
                    iconType = TransactionIconType.INTERNET
                )
            )
        )
    }
}
