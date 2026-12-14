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
    // Lưu trạng thái hiệu ứng kính mờ Haze dùng chung cho nền hữu cơ và các bề mặt kính
    val hazeState = rememberHazeState()
    // Lưu tab đang chọn trên thanh điều hướng đáy nội bộ
    var selectedTab by remember { mutableStateOf(BottomNavTab.HOME) }
    // Lưu mã định danh ô chức năng đang chạy hiệu ứng nhấn mở (null khi ở trạng thái nghỉ)
    var launchingTileId by remember { mutableStateOf<String?>(null) }
    // Tiến độ hoạt ảnh duy nhất (0f -> 1f) đọc trực tiếp trên GPU để tránh gây Recomposition mỗi khung hình
    val launchProgress = remember { Animatable(0f) }
    // Phạm vi Coroutine gắn với vòng đời HomeScreen để điều phối chuỗi hoạt ảnh mở chức năng
    val launchScope = rememberCoroutineScope()
    // Đường cong giảm tốc mượt (ease-out) giúp nhịp phóng to ô chức năng tự nhiên
    val smoothOutEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    /**
     * Chạy hiệu ứng phóng to nút bấm, đổ bóng mềm và ngả bóng nền thuần GPU rồi gối nhịp chuyển màn liền mạch.
     */
    fun launchFeatureWithEffect(tileId: String, action: () -> Unit) {
        // Bỏ qua nếu đang trong nhịp chuyển màn để tránh bấm trùng
        if (launchingTileId != null) return
        // Ghi nhận ô chức năng đang kích hoạt để nâng zIndex và làm mờ các thành phần còn lại
        launchingTileId = tileId
        // Khởi chạy coroutine điều khiển song song hoạt ảnh phóng to và thời điểm điều hướng
        launchScope.launch {
            // Đưa tiến độ hoạt ảnh về mốc gốc 0f trước khi bắt đầu nhịp mở mới
            launchProgress.snapTo(0f)
            // Đẩy hoạt ảnh phóng to - ngả bóng mượt đồng thời kích hoạt điều hướng gối nhịp ở 145ms
            // Tạo tác vụ con đẩy tiến độ từ 0f lên 1f trong 220ms theo đường cong smoothOutEasing
            val animJob = launch {
                launchProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = smoothOutEasing)
                )
            }
            // Chờ 145ms để ô chức năng kịp phóng to nổi bật rồi mới kích hoạt chuyển màn gối nhịp
            delay(145L)
            // Gọi callback điều hướng sang màn hình chức năng tương ứng
            action()
            // Chờ tác vụ hoạt ảnh hoàn tất mốc 1f để không bị ngắt đột ngột
            animJob.join()
            // Giữ trạng thái cuối thêm 220ms trong lúc màn hình đích phủ lên trước khi hoàn nguyên
            delay(220L)
            // Đưa tiến độ hoạt ảnh về 0f để màn hình Home sạch sẽ khi người dùng quay lại
            launchProgress.snapTo(0f)
            // Giải phóng khóa đang mở tính năng để cho phép nhận thao tác chạm tiếp theo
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
                    // Đọc tiến độ hiện tại trực tiếp trong pha Draw của GPU
                    val p = launchProgress.value
                    // Chỉ vẽ lớp phủ tối khi tiến độ vượt ngưỡng nhỏ để tiết kiệm thao tác vẽ lúc nghỉ
                    if (p > 0.001f) {
                        // Phủ lớp tím đậm bán trong suốt tăng dần độ mờ tối đa 28% giúp tập trung vào nút đang mở
                        drawRect(color = Color(0xFF140D26).copy(alpha = p * 0.28f))
                    }
                }
        )

        // Khung cột ngoài cùng chiếm toàn màn hình và tự chừa vùng thanh trạng thái (status bar)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Vùng nội dung cuộn dọc chiếm phần còn lại với lề ngang 18dp và khoảng cách 16dp giữa các khối
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Khoảng đệm nhỏ phía trên giúp tiêu đề chào mừng thoáng mắt
                Spacer(modifier = Modifier.height(6.dp))

                // 1. TOP GREETING HEADER (lùi nhẹ & ngả tối thuần GPU trong graphicsLayer)
                Box(
                    modifier = Modifier.graphicsLayer {
                        // Đọc tiến độ mở tính năng trực tiếp trên tầng GPU Layer
                        val p = launchProgress.value
                        // Giảm độ mờ phần tiêu đề tối đa 42% khi người dùng nhấn một ô chức năng
                        alpha = 1f - p * 0.42f
                        // Tính hệ số thu nhỏ nhẹ tối đa 2.5% tạo cảm giác tiêu đề lùi sâu về nền
                        val s = 1f - p * 0.025f
                        // Áp dụng hệ số thu nhỏ theo trục ngang X
                        scaleX = s
                        // Áp dụng hệ số thu nhỏ theo trục dọc Y đồng bộ với trục X
                        scaleY = s
                    }
                ) {
                    // Hiển thị thanh tiêu đề chào mừng gồm avatar viết tắt, tên người dùng và nút chuông thông báo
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
                        // Đọc tiến độ hoạt ảnh trực tiếp trên GPU để đồng bộ nhịp lùi nền với thanh tiêu đề
                        val p = launchProgress.value
                        // Làm mờ thẻ số dư tối đa 42% để làm nổi bật ô chức năng đang phóng to
                        alpha = 1f - p * 0.42f
                        // Tính hệ số thu nhỏ nhẹ tối đa 2.5% tạo chiều sâu nền
                        val s = 1f - p * 0.025f
                        // Áp dụng tỷ lệ thu nhỏ theo chiều ngang
                        scaleX = s
                        // Áp dụng tỷ lệ thu nhỏ theo chiều dọc giữ nguyên tỷ lệ thẻ
                        scaleY = s
                    }
                ) {
                    // Hiển thị thẻ số dư MockBank nổi bật, fallback sang userName nếu tên chủ tài khoản trống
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
                // Hiển thị lưới 2x2 gồm 4 ô chức năng lớn, mỗi sự kiện bấm đều bọc qua hiệu ứng phóng to GPU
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
                    // Chừa khoảng đệm 14dp khi sử dụng thanh điều hướng nội bộ đặt ngay bên dưới
                    Spacer(modifier = Modifier.height(14.dp))
                } else {
                    // Chừa khoảng trống 108dp kèm phần thanh điều hướng hệ thống để không bị thanh 5 tab nổi che khuất
                    Spacer(modifier = Modifier.height(108.dp))
                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }

            // Hiển thị thanh điều hướng đáy nội bộ nếu màn hình tự quản lý thanh tab
            if (showBottomBar) {
                // Dựng thanh điều hướng đáy 4 tab kính mờ kiểu cũ khi không dùng thanh 5 tab của shell chính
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
    // Xác định đã liên kết MockBank khi chuỗi số tài khoản khác rỗng
    val isLinked = bankAccountNumber.isNotBlank()
    // Lưu cờ ẩn/hiện số dư bền vững qua thay đổi cấu hình (như xoay màn hình)
    var isBalanceHidden by rememberSaveable { mutableStateOf(false) }

    // Thẻ chuyển sắc nổi bật cho phép chạm để đi tới màn hình quản lý/liên kết MockBank
    GradientCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SpendlyShapeTokens.CardLarge)
            .clickable(role = Role.Button, onClick = onManageClicked),
        contentPadding = PaddingValues(20.dp)
    ) {
        // Phân nhánh giao diện: đã liên kết hiển thị số dư & thông tin TK, chưa liên kết hiển thị lời mời kết nối
        if (isLinked) {
            // Xác định đã có dữ liệu số dư đồng bộ để quyết định cách hiển thị
            val hasSyncedBalance = bankBalanceVndFormatted.isNotBlank()

            // Header: Icon + tiêu đề MockBank + nút ẩn/hiện số dư
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cụm bên trái chứa biểu tượng ngân hàng hình tròn và nhãn tiêu đề thẻ
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Khung tròn nền kính mờ bọc biểu tượng ngân hàng
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        // Biểu tượng tòa nhà ngân hàng đại diện cho tài khoản MockBank
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    // Tiêu đề thẻ số dư giữ gọn trên 1 dòng, tự cắt bằng dấu ba chấm khi hẹp
                    Text(
                        text = "Số dư tài khoản MockBank",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Khoảng đệm ngăn cách cụm tiêu đề với cụm nút thao tác bên phải
                Spacer(modifier = Modifier.width(8.dp))

                // Cụm bên phải: vòng xoay tải khi đang đồng bộ và nút đảo trạng thái ẩn/hiện số dư
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Hiển thị vòng xoay nhỏ khi đang đồng bộ số dư từ máy chủ MockBank
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                    // Nút tròn hình con mắt cho phép bấm để đảo trạng thái ẩn/hiện số dư
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .clickable(
                                role = Role.Button,
                                // Đảo cờ isBalanceHidden mỗi khi người dùng chạm nút con mắt
                                onClick = { isBalanceHidden = !isBalanceHidden }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Chuyển đổi biểu tượng mắt gạch chéo/mắt mở và mô tả trợ năng theo trạng thái ẩn
                        Icon(
                            imageVector = if (isBalanceHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (isBalanceHidden) "Hiện số dư" else "Ẩn số dư",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Khoảng cách dọc giữa thanh tiêu đề thẻ và dòng số dư chính
            Spacer(modifier = Modifier.height(12.dp))

            // Số dư chính (VND làm chữ lớn)
            when {
                isBalanceHidden -> {
                    // Che số dư VND bằng chuỗi dấu chấm tròn khi người dùng bật chế độ ẩn số dư
                    Text(
                        text = "•••••••• đ",
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                hasSyncedBalance -> {
                    // Hiển thị số dư VND đã định dạng nổi bật bằng kiểu chữ moneyHero
                    Text(
                        text = bankBalanceVndFormatted,
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                isLoading -> {
                    // Hiển thị trạng thái đang đồng bộ khi chưa có số dư cũ và đang tải dữ liệu
                    Text(
                        text = "Đang đồng bộ...",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                else -> {
                    // Hiển thị dấu gạch giữ chỗ "-- đ" khi chưa đồng bộ được số dư
                    Text(
                        text = "-- đ",
                        style = SpendlyTextStyles.moneyHero,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Khoảng cách nhỏ giữa dòng số dư VND và dòng quy đổi Token
            Spacer(modifier = Modifier.height(4.dp))

            // Dòng quy đổi Token (1 Token = 10 đ) hoặc trạng thái đồng bộ
            when {
                isBalanceHidden -> {
                    // Ẩn số lượng Token quy đổi nhưng vẫn giữ thông tin tỷ giá 1 Token = 10 đ
                    Text(
                        text = "≈ •••• Token  ·  1 Token = 10 đ",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                hasSyncedBalance -> {
                    // Lấy chuỗi Token đã định dạng hoặc mặc định "0" nếu rỗng
                    val tokenLabel = bankTokenBalanceFormatted.ifBlank { "0" }
                    // Hiển thị số Token quy đổi tương đương kèm tỷ giá 1 Token = 10 đ
                    Text(
                        text = "≈ $tokenLabel Token  ·  1 Token = 10 đ",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                !errorMessage.isNullOrBlank() -> {
                    // Hiển thị biểu tượng cảnh báo cùng thông báo lỗi khi chưa có số dư cũ để hiển thị
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Biểu tượng chấm than báo lỗi đồng bộ màu hồng nhạt
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFFFD6D6),
                            modifier = Modifier.size(15.dp)
                        )
                        // Nội dung lỗi giới hạn tối đa 2 dòng để không làm vỡ bố cục thẻ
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
                    // Thông báo phụ cho biết ứng dụng đang kết nối tới máy chủ MockBank
                    Text(
                        text = "Đang kết nối máy chủ MockBank...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                else -> {
                    // Gợi ý người dùng chạm vào thẻ để mở trang kiểm tra và làm mới số dư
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
                // Khoảng đệm nhỏ tách dòng cảnh báo lỗi khỏi dòng quy đổi Token
                Spacer(modifier = Modifier.height(6.dp))
                // Hàng cảnh báo gọn 1 dòng nhắc người dùng lần làm mới gần nhất bị lỗi
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Biểu tượng lỗi cỡ nhỏ 14dp
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFFFD6D6),
                        modifier = Modifier.size(14.dp)
                    )
                    // Hiển thị thông báo lỗi rút gọn trong 1 dòng
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE0E0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Khoảng cách giữa phần số dư và khung thông tin tài khoản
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
                // Cột bên trái hiển thị số tài khoản đã che kín để đảm bảo riêng tư trên trang chủ
                Column(modifier = Modifier.weight(1f)) {
                    // Nhãn tiêu đề mục số tài khoản in hoa cỡ nhỏ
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
                    // Che toàn bộ số tài khoản thành chuỗi "********" với khoảng giãn chữ rõ ràng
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

                // Đường kẻ dọc mảnh phân chia giữa cột số tài khoản và cột chủ tài khoản
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(Color.White.copy(alpha = 0.24f))
                )

                // Cột bên phải hiển thị tên chủ tài khoản MockBank đang liên kết
                Column(modifier = Modifier.weight(1f)) {
                    // Nhãn tiêu đề mục chủ tài khoản in hoa cỡ nhỏ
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
                    // Hiển thị tên chủ tài khoản trên 1 dòng và cắt gọn nếu vượt chiều rộng
                    Text(
                        text = bankOwnerName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Khoảng cách giữa khung thông tin tài khoản và nút thao tác bên dưới
            Spacer(modifier = Modifier.height(12.dp))

            // Nút thao tác: Quản lý / Nạp thẻ
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
                    // Gọi callback onManageClicked để mở màn hình quản lý và nạp tiền MockBank
                    .clickable(role = Role.Button, onClick = onManageClicked)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Biểu tượng thẻ nạp minh họa cho tính năng quản lý/nạp thẻ
                Icon(
                    imageVector = Icons.Rounded.AddCard,
                    contentDescription = "Quản lý và nạp thẻ MockBank",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Nhãn chính in đậm của nút "Quản lý / Nạp thẻ"
                Text(
                    text = "Quản lý / Nạp thẻ",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                // Mũi tên hướng phải gợi ý nút sẽ điều hướng sang màn hình quản lý chi tiết
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            // Trạng thái chưa liên kết tài khoản MockBank
            // Hàng đầu gồm biểu tượng + tên MockBank bên trái và huy hiệu "Chưa liên kết" bên phải
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cụm biểu tượng ngân hàng và nhãn "Tài khoản MockBank"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Khung tròn nền trắng bán trong suốt bọc biểu tượng ngân hàng
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        // Biểu tượng ngân hàng cỡ 15dp
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    // Nhãn tên dịch vụ tài khoản MockBank
                    Text(
                        text = "Tài khoản MockBank",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                // Huy hiệu dạng viên thuốc báo trạng thái chưa liên kết tài khoản
                Box(
                    modifier = Modifier
                        .clip(Pill)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), Pill)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    // Nhãn trạng thái "Chưa liên kết" nằm trong huy hiệu
                    Text(
                        text = "Chưa liên kết",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tiêu đề nổi bật thông báo người dùng chưa kết nối ngân hàng
            Text(
                text = "Chưa liên kết ngân hàng",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Mô tả ngắn giải thích các tiện ích có được sau khi liên kết MockBank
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
                    // Chạm nút gọi onManageClicked để mở màn hình thiết lập liên kết MockBank
                    .clickable(role = Role.Button, onClick = onManageClicked)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Biểu tượng mắt xích biểu thị thao tác liên kết tài khoản
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Nhãn nút kêu gọi hành động liên kết tài khoản MockBank
                Text(
                    text = "Liên kết tài khoản MockBank",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                // Mũi tên hướng phải chỉ ra nút sẽ chuyển sang màn hình liên kết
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
    // Đọc bộ màu tùy biến Spendly theo giao diện sáng/tối hiện tại
    val colors = MaterialTheme.spendlyColors
    // Cờ báo hiệu hiện có ít nhất một ô chức năng đang thực hiện hiệu ứng nhấn mở
    val isAnyLaunching = launchingTileId != null
    // Kiểm tra hàng 1 có chứa ô đang phóng to ("expense" hoặc "income") hay không
    val row1Launching = launchingTileId == "expense" || launchingTileId == "income"
    // Kiểm tra hàng 2 có chứa ô đang phóng to ("settlement" hoặc "reports") hay không
    val row2Launching = launchingTileId == "settlement" || launchingTileId == "reports"

    // Cột chứa tiêu đề mục và 2 hàng ô chức năng kính mờ dạng lưới 2x2
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tiêu đề nhóm chức năng tự mờ nhẹ tối đa 42% trên GPU khi người dùng bấm mở một ô
        Text(
            text = "Chức năng chính",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier.graphicsLayer {
                // Giảm alpha tỷ lệ theo tiến độ mở ô chức năng
                alpha = 1f - launchProgressProvider() * 0.42f
            }
        )

        // Hàng 1: Thêm khoản chi mới và Nạp tiền vào quỹ
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // Nâng zIndex hàng 1 lên 10f khi chứa ô đang phóng to để không bị hàng 2 đè lên
                .zIndex(if (row1Launching) 10f else 0f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Ô chức năng 1 (trên-trái): mở luồng thêm khoản chi mới với tông màu san hô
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
            // Ô chức năng 2 (trên-phải): mở luồng nạp tiền vào quỹ với tông màu bạc hà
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
                // Nâng zIndex hàng 2 lên 10f khi chứa ô đang phóng to để nổi lên trên hàng 1
                .zIndex(if (row2Launching) 10f else 0f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Ô chức năng 3 (dưới-trái): mở màn hình đối soát công nợ với tông màu oải hương đậm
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
            // Ô chức năng 4 (dưới-phải): mở màn hình báo cáo biểu đồ thu chi với tông màu xanh da trời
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

    // Khung bọc ngoài xử lý nâng lớp zIndex, vẽ bóng đổ mềm bằng drawBehind và biến đổi phóng to/làm mờ bằng graphicsLayer
    Box(
        modifier = modifier
            // Đưa ô đang phóng to lên lớp cao nhất (zIndex = 12f) để không bị ô kế bên che khuất
            .zIndex(if (isLaunching) 12f else 0f)
            .drawBehind {
                // Vẽ quầng bóng đổ mềm phía dưới thẻ khi nút đang phóng to nổi lên
                if (isLaunching) {
                    // Đọc tiến độ hoạt ảnh trực tiếp trong pha Draw mà không gây Recomposition
                    val p = launchProgressProvider()
                    // Chỉ vẽ bóng khi tiến độ đủ lớn để tránh thao tác vẽ thừa lúc nghỉ
                    if (p > 0.01f) {
                        // Quy đổi bán kính bo góc cơ sở 20dp sang pixel thực
                        val corner = 20.dp.toPx()
                        // Độ lan rộng của viền bóng tăng tuyến tính tối đa 6dp theo tiến độ p
                        val spread = 6.dp.toPx() * p
                        // Độ đẩy bóng xuống dưới tối đa 12dp tạo cảm giác thẻ nhấc cao khỏi nền
                        val offsetY = 12.dp.toPx() * p
                        // Lớp bóng tối màu tím đậm lan rộng tạo chiều sâu nổi khối cho thẻ
                        drawRoundRect(
                            color = Color(0xFF140D26).copy(alpha = 0.22f * p),
                            topLeft = Offset(-spread, offsetY - spread * 0.3f),
                            size = Size(size.width + spread * 2f, size.height + spread * 1.4f),
                            cornerRadius = CornerRadius(corner + spread, corner + spread)
                        )
                        // Lớp quầng sáng mềm theo màu nhấn iconTint tăng cảm giác phản xạ màu kính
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
                // Đọc tiến độ hoạt ảnh trực tiếp trên GPU Layer
                val p = launchProgressProvider()
                // Phân nhánh biến đổi hình học theo 3 trạng thái: đang mở, bị làm mờ, hoặc bình thường
                when {
                    isLaunching -> {
                        // Phóng to ô đang bấm thêm tối đa 10% theo tiến độ p
                        val s = 1f + p * 0.10f
                        // Áp dụng tỷ lệ phóng to theo trục ngang X
                        scaleX = s
                        // Áp dụng tỷ lệ phóng to theo trục dọc Y
                        scaleY = s
                        // Nhấc nhẹ ô lên trên tối đa 8dp tạo hiệu ứng bật nổi về phía mắt nhìn
                        translationY = -p * 8.dp.toPx()
                        // Giữ nguyên độ rõ nét 100% cho ô đang được nhấn mở
                        alpha = 1f
                    }
                    isDimmed -> {
                        // Thu nhỏ nhẹ các ô còn lại tối đa 4% để nhường tâm điểm cho ô đang chọn
                        val s = 1f - p * 0.04f
                        // Áp dụng tỷ lệ thu nhỏ theo trục X
                        scaleX = s
                        // Áp dụng tỷ lệ thu nhỏ theo trục Y
                        scaleY = s
                        // Giữ nguyên vị trí trục dọc cho các ô bị làm mờ
                        translationY = 0f
                        // Làm mờ dần các ô còn lại tối đa 45%
                        alpha = 1f - p * 0.45f
                    }
                    else -> {
                        // Khôi phục tỷ lệ trục X về mặc định khi ở trạng thái nghỉ
                        scaleX = 1f
                        // Khôi phục tỷ lệ trục Y về mặc định
                        scaleY = 1f
                        // Đưa dịch chuyển trục dọc về 0
                        translationY = 0f
                        // Hiển thị rõ hoàn toàn 100%
                        alpha = 1f
                    }
                }
            }
    ) {
        // Thẻ kính mờ bo góc CardMedium, nhận thao tác chạm kèm hiệu ứng ripple mặc định để gọi onClick
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CardMedium)
                // Bắt sự kiện chạm nút và kích hoạt luồng hiệu ứng mở chức năng
                .clickable(role = Role.Button, onClick = onClick),
            hazeState = hazeState,
            shape = CardMedium,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 24.dp)
        ) {
            // Bố cục cột căn giữa toàn bộ biểu tượng và nhóm chữ bên trong ô chức năng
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
                            // Nếu ô đang mở, tiếp tục phóng to thêm biểu tượng bên trong tối đa 10% tạo chiều sâu hai tầng
                            if (isLaunching) {
                                // Tính hệ số phóng to phụ cho riêng hộp biểu tượng
                                val s = 1f + launchProgressProvider() * 0.10f
                                // Phóng to hộp biểu tượng theo trục X
                                scaleX = s
                                // Phóng to hộp biểu tượng theo trục Y
                                scaleY = s
                            }
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    // Biểu tượng vector chức năng cỡ 32dp tô bằng màu nhấn iconTint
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
                    // Tiêu đề tên chức năng in đậm cỡ 16sp căn giữa trong 1 dòng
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
                    // Dòng mô tả phụ cỡ 12sp màu chữ dịu giải thích ngắn gọn chức năng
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
