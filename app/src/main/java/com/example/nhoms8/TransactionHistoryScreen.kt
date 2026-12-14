package com.example.nhoms8

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nhoms8.algorithm.FintechAlgorithm
import com.example.nhoms8.core.designsystem.GlassCard
import com.example.nhoms8.core.designsystem.OrganicBackground
import com.example.nhoms8.core.designsystem.SpendlyButton
import com.example.nhoms8.core.designsystem.SpendlyButtonStyle
import com.example.nhoms8.core.designsystem.spendlyGlassSurface
import com.example.nhoms8.ui.theme.Nhoms8Theme
import com.example.nhoms8.ui.theme.SpendlyIndigo
import com.example.nhoms8.ui.theme.SpendlyLavender
import com.example.nhoms8.ui.theme.SpendlyShapeTokens
import com.example.nhoms8.ui.theme.SpendlyTextStyles
import com.example.nhoms8.ui.theme.SpendlyTheme
import com.example.nhoms8.ui.theme.spendlyColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState
import kotlin.math.abs

/**
 * Loại icon của từng giao dịch trong lịch sử
 */
enum class HistoryItemType {
    GROCERY,
    INTERNET,
    DEPOSIT,
    COFFEE,
    TAXI
}

/**
 * Dữ liệu chi tiết của 1 giao dịch trong lịch sử
 */
data class HistoryTransactionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountFormatted: String,
    val isIncome: Boolean,
    val type: HistoryItemType
)

/**
 * Nhóm giao dịch theo ngày
 */
data class TransactionDateGroup(
    val dateHeader: String,
    val netTotalFormatted: String,
    val transactions: List<HistoryTransactionItem>
)

private val DefaultHistoryBackAction: () -> Unit = {}

private enum class HistoryPickerSheet {
    MEMBER,
    MONTH,
    CATEGORY
}

private val HISTORY_SCOPE_OPTIONS = listOf("Tất cả", "Nhóm", "Cá nhân")

private val DEFAULT_HISTORY_CATEGORIES = listOf(
    "Ăn uống",
    "Di chuyển",
    "Nhà ở",
    "Mua sắm",
    "Giải trí",
    "Y tế",
    "Giáo dục",
    "Sinh hoạt",
    "Thu quỹ",
    "Khác"
)

/**
 * 13 · Màn hình Lịch sử giao dịch và Bộ lọc (Transaction History & Filter Screen)
 * Giao diện Spendly Lavender / Organic / Haze 2.1.0 Glassmorphism với tìm kiếm trực tiếp,
 * bộ lọc phạm vi (Tất cả / Nhóm / Cá nhân) và bộ chọn Thành viên / Tháng / Danh mục.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    totalTransactionsCount: Int = 6,
    monthText: String = "Tháng 11/2026",
    transactionGroups: List<TransactionDateGroup>? = null,
    onSearchClicked: () -> Unit = {},
    onFilterMemberClicked: () -> Unit = {},
    onFilterMonthClicked: () -> Unit = {},
    onFilterCategoryClicked: () -> Unit = {},
    onClearFilterClicked: () -> Unit = {},
    onTransactionClicked: (HistoryTransactionItem) -> Unit = {},
    onNavTabSelected: (BottomNavTab) -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    selectedScope: String = "Nhóm",
    onScopeSelected: (String) -> Unit = {},
    availableMembers: List<Pair<String, String>> = emptyList(),
    selectedMemberId: String? = null,
    onMemberSelected: (String?) -> Unit = {},
    availableCategories: List<String> = emptyList(),
    selectedCategoryLabel: String? = null,
    onCategorySelected: (String?) -> Unit = {},
    availableMonths: List<String> = listOf("Tháng 11/2026", "Tháng 10/2026", "Tất cả"),
    selectedMonthLabel: String? = null,
    onMonthSelected: (String?) -> Unit = {},
    onBackClicked: () -> Unit = DefaultHistoryBackAction,
    showBackButton: Boolean = true,
    showBottomBar: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Lấy bảng màu chủ đề Spendly hiện tại (thích ứng Sáng/Tối), cùng trạng thái làm mờ kính, điều hướng quay lại và focus
    val colors = MaterialTheme.spendlyColors
    // Tạo trạng thái làm mờ kính (HazeState) dùng chung giữa nền OrganicBackground và các thẻ GlassCard
    val hazeState = rememberHazeState()
    // Lấy bộ điều phối nút Back mặc định của hệ thống từ Activity hiện tại
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    // Ghi nhớ FocusRequester để tự động đưa con trỏ bàn phím vào thanh tìm kiếm khi mở rộng
    val searchFocusRequester = remember { FocusRequester() }

    // Lưu trữ từ khóa tìm kiếm cục bộ (rememberSaveable giúp giữ trạng thái khi xoay màn hình) và các bộ lọc/tab
    var localSearchQuery by rememberSaveable { mutableStateOf(searchQuery) }
    // Trạng thái đóng/mở thanh tìm kiếm, mặc định mở sẵn nếu tham số searchQuery ban đầu không rỗng
    var isSearchExpanded by rememberSaveable { mutableStateOf(searchQuery.isNotBlank()) }
    // Phạm vi hiển thị cục bộ ("Tất cả", "Nhóm" hoặc "Cá nhân") giữ trạng thái qua đổi cấu hình
    var localScope by rememberSaveable { mutableStateOf(selectedScope) }
    // Mã thành viên đang chọn để lọc (null nghĩa là xem tất cả thành viên)
    var localMemberId by rememberSaveable { mutableStateOf(selectedMemberId) }
    // Nhãn danh mục thu/chi đang chọn để lọc (null nghĩa là không lọc theo danh mục)
    var localCategoryLabel by rememberSaveable { mutableStateOf(selectedCategoryLabel) }
    // Nhãn tháng đang chọn để lọc (null nghĩa là không lọc riêng tháng nào)
    var localMonthLabel by rememberSaveable { mutableStateOf(selectedMonthLabel) }
    // Loại ModalBottomSheet bộ lọc đang mở (MEMBER/MONTH/CATEGORY), giá trị null khi đang đóng
    var activePickerSheet by remember { mutableStateOf<HistoryPickerSheet?>(null) }
    // Tab đang được chọn trên thanh điều hướng dưới cùng (chỉ dùng khi showBottomBar = true)
    var selectedNavTab by rememberSaveable { mutableStateOf(BottomNavTab.HISTORY) }

    // Đồng bộ trạng thái bộ lọc cục bộ khi các tham số truyền từ màn hình cha thay đổi
    LaunchedEffect(searchQuery) {
        // Cập nhật từ khóa tìm kiếm cục bộ theo giá trị searchQuery mới từ màn hình cha
        localSearchQuery = searchQuery
        // Tự động mở rộng thanh tìm kiếm nếu từ khóa truyền vào có nội dung
        if (searchQuery.isNotBlank()) {
            // Bật cờ mở rộng khung nhập tìm kiếm
            isSearchExpanded = true
        }
    }
    // Đồng bộ phạm vi lọc cục bộ mỗi khi tham số selectedScope thay đổi
    LaunchedEffect(selectedScope) { localScope = selectedScope }
    // Đồng bộ mã thành viên lọc cục bộ mỗi khi tham số selectedMemberId thay đổi
    LaunchedEffect(selectedMemberId) { localMemberId = selectedMemberId }
    // Đồng bộ danh mục lọc cục bộ mỗi khi tham số selectedCategoryLabel thay đổi
    LaunchedEffect(selectedCategoryLabel) { localCategoryLabel = selectedCategoryLabel }
    // Đồng bộ tháng lọc cục bộ mỗi khi tham số selectedMonthLabel thay đổi
    LaunchedEffect(selectedMonthLabel) { localMonthLabel = selectedMonthLabel }

    // Khởi tạo và ghi nhớ danh sách nhóm giao dịch mẫu dùng làm dữ liệu dự phòng khi transactionGroups bị null
    val defaultGroups = remember { buildDefaultHistoryGroups() }
    // Chọn nguồn dữ liệu gốc: ưu tiên danh sách truyền vào, nếu null thì dùng dữ liệu mẫu
    val baseGroups = transactionGroups ?: defaultGroups

    // Ghi nhớ danh sách thành viên cho bộ chọn, chỉ tính lại khi availableMembers hoặc baseGroups thay đổi
    val resolvedMembers = remember(availableMembers, baseGroups) {
        // Ưu tiên dùng danh sách thành viên do màn hình cha cung cấp nếu không rỗng
        if (availableMembers.isNotEmpty()) {
            availableMembers
        } else {
            // Ngược lại tự trích xuất các tên thành viên duy nhất từ dòng mô tả giao dịch
            extractMembersFromGroups(baseGroups)
        }
    }

    // Lấy danh sách danh mục truyền vào; nếu rỗng thì dùng bộ danh mục mặc định DEFAULT_HISTORY_CATEGORIES
    val resolvedCategories = remember(availableCategories) {
        availableCategories.ifEmpty { DEFAULT_HISTORY_CATEGORIES }
    }

    // Tổng hợp danh sách tùy chọn tháng không trùng lặp và luôn đảm bảo có nhãn tháng hiện tại
    val resolvedMonths = remember(availableMonths, monthText) {
        buildResolvedMonthOptions(availableMonths, monthText)
    }

    // Ánh xạ mã localMemberId sang tên hiển thị tương ứng để lọc và hiển thị trên chip/banner
    val selectedMemberName = remember(localMemberId, resolvedMembers) {
        // Chỉ tra cứu tên khi đang có thành viên được chọn (khác null)
        localMemberId?.let { id ->
            // Tìm cặp (id, tên) khớp mã; nếu không tìm thấy thì dùng tạm chính mã id
            resolvedMembers.firstOrNull { it.first == id }?.second ?: id
        }
    }

    // Lọc các nhóm giao dịch theo từ khóa, phạm vi, thành viên, danh mục và tháng đang chọn
    val filteredGroups = remember(
        baseGroups,
        localSearchQuery,
        localScope,
        localMemberId,
        selectedMemberName,
        localCategoryLabel,
        localMonthLabel,
        monthText
    ) {
        // Gọi hàm lọc lõi và chỉ tính toán lại khi dữ liệu gốc hoặc bất kỳ tiêu chí lọc nào đổi
        filterTransactionGroups(
            groups = baseGroups,
            query = localSearchQuery,
            scope = localScope,
            selectedMemberName = selectedMemberName,
            selectedCategory = localCategoryLabel,
            selectedMonth = localMonthLabel,
            currentMonthText = monthText
        )
    }

    // Đếm tổng giao dịch gốc, số giao dịch sau khi lọc và kiểm tra trạng thái có bộ lọc đang bật
    val rawTransactionCount = remember(baseGroups, totalTransactionsCount, transactionGroups) {
        // Nếu dùng dữ liệu mẫu thì đếm trực tiếp tổng số giao dịch trong baseGroups
        if (transactionGroups == null) baseGroups.sumOf { it.transactions.size }
        // Nếu có dữ liệu truyền vào thì lấy số lớn hơn giữa totalTransactionsCount và tổng thực tế
        else maxOf(totalTransactionsCount, baseGroups.sumOf { it.transactions.size })
    }
    // Tính tổng số giao dịch còn lại sau khi áp dụng toàn bộ tiêu chí tìm kiếm và lọc
    val visibleTransactionCount = remember(filteredGroups) {
        filteredGroups.sumOf { it.transactions.size }
    }

    // Xác định người dùng có đang bật ít nhất một điều kiện lọc/tìm kiếm khác trạng thái mặc định ("Nhóm") hay không
    val hasActiveFilter = localSearchQuery.isNotBlank() ||
        localScope != "Nhóm" ||
        localMemberId != null ||
        localCategoryLabel != null ||
        (localMonthLabel != null && localMonthLabel != "Tất cả")

    /**
     * Đặt lại toàn bộ trạng thái tìm kiếm và bộ lọc về mặc định, đồng thời gọi các callback thông báo ra bên ngoài.
     */
    fun resetAllFilters() {
        // Đưa toàn bộ trạng thái tìm kiếm và bộ lọc cục bộ về giá trị mặc định
        localSearchQuery = ""
        // Khôi phục phạm vi hiển thị mặc định về "Nhóm"
        localScope = "Nhóm"
        // Bỏ lọc theo thành viên
        localMemberId = null
        // Bỏ lọc theo danh mục
        localCategoryLabel = null
        // Bỏ lọc theo tháng cụ thể
        localMonthLabel = null
        // Thông báo đặt lại trạng thái ra các callback bên ngoài
        onSearchQueryChange("")
        // Báo màn hình cha đưa phạm vi về "Nhóm"
        onScopeSelected("Nhóm")
        // Báo màn hình cha xóa bộ lọc thành viên
        onMemberSelected(null)
        // Báo màn hình cha xóa bộ lọc danh mục
        onCategorySelected(null)
        // Báo màn hình cha xóa bộ lọc tháng
        onMonthSelected(null)
        // Gọi callback sự kiện xóa toàn bộ bộ lọc
        onClearFilterClicked()
    }

    // Xử lý sự kiện quay lại: dùng backDispatcher hệ thống nếu không truyền callback riêng
    val handleBack: () -> Unit = {
        // So sánh tham chiếu (===) để kiểm tra màn hình cha có giữ nguyên callback mặc định hay không
        if (onBackClicked === DefaultHistoryBackAction) {
            // Không truyền callback riêng nên gọi cơ chế quay lại mặc định của Android
            backDispatcher?.onBackPressed()
        } else {
            // Có truyền callback riêng nên thực thi hành động quay lại tùy chỉnh
            onBackClicked()
        }
    }

    // Bố cục chính trên nền hữu cơ hỗ trợ hiệu ứng kính mờ và danh sách cuộn LazyColumn
    OrganicBackground(
        modifier = modifier.fillMaxSize(),
        hazeState = hazeState
    ) {
        // Cột dọc phủ toàn màn hình và tự chừa đệm trên tránh đè thanh trạng thái hệ thống
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Danh sách cuộn ảo hóa (LazyColumn) chiếm toàn bộ không gian phía trên thanh điều hướng dưới
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                // Đệm lề ngang 16dp và tăng đệm đáy khi không hiển thị thanh điều hướng dưới
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = if (showBottomBar) 24.dp else 36.dp
                ),
                // Tạo khoảng cách dọc đều 12dp giữa các khối giao diện trong danh sách
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Thanh tiêu đề hiển thị số giao dịch khớp và nút bật/tắt ô tìm kiếm
                item(key = "top_bar") {
                    // Vẽ thanh tiêu đề trên cùng với nút Back, tiêu đề, số giao dịch và nút tìm kiếm
                    HistoryTopBar(
                        title = "Lịch sử giao dịch",
                        // Khi đang bật bộ lọc hiện dạng "khớp/tổng"; ngược lại hiện số giao dịch kèm mốc tháng
                        subtitle = if (hasActiveFilter) {
                            "$visibleTransactionCount/$rawTransactionCount giao dịch · ${localMonthLabel ?: monthText}"
                        } else {
                            "$visibleTransactionCount giao dịch · ${localMonthLabel ?: monthText}"
                        },
                        showBackButton = showBackButton,
                        // Nút tìm kiếm đổi sang trạng thái nổi bật khi khung tìm kiếm mở hoặc đang có từ khóa
                        isSearchActive = isSearchExpanded || localSearchQuery.isNotBlank(),
                        hazeState = hazeState,
                        onBackClick = handleBack,
                        onSearchToggleClick = {
                            // Mở rộng ô tìm kiếm hoặc đóng lại kèm xóa từ khóa đang nhập
                            val expanding = !isSearchExpanded
                            // Cập nhật cờ hiển thị thanh tìm kiếm sang trạng thái đảo ngược
                            isSearchExpanded = expanding
                            // Nếu vừa mở thanh tìm kiếm thì gọi callback thông báo ra bên ngoài
                            if (expanding) {
                                onSearchClicked()
                            } else if (localSearchQuery.isNotEmpty()) {
                                // Nếu đóng thanh tìm kiếm khi đang có từ khóa thì xóa trắng để bỏ lọc
                                localSearchQuery = ""
                                // Đồng bộ từ khóa rỗng ra callback của màn hình cha
                                onSearchQueryChange("")
                            }
                        }
                    )
                }

                // Thanh tìm kiếm thu gọn/mở rộng có hiệu ứng và tự động focus khi mở
                item(key = "collapsible_search") {
                    // Tạo hoạt ảnh giãn/thu theo chiều dọc kết hợp mờ dần (fade) khi ẩn hiện thanh tìm kiếm
                    AnimatedVisibility(
                        visible = isSearchExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        // Theo dõi trạng thái mở rộng để tự động yêu cầu focus bàn phím khi vừa hiện ra
                        LaunchedEffect(isSearchExpanded) {
                            // Chỉ focus khi khung tìm kiếm đang ở trạng thái mở
                            if (isSearchExpanded) {
                                // Dùng runCatching tránh văng ngoại lệ nếu ô nhập chưa kịp gắn vào cây UI
                                runCatching { searchFocusRequester.requestFocus() }
                            }
                        }

                        // Hiển thị khung nhập từ khóa tìm kiếm dạng viên thuốc hiệu ứng kính
                        HistorySearchBar(
                            query = localSearchQuery,
                            onQueryChange = { updated ->
                                // Cập nhật ngay từ khóa cục bộ để lọc danh sách theo thời gian thực
                                localSearchQuery = updated
                                // Đẩy từ khóa mới ra màn hình cha nếu cần đồng bộ trạng thái
                                onSearchQueryChange(updated)
                            },
                            onClearOrCollapse = {
                                // Nếu ô nhập đang có nội dung thì xóa chữ trước; nếu đã rỗng thì thu gọn thanh tìm kiếm
                                if (localSearchQuery.isNotEmpty()) {
                                    // Xóa sạch từ khóa đang nhập
                                    localSearchQuery = ""
                                    // Thông báo từ khóa rỗng ra màn hình cha
                                    onSearchQueryChange("")
                                } else {
                                    // Đóng thanh tìm kiếm lại khi không còn ký tự nào
                                    isSearchExpanded = false
                                }
                            },
                            focusRequester = searchFocusRequester,
                            hazeState = hazeState
                        )
                    }
                }

                // Thanh chuyển đổi phạm vi hiển thị: Tất cả, Nhóm hoặc Cá nhân
                item(key = "scope_toggle") {
                    // Vẽ thanh phân đoạn 3 lựa chọn phạm vi với hiệu ứng chuyển sắc ở mục đang chọn
                    ScopeSegmentedToggle(
                        options = HISTORY_SCOPE_OPTIONS,
                        selectedOption = localScope,
                        hazeState = hazeState,
                        onOptionSelected = { scope ->
                            // Cập nhật phạm vi cục bộ sang lựa chọn người dùng vừa chạm
                            localScope = scope
                            // Thông báo phạm vi mới ra màn hình cha
                            onScopeSelected(scope)
                        }
                    )
                }

                // Hàng chip lọc cuộn ngang theo thành viên, tháng, danh mục và nút xóa bộ lọc
                item(key = "filter_chips") {
                    // Bố cục hàng ngang hỗ trợ cuộn ngang (horizontalScroll) để các chip không bị tràn màn hình
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rút gọn tên thành viên đang chọn (chỉ lấy tên cuối) hoặc dùng nhãn mặc định "Thành viên"
                        val memberLabel = selectedMemberName?.let(::extractShortDisplayName) ?: "Thành viên"
                        // Chip lọc theo thành viên, đổi màu nổi bật khi localMemberId khác null
                        HistoryFilterPill(
                            label = memberLabel,
                            icon = Icons.Rounded.PersonOutline,
                            isSelected = localMemberId != null,
                            showDropdownArrow = true,
                            hazeState = hazeState,
                            onClick = {
                                // Thông báo sự kiện nhấn chip lọc thành viên
                                onFilterMemberClicked()
                                // Mở BottomSheet danh sách chọn thành viên
                                activePickerSheet = HistoryPickerSheet.MEMBER
                            }
                        )

                        // Hiển thị tên tháng đang lọc nếu khác "Tất cả", ngược lại hiển thị nhãn mặc định "Tháng"
                        val monthPillLabel = if (localMonthLabel != null && localMonthLabel != "Tất cả") {
                            localMonthLabel!!
                        } else {
                            "Tháng"
                        }
                        // Chip lọc theo mốc tháng, nổi bật khi người dùng đã chọn một tháng cụ thể
                        HistoryFilterPill(
                            label = monthPillLabel,
                            icon = Icons.Rounded.CalendarMonth,
                            isSelected = localMonthLabel != null && localMonthLabel != "Tất cả",
                            showDropdownArrow = true,
                            hazeState = hazeState,
                            onClick = {
                                // Thông báo sự kiện nhấn chip lọc tháng
                                onFilterMonthClicked()
                                // Mở BottomSheet danh sách chọn tháng
                                activePickerSheet = HistoryPickerSheet.MONTH
                            }
                        )

                        // Chip lọc theo danh mục thu/chi, hiển thị tên danh mục đang chọn hoặc "Danh mục"
                        HistoryFilterPill(
                            label = localCategoryLabel ?: "Danh mục",
                            icon = Icons.Rounded.Category,
                            isSelected = localCategoryLabel != null,
                            showDropdownArrow = true,
                            hazeState = hazeState,
                            onClick = {
                                // Thông báo sự kiện nhấn chip lọc danh mục
                                onFilterCategoryClicked()
                                // Mở BottomSheet danh sách chọn danh mục
                                activePickerSheet = HistoryPickerSheet.CATEGORY
                            }
                        )

                        // Chỉ hiện nút chip xóa lọc màu san hô khi đang có ít nhất một điều kiện lọc hoạt động
                        if (hasActiveFilter) {
                            // Gắn tham chiếu hàm resetAllFilters để đặt lại toàn bộ bộ lọc chỉ với một chạm
                            ClearFilterChip(onClick = ::resetAllFilters)
                        }
                    }
                }

                // Thẻ tóm tắt các điều kiện lọc đang áp dụng kèm số lượng kết quả
                item(key = "filter_status_banner") {
                    // Hiển thị thanh trạng thái tổng hợp các bộ lọc đang bật và nút "Đặt lại" nhanh
                    FilterStatusSummaryCard(
                        hasActiveFilter = hasActiveFilter,
                        visibleCount = visibleTransactionCount,
                        scope = localScope,
                        selectedMemberName = selectedMemberName,
                        selectedMonthLabel = localMonthLabel,
                        selectedCategoryLabel = localCategoryLabel,
                        searchQuery = localSearchQuery,
                        hazeState = hazeState,
                        onClearClick = ::resetAllFilters
                    )
                }

                // Hiển thị trạng thái rỗng nếu không có giao dịch khớp, ngược lại vẽ từng nhóm ngày và dòng gợi ý
                if (filteredGroups.isEmpty()) {
                    // Mục duy nhất hiển thị thẻ thông báo không tìm thấy giao dịch phù hợp
                    item(key = "empty_filter_state") {
                        // Thẻ trạng thái rỗng với thông điệp theo ngữ cảnh và nút xóa bộ lọc
                        EmptyHistoryStateCard(
                            hasActiveFilter = hasActiveFilter,
                            scope = localScope,
                            hazeState = hazeState,
                            onClearFilters = ::resetAllFilters
                        )
                    }
                } else {
                    // Duyệt từng nhóm giao dịch theo ngày với key ổn định ghép từ vị trí và tiêu đề ngày
                    itemsIndexed(
                        items = filteredGroups,
                        key = { index, group -> "${index}_${group.dateHeader}" }
                    ) { _, group ->
                        // Vẽ thẻ kính của một ngày gồm tiêu đề ngày, tổng ròng và từng dòng giao dịch
                        TransactionDateGroupCard(
                            group = group,
                            hazeState = hazeState,
                            onTransactionClicked = onTransactionClicked
                        )
                    }

                    // Dòng gợi ý chạm giao dịch ở cuối danh sách
                    item(key = "touch_hint_footer") {
                        // Hàng ngang căn giữa biểu tượng chạm tay và dòng hướng dẫn ở chân danh sách
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Biểu tượng ngón tay chạm báo hiệu mỗi giao dịch đều có thể bấm xem chi tiết
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            // Khoảng cách ngang 6dp giữa biểu tượng và dòng chữ hướng dẫn
                            Spacer(modifier = Modifier.width(6.dp))
                            // Văn bản gợi ý màu chữ nhạt căn giữa
                            Text(
                                text = "Chạm một giao dịch để xem chi tiết",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Thanh điều hướng dưới cùng dạng kính khi hiển thị màn hình độc lập
            if (showBottomBar) {
                // Vẽ thanh BottomBar hiệu ứng kính với 4 tab chính khi không chạy trong shell điều hướng chung
                HistoryLegacyGlassBottomBar(
                    selectedTab = selectedNavTab,
                    hazeState = hazeState,
                    onTabSelected = { tab ->
                        // Cập nhật tab đang chọn cục bộ để làm nổi bật biểu tượng tương ứng
                        selectedNavTab = tab
                        // Chuyển tiếp sự kiện đổi tab ra màn hình cha xử lý điều hướng
                        onNavTabSelected(tab)
                    }
                )
            }
        }
    }

    // Hiển thị ModalBottomSheet cho bộ chọn Thành viên, Tháng hoặc Danh mục khi người dùng chạm chip lọc
    activePickerSheet?.let { sheetType ->
        // Tạo trạng thái BottomSheet với skipPartiallyExpanded = true để mở bung thẳng toàn bộ nội dung
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        // Hộp thoại trượt từ cạnh dưới màn hình với bo góc và màu bề mặt nổi theo theme Spendly
        ModalBottomSheet(
            // Đặt activePickerSheet về null để đóng hộp thoại khi vuốt xuống hoặc chạm ra ngoài
            onDismissRequest = { activePickerSheet = null },
            sheetState = sheetState,
            shape = SpendlyShapeTokens.BottomSheet,
            containerColor = colors.surfaceElevated,
            contentColor = colors.textPrimary,
            // Thanh nắm kéo ngang phía trên đỉnh BottomSheet báo hiệu có thể vuốt để đóng
            dragHandle = {
                BottomSheetDefaults.DragHandle(color = colors.divider)
            }
        ) {
            // Rẽ nhánh nội dung bên trong BottomSheet theo loại bộ lọc đang mở
            when (sheetType) {
                // Bộ chọn lọc theo thành viên
                HistoryPickerSheet.MEMBER -> {
                    // Dựng giao diện chọn "Tất cả thành viên" hoặc từng thành viên cụ thể
                    FilterPickerSheetContent(
                        title = "Lọc theo thành viên",
                        subtitle = "Chọn thành viên đã trả hoặc nạp quỹ",
                        allOptionLabel = "Tất cả thành viên",
                        isAllSelected = localMemberId == null,
                        options = resolvedMembers,
                        selectedId = localMemberId,
                        onSelectAll = {
                            // Bỏ lọc thành viên cục bộ để hiển thị giao dịch của mọi thành viên
                            localMemberId = null
                            // Đồng bộ trạng thái bỏ lọc thành viên ra màn hình cha
                            onMemberSelected(null)
                            // Đóng BottomSheet sau khi hoàn tất lựa chọn
                            activePickerSheet = null
                        },
                        onSelectOption = { memberId ->
                            // Cập nhật mã thành viên lọc cục bộ sang mục vừa chọn
                            localMemberId = memberId
                            // Gửi mã thành viên mới ra callback màn hình cha
                            onMemberSelected(memberId)
                            // Đóng BottomSheet sau khi chọn
                            activePickerSheet = null
                        }
                    )
                }

                // Bộ chọn lọc theo tháng (chuẩn hóa "Tất cả" thành null để bỏ lọc)
                HistoryPickerSheet.MONTH -> {
                    // Chuyển mỗi tên tháng thành cặp (id, nhãn) giống nhau để truyền vào FilterPickerSheetContent
                    val monthOptions = resolvedMonths.map { it to it }
                    // Dựng danh sách các tháng khả dụng (không cần dòng allOptionLabel riêng vì đã có mục "Tất cả")
                    FilterPickerSheetContent(
                        title = "Lọc theo tháng",
                        subtitle = "Xem giao dịch theo mốc thời gian",
                        allOptionLabel = null,
                        isAllSelected = localMonthLabel == null,
                        options = monthOptions,
                        selectedId = localMonthLabel ?: monthText,
                        onSelectAll = {
                            // Xóa bộ lọc tháng cục bộ về null
                            localMonthLabel = null
                            // Đồng bộ trạng thái không lọc tháng ra màn hình cha
                            onMonthSelected(null)
                            // Đóng BottomSheet
                            activePickerSheet = null
                        },
                        onSelectOption = { month ->
                            // Chuẩn hóa giá trị "Tất cả" thành null để tắt bộ lọc tháng
                            val normalized = if (month == "Tất cả") null else month
                            // Cập nhật tháng lọc cục bộ sau khi chuẩn hóa
                            localMonthLabel = normalized
                            // Truyền nhãn tháng đã chuẩn hóa ra callback màn hình cha
                            onMonthSelected(normalized)
                            // Đóng BottomSheet sau khi chọn
                            activePickerSheet = null
                        }
                    )
                }

                // Bộ chọn lọc theo danh mục thu/chi
                HistoryPickerSheet.CATEGORY -> {
                    // Chuyển từng tên danh mục thành cặp (id, nhãn) dùng cho danh sách tùy chọn
                    val categoryOptions = resolvedCategories.map { it to it }
                    // Dựng giao diện chọn "Tất cả danh mục" hoặc một danh mục thu/chi cụ thể
                    FilterPickerSheetContent(
                        title = "Lọc theo danh mục",
                        subtitle = "Chọn loại khoản thu hoặc chi tiêu",
                        allOptionLabel = "Tất cả danh mục",
                        isAllSelected = localCategoryLabel == null,
                        options = categoryOptions,
                        selectedId = localCategoryLabel,
                        onSelectAll = {
                            // Xóa danh mục đang lọc cục bộ
                            localCategoryLabel = null
                            // Thông báo bỏ lọc danh mục ra màn hình cha
                            onCategorySelected(null)
                            // Đóng BottomSheet
                            activePickerSheet = null
                        },
                        onSelectOption = { category ->
                            // Lưu danh mục người dùng vừa chọn vào trạng thái cục bộ
                            localCategoryLabel = category
                            // Gửi danh mục vừa chọn ra callback màn hình cha
                            onCategorySelected(category)
                            // Đóng BottomSheet sau khi chọn
                            activePickerSheet = null
                        }
                    )
                }
            }
        }
    }
}

/**
 * Thanh tiêu đề phía trên của màn hình lịch sử gồm nút quay lại, tiêu đề, phụ đề tóm tắt và nút bật/tắt tìm kiếm.
 */
@Composable
private fun HistoryTopBar(
    title: String,
    subtitle: String,
    showBackButton: Boolean,
    isSearchActive: Boolean,
    hazeState: HazeState,
    onBackClick: () -> Unit,
    onSearchToggleClick: () -> Unit
) {
    // Lấy bảng màu chủ đề cho các nút kính và chữ trên thanh tiêu đề
    val colors = MaterialTheme.spendlyColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Nút quay lại hình tròn hiệu ứng kính (ẩn khi màn hình ở tab chính)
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

        // Tiêu đề chính và phụ đề thống kê số lượng giao dịch cùng mốc tháng
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Nút bật/tắt ô tìm kiếm, chuyển sang màu lavender và biểu tượng đóng khi đang hoạt động
        Box(
            modifier = Modifier
                .size(42.dp)
                .spendlyGlassSurface(
                    hazeState = hazeState,
                    shape = CircleShape,
                    tintColor = if (isSearchActive) colors.lavenderContainer else colors.glassContainer
                )
                .clickable(role = Role.Button, onClick = onSearchToggleClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                contentDescription = if (isSearchActive) "Đóng tìm kiếm" else "Tìm kiếm giao dịch",
                tint = if (isSearchActive) colors.deepLavender else colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Thanh tìm kiếm dạng viên thuốc hiệu ứng kính cho phép nhập từ khóa lọc giao dịch và xóa nhanh hoặc thu gọn thanh tìm kiếm.
 */
@Composable
private fun HistorySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearOrCollapse: () -> Unit,
    focusRequester: FocusRequester,
    hazeState: HazeState
) {
    // Lấy bảng màu chủ đề Spendly để đồng bộ màu biểu tượng, văn bản gợi ý và con trỏ nhập
    val colors = MaterialTheme.spendlyColors

    // Khung kính dạng viên thuốc (Pill) làm nền mờ cho thanh tìm kiếm
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        shape = SpendlyShapeTokens.Pill,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Sắp xếp ngang gồm biểu tượng tìm kiếm bên trái, ô nhập ở giữa và nút xóa/ẩn bên phải
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Biểu tượng kính lúp màu tím đậm báo hiệu vùng nhập từ khóa tìm kiếm
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.deepLavender,
                modifier = Modifier.size(20.dp)
            )
            // Tạo khoảng cách ngang 10dp giữa kính lúp và ô nhập liệu
            Spacer(modifier = Modifier.width(10.dp))

            // Vùng nhập từ khóa một dòng kèm văn bản gợi ý khi rỗng và gắn FocusRequester
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                // Chỉ hiển thị văn bản gợi ý (placeholder) khi người dùng chưa nhập ký tự nào
                if (query.isEmpty()) {
                    // Nhãn gợi ý màu chữ nhạt, tự cắt bằng dấu "..." nếu vượt quá một dòng
                    Text(
                        text = "Tìm giao dịch, thành viên, danh mục...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Ô nhập văn bản thuần một dòng, đổi màu con trỏ sang tím đậm và gắn FocusRequester để nhận focus tự động
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.deepLavender),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }

            // Nút xóa nhanh nội dung đang nhập hoặc ẩn thanh tìm kiếm nếu đã trống
            IconButton(
                onClick = onClearOrCollapse,
                modifier = Modifier.size(28.dp)
            ) {
                // Biểu tượng dấu X có mô tả trợ năng thay đổi theo việc ô tìm kiếm đang có chữ hay rỗng
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = if (query.isNotEmpty()) "Xóa từ khóa" else "Ẩn thanh tìm kiếm",
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Thanh chuyển đổi phân đoạn giúp chọn phạm vi hiển thị giao dịch (Tất cả, Nhóm, Cá nhân) với nền chuyển sắc nổi bật.
 */
@Composable
private fun ScopeSegmentedToggle(
    options: List<String>,
    selectedOption: String,
    hazeState: HazeState,
    onOptionSelected: (String) -> Unit
) {
    // Lấy bảng màu chủ đề Spendly cho màu chữ các tab phạm vi chưa chọn
    val colors = MaterialTheme.spendlyColors
    // Tạo dải màu chuyển sắc ngang Lavender -> Indigo dùng làm nền nổi bật cho tab đang chọn
    val activeBrush = Brush.horizontalGradient(
        colors = listOf(SpendlyLavender, SpendlyIndigo)
    )

    // Khung kính viên thuốc chia đều độ rộng cho các nút chuyển đổi phạm vi
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        shape = SpendlyShapeTokens.Pill,
        contentPadding = PaddingValues(4.dp)
    ) {
        // Sắp xếp các nút phạm vi nằm trên cùng một hàng ngang cách nhau 4dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vẽ từng tab phạm vi, làm nổi bật nền gradient khi đang chọn và báo sự kiện khi chạm
            options.forEach { option ->
                // So sánh không phân biệt chữ hoa/thường để xác định tùy chọn này có đang được chọn không
                val isSelected = option.equals(selectedOption, ignoreCase = true)
                // Ô tab chia đều chiều rộng (weight 1f), bo viên thuốc và gắn hành vi nhấn
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(SpendlyShapeTokens.Pill)
                        // Áp dụng nền chuyển sắc activeBrush nếu đang chọn, ngược lại giữ nền trong suốt
                        .then(
                            if (isSelected) {
                                Modifier.background(brush = activeBrush, shape = SpendlyShapeTokens.Pill)
                            } else {
                                Modifier.background(Color.Transparent)
                            }
                        )
                        // Gắn sự kiện chọn phạm vi kèm ngữ nghĩa Role.Tab cho hỗ trợ truy cập
                        .clickable(role = Role.Tab) { onOptionSelected(option) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Nhãn tên phạm vi: chữ trắng in đậm vừa khi đang chọn, màu mờ khi chưa chọn
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isSelected) Color.White else colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Thẻ lọc dạng viên thuốc hiệu ứng kính hiển thị biểu tượng, nhãn bộ lọc, trạng thái đang chọn và mũi tên mở danh sách chọn.
 */
@Composable
private fun HistoryFilterPill(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    showDropdownArrow: Boolean,
    hazeState: HazeState,
    onClick: () -> Unit
) {
    // Chọn màu nền kính, màu chữ và viền gradient theo trạng thái bộ lọc đang chọn hay mặc định
    val colors = MaterialTheme.spendlyColors
    // Đổi màu nền kính sang lavenderContainer khi bộ lọc đang kích hoạt, ngược lại dùng kính trong mặc định
    val tintColor = if (isSelected) {
        colors.lavenderContainer
    } else {
        colors.glassContainer
    }
    // Dùng màu tím đậm cho chữ/icon khi đang chọn để nổi bật, ngược lại dùng màu chữ chính
    val contentColor = if (isSelected) colors.deepLavender else colors.textPrimary
    // Tạo viền chuyển sắc tím-chàm khi đang chọn hoặc viền kính sáng mờ khi ở trạng thái thường
    val borderBrush = if (isSelected) {
        Brush.linearGradient(
            listOf(
                colors.primaryLavender.copy(alpha = 0.85f),
                colors.indigo.copy(alpha = 0.65f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                colors.glassBorderStart,
                colors.glassBorderEnd
            )
        )
    }

    // Chip lọc dạng viên thuốc gồm biểu tượng đại diện, nhãn giá trị và mũi tên thả xuống
    Row(
        modifier = Modifier
            .height(38.dp)
            // Phủ bề mặt kính mờ Haze hình viên thuốc với màu nền và viền gradient tương ứng trạng thái
            .spendlyGlassSurface(
                hazeState = hazeState,
                shape = SpendlyShapeTokens.Pill,
                tintColor = tintColor,
                borderBrush = borderBrush
            )
            // Nhận sự kiện chạm như nút bấm để mở bộ chọn tương ứng
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Biểu tượng đại diện cho loại bộ lọc (Thành viên, Tháng hoặc Danh mục)
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        // Nhãn tên bộ lọc hoặc giá trị đã chọn, in đậm vừa khi đang áp dụng lọc
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        // Chỉ hiển thị mũi tên thả xuống khi bộ lọc này mở danh sách lựa chọn
        if (showDropdownArrow) {
            // Biểu tượng mũi tên xuống độ mờ 80% gợi ý người dùng có thể nhấn để chọn mục
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Nút chip màu san hô dùng để xóa nhanh toàn bộ các bộ lọc đang áp dụng.
 */
@Composable
private fun ClearFilterChip(onClick: () -> Unit) {
    // Lấy bảng màu chủ đề Spendly để sử dụng nhóm màu san hô (coral) nổi bật cho thao tác xóa lọc
    val colors = MaterialTheme.spendlyColors

    // Nút chip dạng viên thuốc cao 38dp gồm biểu tượng hủy lọc và nhãn "Xóa bộ lọc"
    Row(
        modifier = Modifier
            .height(38.dp)
            // Cắt bo tròn hai đầu hình viên thuốc trước khi đổ nền và nhận hiệu ứng nhấn
            .clip(SpendlyShapeTokens.Pill)
            // Đổ màu nền san hô nhạt để tách biệt rõ với các chip lọc dạng kính
            .background(colors.coralContainer)
            // Kẻ viền mảnh 1dp màu san hô độ mờ 65% ôm theo bo tròn viên thuốc
            .border(
                width = 1.dp,
                color = colors.coral.copy(alpha = 0.65f),
                shape = SpendlyShapeTokens.Pill
            )
            // Kích hoạt callback xóa toàn bộ bộ lọc khi người dùng chạm vào chip
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Biểu tượng phễu lọc gạch chéo (FilterAltOff) biểu thị thao tác hủy toàn bộ bộ lọc
        Icon(
            imageVector = Icons.Rounded.FilterAltOff,
            contentDescription = null,
            tint = colors.coralDeep,
            modifier = Modifier.size(15.dp)
        )
        // Nhãn chữ "Xóa bộ lọc" in đậm vừa màu san hô đậm, giới hạn trên 1 dòng
        Text(
            text = "Xóa bộ lọc",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.coralDeep,
            maxLines = 1
        )
    }
}

/**
 * Thẻ tóm tắt trạng thái bộ lọc hiện tại kèm số lượng giao dịch khớp và nút đặt lại nhanh khi đang có bộ lọc hoạt động.
 */
@Composable
private fun FilterStatusSummaryCard(
    hasActiveFilter: Boolean,
    visibleCount: Int,
    scope: String,
    selectedMemberName: String?,
    selectedMonthLabel: String?,
    selectedCategoryLabel: String?,
    searchQuery: String,
    hazeState: HazeState,
    onClearClick: () -> Unit
) {
    // Ghép chuỗi tóm tắt các điều kiện lọc đang bật kèm số lượng giao dịch khớp
    val colors = MaterialTheme.spendlyColors
    val activeSummary = remember(
        hasActiveFilter,
        visibleCount,
        scope,
        selectedMemberName,
        selectedMonthLabel,
        selectedCategoryLabel,
        searchQuery
    ) {
        if (!hasActiveFilter) {
            "Hiển thị tất cả giao dịch ($visibleCount)"
        } else {
            val parts = buildList {
                if (scope != "Nhóm") add(scope)
                if (!selectedMemberName.isNullOrBlank()) add(extractShortDisplayName(selectedMemberName))
                if (!selectedMonthLabel.isNullOrBlank() && selectedMonthLabel != "Tất cả") add(selectedMonthLabel)
                if (!selectedCategoryLabel.isNullOrBlank()) add(selectedCategoryLabel)
                if (searchQuery.isNotBlank()) add("\"${searchQuery.trim()}\"")
            }
            "Bộ lọc: ${parts.joinToString(" · ")} ($visibleCount)"
        }
    }

    // Thẻ kính đổi màu nền giữa mint (mặc định) và lavender (đang lọc) kèm nút Đặt lại nhanh
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        shape = SpendlyShapeTokens.CardSmall,
        tintColor = if (hasActiveFilter) {
            colors.lavenderContainer.copy(alpha = if (colors.isDark) 0.55f else 0.72f)
        } else {
            colors.mintContainer.copy(alpha = if (colors.isDark) 0.45f else 0.55f)
        },
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = activeSummary,
                style = MaterialTheme.typography.labelMedium,
                color = if (hasActiveFilter) colors.onLavenderContainer else colors.mintDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (hasActiveFilter) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Đặt lại",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.deepLavender,
                    modifier = Modifier
                        .clip(SpendlyShapeTokens.Pill)
                        .clickable(role = Role.Button, onClick = onClearClick)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Thẻ nhóm các giao dịch theo cùng một ngày kèm nhãn tổng thu chi ròng và danh sách từng dòng giao dịch.
 */
@Composable
private fun TransactionDateGroupCard(
    group: TransactionDateGroup,
    hazeState: HazeState,
    onTransactionClicked: (HistoryTransactionItem) -> Unit
) {
    // Xác định màu nền và màu chữ cho nhãn tổng ròng tùy theo giá trị dương, bằng 0 hoặc âm
    val colors = MaterialTheme.spendlyColors
    // Kiểm tra tổng thu chi ròng trong ngày có dương (bắt đầu bằng dấu "+") hay không
    val isNetPositive = group.netTotalFormatted.startsWith("+")
    // Kiểm tra tổng thu chi ròng trong ngày có bằng 0 (bắt đầu bằng ký tự "0") hay không
    val isNetZero = group.netTotalFormatted.startsWith("0")
    // Chọn màu nền badge tổng ròng: xanh mint cho dương, lavender cho 0 và san hô cho âm
    val netBg = when {
        isNetPositive -> colors.mintContainer
        isNetZero -> colors.lavenderContainer
        else -> colors.coralContainer
    }
    // Chọn màu chữ tương ứng đảm bảo độ tương phản rõ ràng trên màu nền badge
    val netFg = when {
        isNetPositive -> colors.mintDeep
        isNetZero -> colors.onLavenderContainer
        else -> colors.coralDeep
    }

    // Thẻ kính gom nhóm tiêu đề ngày, tổng thu chi ròng và danh sách giao dịch trong ngày
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Phần đầu thẻ: tên mốc ngày bên trái và badge tổng ròng bên phải
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hiển thị tiêu đề ngày in đậm (ví dụ "Hôm nay", "Hôm qua" hoặc "01/11/2026")
            Text(
                text = group.dateHeader,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )

            // Khung viên thuốc nổi bật chứa tổng tiền thu chi ròng của nhóm ngày này
            Box(
                modifier = Modifier
                    .clip(SpendlyShapeTokens.Pill)
                    .background(netBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                // Văn bản tổng tiền ròng dùng kiểu chữ tiền tệ (moneyCaption) cho dễ so sánh số liệu
                Text(
                    text = group.netTotalFormatted,
                    style = SpendlyTextStyles.moneyCaption.copy(fontWeight = FontWeight.SemiBold),
                    color = netFg
                )
            }
        }

        // Tạo khoảng cách dọc 10dp giữa phần tiêu đề ngày và danh sách giao dịch bên dưới
        Spacer(modifier = Modifier.height(10.dp))

        // Hiển thị từng dòng giao dịch cùng đường kẻ mảnh ngăn cách giữa các mục
        group.transactions.forEachIndexed { index, item ->
            // Chỉ chèn đường kẻ phân cách từ giao dịch thứ 2 trở đi để không dư nét kẻ trên cùng
            if (index > 0) {
                // Đường kẻ ngang mảnh độ mờ 55% ngăn cách các dòng giao dịch trong cùng một ngày
                HorizontalDivider(
                    color = colors.divider.copy(alpha = 0.55f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Vẽ dòng thông tin chi tiết của một giao dịch và chuyển tiếp sự kiện chạm kèm đối tượng item
            HistoryTransactionRow(
                item = item,
                onClick = { onTransactionClicked(item) }
            )
        }
    }
}

/**
 * Hiển thị một dòng giao dịch trong danh sách lịch sử gồm biểu tượng loại giao dịch, tiêu đề, mô tả, số tiền và nhãn Thu/Chi.
 */
@Composable
private fun HistoryTransactionRow(
    item: HistoryTransactionItem,
    onClick: () -> Unit
) {
    // Chọn tông màu xanh mint (Thu) hoặc san hô (Chi) và ánh xạ loại giao dịch sang icon tương ứng
    val colors = MaterialTheme.spendlyColors
    // Màu nền ô biểu tượng: xanh mint nhạt cho khoản Thu, san hô nhạt cho khoản Chi
    val badgeBg = if (item.isIncome) colors.mintContainer else colors.coralContainer
    // Màu biểu tượng và nhãn phân loại đậm để nổi bật trên nền badgeBg
    val badgeFg = if (item.isIncome) colors.mintDeep else colors.coralDeep
    // Màu chữ của số tiền: xanh mint đậm với khoản Thu và san hô đậm với khoản Chi
    val amountColor = if (item.isIncome) colors.mintDeep else colors.coralDeep
    // Ánh xạ enum loại giao dịch (HistoryItemType) sang biểu tượng Material Rounded tương ứng
    val iconVector = when (item.type) {
        HistoryItemType.GROCERY -> Icons.Rounded.ShoppingBag
        HistoryItemType.INTERNET -> Icons.Rounded.Wifi
        HistoryItemType.DEPOSIT -> Icons.Rounded.Savings
        HistoryItemType.COFFEE -> Icons.Rounded.LocalCafe
        HistoryItemType.TAXI -> Icons.Rounded.DirectionsCar
    }

    // Dòng giao dịch có thể chạm: khung biểu tượng bên trái, nội dung ở giữa và số tiền bên phải
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SpendlyShapeTokens.CardSmall)
            // Cho phép người dùng chạm toàn bộ dòng để mở chi tiết giao dịch
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Biểu tượng danh mục giao dịch nằm trong ô vuông bo góc
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(SpendlyShapeTokens.CardSmall)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            // Vẽ biểu tượng danh mục kích thước 20dp căn giữa khung vuông bo góc
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = badgeFg,
                modifier = Modifier.size(20.dp)
            )
        }

        // Tiêu đề giao dịch và phụ đề người thực hiện, danh mục, thời gian
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Tên giao dịch in đậm vừa, giới hạn 1 dòng và tự cắt bằng dấu "..." nếu quá dài
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Dòng phụ đề hiển thị người thực hiện, danh mục và khung giờ với màu chữ nhạt
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Số tiền đã định dạng kèm nhãn phân loại Thu hoặc Chi
        Column(horizontalAlignment = Alignment.End) {
            // Số tiền định dạng VND in đậm căn phải theo kiểu chữ tiền tệ (moneySmall)
            Text(
                text = item.amountFormatted,
                style = SpendlyTextStyles.moneySmall.copy(fontWeight = FontWeight.Bold),
                color = amountColor,
                maxLines = 1
            )
            // Khoảng đệm dọc nhỏ 2dp tách số tiền với nhãn Thu/Chi bên dưới
            Spacer(modifier = Modifier.height(2.dp))
            // Nhãn nhỏ "Thu" hoặc "Chi" giúp phân biệt trực quan loại dòng tiền ngoài dấu và màu sắc
            Text(
                text = if (item.isIncome) "Thu" else "Chi",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = badgeFg
            )
        }
    }
}

/**
 * Thẻ trạng thái rỗng khi không có giao dịch nào phù hợp với bộ lọc hoặc chưa có dữ liệu, kèm nút xóa bộ lọc khi cần.
 */
@Composable
private fun EmptyHistoryStateCard(
    hasActiveFilter: Boolean,
    scope: String,
    hazeState: HazeState,
    onClearFilters: () -> Unit
) {
    // Lấy bảng màu chủ đề Spendly cho các phần tử trong thẻ trạng thái rỗng
    val colors = MaterialTheme.spendlyColors

    // Thẻ kính bao ngoài phần thông báo danh sách trống với khoảng đệm rộng thoáng
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
    ) {
        // Bố cục cột dọc căn giữa ngang chứa biểu tượng, tiêu đề, mô tả và nút xóa lọc
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Biểu tượng không tìm thấy giao dịch trong vòng tròn nền lavender
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.lavenderContainer),
                contentAlignment = Alignment.Center
            ) {
                // Biểu tượng kính lúp gạch chéo (SearchOff) minh họa không có kết quả khớp
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = colors.deepLavender,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Tiêu đề và hướng dẫn thay đổi linh hoạt theo phạm vi Cá nhân hoặc trạng thái lọc
            Text(
                text = if (scope == "Cá nhân" && hasActiveFilter) {
                    "Chưa có giao dịch cá nhân phù hợp"
                } else {
                    "Không tìm thấy giao dịch nào"
                },
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            // Dòng giải thích gợi ý đổi bộ lọc nếu đang lọc, hoặc thông báo chờ dữ liệu mới khi danh sách gốc trống
            Text(
                text = if (hasActiveFilter) {
                    "Thử thay đổi bộ lọc thành viên, danh mục, tháng hoặc từ khóa tìm kiếm."
                } else {
                    "Các khoản thu và chi tiêu mới của nhóm sẽ tự động hiển thị tại đây."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )

            // Chỉ hiện nút xóa toàn bộ bộ lọc khi đang có ít nhất một bộ lọc hoạt động
            if (hasActiveFilter) {
                // Khoảng trống 4dp tăng độ thoáng phía trên nút hành động
                Spacer(modifier = Modifier.height(4.dp))
                // Nút viền OUTLINED cho phép đặt lại toàn bộ bộ lọc về mặc định chỉ với một chạm
                SpendlyButton(
                    text = "Xóa toàn bộ bộ lọc",
                    onClick = onClearFilters,
                    style = SpendlyButtonStyle.OUTLINED,
                    leadingIcon = Icons.Rounded.FilterAltOff,
                    height = 44.dp
                )
            }
        }
    }
}

/**
 * Nội dung bên trong ModalBottomSheet cho phép chọn tùy chọn lọc theo thành viên, tháng hoặc danh mục.
 */
@Composable
private fun FilterPickerSheetContent(
    title: String,
    subtitle: String,
    allOptionLabel: String?,
    isAllSelected: Boolean,
    options: List<Pair<String, String>>,
    selectedId: String?,
    onSelectAll: () -> Unit,
    onSelectOption: (String) -> Unit
) {
    // Lấy bảng màu chủ đề Spendly dùng cho văn bản và nút trong nội dung hộp thoại lọc
    val colors = MaterialTheme.spendlyColors

    // Cột dọc chứa nội dung BottomSheet, tự cộng đệm tránh thanh điều hướng hệ thống ở cạnh dưới
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Phần đầu hiển thị tiêu đề, mô tả và nút Đặt lại khi đang chọn mục cụ thể
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cụm tiêu đề và phụ đề nằm bên trái, giãn chiếm phần không gian còn lại nhờ weight(1f)
            Column(modifier = Modifier.weight(1f)) {
                // Tiêu đề lớn cho biết loại bộ lọc đang thao tác (Thành viên / Tháng / Danh mục)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                // Dòng mô tả ngắn hướng dẫn người dùng chọn tiêu chí lọc
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
            // Chỉ hiện nút "Đặt lại" khi bộ lọc có tùy chọn "Tất cả" và hiện đang chọn một mục cụ thể
            if (allOptionLabel != null && !isAllSelected) {
                // Nút chữ màu tím đậm đưa bộ lọc hiện tại quay về trạng thái không lọc (chọn tất cả)
                TextButton(onClick = onSelectAll) {
                    Text(
                        text = "Đặt lại",
                        color = colors.deepLavender
                    )
                }
            }
        }

        // Hiển thị hàng chọn "Tất cả" nếu bộ lọc hỗ trợ bỏ chọn toàn bộ
        if (allOptionLabel != null) {
            // Hàng tùy chọn "Tất cả ..." nằm đầu tiên, sáng nổi bật khi isAllSelected = true
            PickerOptionRow(
                label = allOptionLabel,
                isSelected = isAllSelected,
                onClick = onSelectAll
            )
        }

        // Hiển thị thông báo khi danh sách rỗng hoặc duyệt từng tùy chọn để người dùng chọn
        if (options.isEmpty()) {
            // Thông báo dự phòng khi chưa có tùy chọn lọc nào trong danh sách options
            Text(
                text = "Không có dữ liệu tùy chọn khả dụng.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            // Duyệt từng cặp (mã định danh, nhãn hiển thị) để dựng danh sách hàng tùy chọn
            options.forEach { (optionId, optionLabel) ->
                // Vẽ hàng chọn dạng radio; chỉ đánh dấu đang chọn khi không ở chế độ Tất cả và mã trùng selectedId
                PickerOptionRow(
                    label = optionLabel,
                    isSelected = !isAllSelected && selectedId == optionId,
                    onClick = { onSelectOption(optionId) }
                )
            }
        }
    }
}

/**
 * Một dòng tùy chọn trong hộp thoại chọn bộ lọc, làm nổi bật nền và hiển thị dấu tích khi đang được chọn.
 */
@Composable
private fun PickerOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Xác định màu nền và viền làm nổi bật tùy chọn đang được chọn
    val colors = MaterialTheme.spendlyColors
    val bgColor = if (isSelected) colors.lavenderContainer else colors.surface
    val borderColor = if (isSelected) colors.primaryLavender else colors.divider

    // Hàng chọn dạng radio gồm tên mục và vòng tròn dấu tích ở bên phải khi đang chọn
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SpendlyShapeTokens.CardMedium)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = SpendlyShapeTokens.CardMedium)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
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

/**
 * Thanh điều hướng dưới cùng hiệu ứng kính với 4 tab (Trang chủ, Lịch sử, Báo cáo, Cá nhân) khi hiển thị màn hình độc lập.
 */
@Composable
private fun HistoryLegacyGlassBottomBar(
    selectedTab: BottomNavTab,
    hazeState: HazeState,
    onTabSelected: (BottomNavTab) -> Unit
) {
    // Thanh điều hướng kính nổi phía dưới khi màn hình lịch sử được mở độc lập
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
        // Danh sách 4 tab điều hướng chính kèm nhãn và biểu tượng tương ứng
        val tabs = listOf(
            Triple(BottomNavTab.HOME, "Trang chủ", Icons.Rounded.Home),
            Triple(BottomNavTab.HISTORY, "Lịch sử", Icons.Rounded.History),
            Triple(BottomNavTab.REPORTS, "Báo cáo", Icons.Rounded.BarChart),
            Triple(BottomNavTab.PROFILE, "Cá nhân", Icons.Rounded.Person)
        )
        // Vẽ từng tab với nền viên thuốc làm nổi bật biểu tượng đang được chọn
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
 * Lọc danh sách các nhóm giao dịch theo từ khóa tìm kiếm, phạm vi, thành viên, danh mục và tháng, đồng thời tính lại tổng ròng nếu nhóm bị lọc bớt.
 */
private fun filterTransactionGroups(
    groups: List<TransactionDateGroup>,
    query: String,
    scope: String,
    selectedMemberName: String?,
    selectedCategory: String?,
    selectedMonth: String?,
    currentMonthText: String
): List<TransactionDateGroup> {
    // Loại bỏ khoảng trắng thừa ở hai đầu từ khóa tìm kiếm
    val trimmedQuery = query.trim()

    // Duyệt từng nhóm ngày bằng mapNotNull để vừa lọc danh sách giao dịch vừa tự loại các nhóm rỗng/không khớp
    return groups.mapNotNull { group ->
        // Bỏ qua nhóm ngày không khớp với tháng đang lọc
        if (!matchesMonthHeader(group.dateHeader, selectedMonth, currentMonthText)) {
            // Trả về null để mapNotNull loại hoàn toàn nhóm ngày ngoài mốc tháng đã chọn
            return@mapNotNull null
        }

        // Lọc các giao dịch thỏa đồng thời từ khóa, thành viên, danh mục và phạm vi
        val matchingItems = group.transactions.filter { item ->
            // Khớp từ khóa nếu ô tìm kiếm trống hoặc từ khóa xuất hiện (không phân biệt hoa/thường) ở tiêu đề, mô tả hay số tiền
            val matchQuery = trimmedQuery.isEmpty() ||
                item.title.contains(trimmedQuery, ignoreCase = true) ||
                item.subtitle.contains(trimmedQuery, ignoreCase = true) ||
                item.amountFormatted.contains(trimmedQuery, ignoreCase = true)

            // Khớp thành viên nếu không lọc theo thành viên hoặc giao dịch có liên quan đến tên thành viên đang chọn
            val matchMember = selectedMemberName.isNullOrBlank() ||
                matchesMemberItem(item, selectedMemberName)

            // Khớp danh mục nếu không lọc theo danh mục hoặc giao dịch thuộc danh mục đang chọn
            val matchCategory = selectedCategory.isNullOrBlank() ||
                matchesCategoryItem(item, selectedCategory)

            // Kiểm tra giao dịch có thuộc phạm vi hiển thị đang chọn ("Tất cả", "Nhóm" hay "Cá nhân") hay không
            val matchScope = matchesScopeItem(item, scope)

            // Chỉ giữ lại giao dịch khi thỏa mãn đồng thời cả 4 điều kiện lọc (phép toán logic AND)
            matchQuery && matchMember && matchCategory && matchScope
        }

        // Bỏ nhóm rỗng, giữ nguyên nếu khớp tất cả hoặc tính lại tổng thu chi ròng cho nhóm bị lọc bớt
        if (matchingItems.isEmpty()) {
            // Không còn giao dịch nào khớp trong ngày nên trả về null để ẩn luôn thẻ ngày này
            null
        } else if (matchingItems.size == group.transactions.size) {
            // Toàn bộ giao dịch trong ngày đều khớp nên giữ nguyên nhóm gốc mà không cần tính lại tổng tiền
            group
        } else {
            // Cộng tổng có dấu (Thu là dương, Chi là âm) cho riêng tập giao dịch còn lại sau khi lọc
            val filteredNet = matchingItems.sumOf { parseSignedVnd(it.amountFormatted, it.isIncome) }
            // Xác định dấu hiển thị: "+" cho tổng dương, "-" cho tổng âm và chuỗi rỗng khi tổng bằng 0
            val prefix = if (filteredNet > 0L) "+" else if (filteredNet < 0L) "-" else ""
            // Khởi tạo nhóm ngày mới với tổng thu chi ròng đã định dạng VND bằng FintechAlgorithm và danh sách đã lọc
            TransactionDateGroup(
                dateHeader = group.dateHeader,
                netTotalFormatted = "$prefix${FintechAlgorithm.formatVnd(abs(filteredNet))}",
                transactions = matchingItems
            )
        }
    }
}

/**
 * Kiểm tra tiêu đề ngày của nhóm giao dịch (bao gồm "Hôm nay", "Hôm qua" hoặc chuỗi ngày) có khớp với tháng đang lọc hay không.
 */
private fun matchesMonthHeader(
    dateHeader: String,
    selectedMonth: String?,
    currentMonthText: String
): Boolean {
    // Cho qua tất cả các ngày khi chưa chọn tháng hoặc đang chọn "Tất cả"
    if (selectedMonth.isNullOrBlank() || selectedMonth.equals("Tất cả", ignoreCase = true)) {
        return true
    }
    // Đối chiếu các mốc tương đối "Hôm nay"/"Hôm qua" với nhãn tháng hiện tại
    if (dateHeader.equals("Hôm nay", ignoreCase = true) || dateHeader.equals("Hôm qua", ignoreCase = true)) {
        return selectedMonth.equals(currentMonthText, ignoreCase = true) ||
            extractMonthToken(selectedMonth) == extractMonthToken(currentMonthText)
    }
    // So khớp chuỗi tháng/năm hoặc mã tháng 2 chữ số trong tiêu đề ngày
    val monthYearToken = selectedMonth.removePrefix("Tháng ").trim()
    val monthOnlyToken = extractMonthToken(selectedMonth)
    return dateHeader.contains(monthYearToken, ignoreCase = true) ||
        (monthOnlyToken.isNotBlank() && dateHeader.contains("/$monthOnlyToken/", ignoreCase = true)) ||
        (monthOnlyToken.isNotBlank() && dateHeader.endsWith("/$monthOnlyToken", ignoreCase = true))
}

/**
 * Trích xuất chuỗi số tháng gồm 2 chữ số (ví dụ `"11"`) từ nhãn tháng như `"Tháng 11/2026"`.
 */
private fun extractMonthToken(monthLabel: String): String {
    // Bỏ tiền tố "Tháng " và thêm số 0 ở đầu nếu tháng chỉ có 1 chữ số
    val cleaned = monthLabel.removePrefix("Tháng ").trim()
    return cleaned.substringBefore("/").padStart(2, '0')
}

/**
 * Kiểm tra giao dịch có liên quan đến thành viên được chọn dựa trên họ tên đầy đủ hoặc tên gọi rút gọn.
 */
private fun matchesMemberItem(item: HistoryTransactionItem, memberName: String): Boolean {
    // Ưu tiên khớp họ tên đầy đủ trong mô tả hoặc tiêu đề giao dịch
    if (item.subtitle.contains(memberName, ignoreCase = true) ||
        item.title.contains(memberName, ignoreCase = true)
    ) {
        return true
    }
    // Dự phòng khớp theo tên rút gọn (từ 2 ký tự trở lên) trong dòng mô tả
    val shortName = extractShortDisplayName(memberName)
    return shortName.length >= 2 && item.subtitle.contains(shortName, ignoreCase = true)
}

/**
 * Kiểm tra giao dịch có thuộc danh mục được chọn thông qua so khớp chuỗi tiêu đề/mô tả hoặc ánh xạ theo loại biểu tượng giao dịch.
 */
private fun matchesCategoryItem(item: HistoryTransactionItem, category: String): Boolean {
    // Khớp trực tiếp tên danh mục nếu xuất hiện trong mô tả hoặc tiêu đề
    if (item.subtitle.contains(category, ignoreCase = true) ||
        item.title.contains(category, ignoreCase = true)
    ) {
        return true
    }
    // Dự phòng ánh xạ tên danh mục sang loại biểu tượng giao dịch và cờ khoản thu
    return when (category.lowercase()) {
        "ăn uống", "cà phê" -> !item.isIncome && (item.type == HistoryItemType.COFFEE || item.type == HistoryItemType.GROCERY)
        "di chuyển", "đi lại" -> !item.isIncome && item.type == HistoryItemType.TAXI
        "nhà ở", "sinh hoạt", "internet" -> !item.isIncome && item.type == HistoryItemType.INTERNET
        "mua sắm", "giải trí", "y tế", "giáo dục", "khác" -> !item.isIncome && item.type == HistoryItemType.GROCERY
        "thu quỹ", "nạp quỹ", "khoản thu" -> item.isIncome || item.type == HistoryItemType.DEPOSIT
        else -> false
    }
}

/**
 * Kiểm tra giao dịch có phù hợp với phạm vi lọc đã chọn ("Cá nhân", "Nhóm" hoặc "Tất cả").
 */
private fun matchesScopeItem(item: HistoryTransactionItem, scope: String): Boolean {
    // Phân biệt giao dịch Cá nhân và Nhóm dựa vào từ khóa trong mô tả/tiêu đề; phạm vi khác luôn khớp
    return when (scope) {
        "Cá nhân" -> item.subtitle.contains("Cá nhân", ignoreCase = true) ||
            item.subtitle.contains("Riêng", ignoreCase = true) ||
            item.title.contains("Cá nhân", ignoreCase = true)
        "Nhóm" -> !item.subtitle.contains("Cá nhân", ignoreCase = true)
        else -> true
    }
}

/**
 * Trích xuất danh sách thành viên không trùng lặp từ chuỗi mô tả giao dịch khi không được truyền sẵn danh sách thành viên.
 */
private fun extractMembersFromGroups(groups: List<TransactionDateGroup>): List<Pair<String, String>> {
    // Tập từ khóa danh mục/thời gian cần loại bỏ để tránh nhận nhầm là tên thành viên
    val nonMemberTokens = setOf(
        "hôm nay", "hôm qua", "ăn uống", "di chuyển", "đi lại", "nhà ở",
        "mua sắm", "giải trí", "y tế", "giáo dục", "sinh hoạt", "thu quỹ", "khác"
    )
    val seen = linkedSetOf<String>()
    // Tách các đoạn trong subtitle theo dấu "·", làm sạch hậu tố và lấy tên thành viên hợp lệ đầu tiên
    groups.forEach { group ->
        group.transactions.forEach { item ->
            val segments = item.subtitle.split("·").map { it.trim() }
            for (segment in segments) {
                val cleaned = segment
                    .removeSuffix("đã trả")
                    .removeSuffix("nạp quỹ")
                    .trim()
                val looksLikeDateOrTime = cleaned.matches(Regex("""\d{1,2}[:/]\d{1,2}(/\d{2,4})?"""))
                if (cleaned.isNotBlank() &&
                    !looksLikeDateOrTime &&
                    cleaned.lowercase() !in nonMemberTokens
                ) {
                    seen.add(cleaned)
                    break
                }
            }
        }
    }
    // Chuyển tập tên thành viên duy nhất sang cặp (id, tên hiển thị)
    return seen.map { it to it }
}

/**
 * Tạo danh sách tùy chọn lọc theo tháng không trùng lặp, đảm bảo luôn bao gồm nhãn tháng hiện tại.
 */
private fun buildResolvedMonthOptions(
    availableMonths: List<String>,
    monthText: String
): List<String> {
    // Đảm bảo tháng hiện tại luôn xuất hiện đầu tiên nếu chưa có trong danh sách truyền vào
    val result = mutableListOf<String>()
    if (monthText.isNotBlank() && monthText !in availableMonths) {
        result.add(monthText)
    }
    // Nối các tùy chọn tháng còn lại và loại bỏ mục trùng lặp
    availableMonths.forEach { option ->
        if (option !in result) {
            result.add(option)
        }
    }
    return result
}

/**
 * Lấy tên gọi ngắn gọn (từ cuối cùng trong họ tên đầy đủ) để hiển thị gọn trên nhãn bộ lọc.
 */
private fun extractShortDisplayName(fullName: String): String {
    // Tách họ tên theo khoảng trắng và lấy từ cuối cùng làm tên rút gọn
    return fullName.trim().split(Regex("\\s+")).lastOrNull().orEmpty().ifBlank { fullName }
}

/**
 * Chuyển đổi chuỗi số tiền VND đã định dạng sang giá trị Long có dấu (dương với khoản thu, âm với khoản chi).
 */
private fun parseSignedVnd(formatted: String, isIncome: Boolean): Long {
    // Lọc lấy các chữ số, chuyển sang Long và gắn dấu dương (Thu) hoặc âm (Chi)
    val digits = formatted.filter { it.isDigit() }
    val magnitude = digits.toLongOrNull() ?: 0L
    return if (isIncome) magnitude else -magnitude
}

/**
 * Khởi tạo dữ liệu lịch sử giao dịch mẫu phân nhóm theo ngày dùng làm giá trị mặc định khi chưa có dữ liệu truyền vào.
 */
private fun buildDefaultHistoryGroups(): List<TransactionDateGroup> {
    // Trả về danh sách các nhóm giao dịch mẫu theo ngày dùng làm dữ liệu mặc định
    return listOf(
        TransactionDateGroup(
            dateHeader = "Hôm nay",
            netTotalFormatted = "-850.000 đ",
            transactions = listOf(
                HistoryTransactionItem(
                    id = "1",
                    title = "Mua linh kiện & module đồ án",
                    subtitle = "Lê Văn Hùng · Khác · 09:30",
                    amountFormatted = "-850.000 đ",
                    isIncome = false,
                    type = HistoryItemType.GROCERY
                )
            )
        ),
        TransactionDateGroup(
            dateHeader = "Hôm qua",
            netTotalFormatted = "-330.000 đ",
            transactions = listOf(
                HistoryTransactionItem(
                    id = "2",
                    title = "Tiền phòng thảo luận & Internet",
                    subtitle = "Lý Việt Linh · Nhà ở · 14:15",
                    amountFormatted = "-330.000 đ",
                    isIncome = false,
                    type = HistoryItemType.INTERNET
                )
            )
        ),
        TransactionDateGroup(
            dateHeader = "01/11/2026",
            netTotalFormatted = "+5.000.000 đ",
            transactions = listOf(
                HistoryTransactionItem(
                    id = "3",
                    title = "Đóng quỹ dự án đợt 1",
                    subtitle = "Lê Văn Hùng · Thu quỹ · 10:00",
                    amountFormatted = "+5.000.000 đ",
                    isIncome = true,
                    type = HistoryItemType.DEPOSIT
                )
            )
        ),
        TransactionDateGroup(
            dateHeader = "28/10/2026",
            netTotalFormatted = "-145.000 đ",
            transactions = listOf(
                HistoryTransactionItem(
                    id = "4",
                    title = "Taxi đi in ấn tài liệu đồ án",
                    subtitle = "Nguyễn Phan Tấn Đạt · Đi lại · 16:30",
                    amountFormatted = "-145.000 đ",
                    isIncome = false,
                    type = HistoryItemType.TAXI
                )
            )
        ),
        TransactionDateGroup(
            dateHeader = "25/10/2026",
            netTotalFormatted = "-185.000 đ",
            transactions = listOf(
                HistoryTransactionItem(
                    id = "5",
                    title = "Cà phê & nước họp nhóm đồ án",
                    subtitle = "Lê Trung Bình · Ăn uống · 15:20",
                    amountFormatted = "-185.000 đ",
                    isIncome = false,
                    type = HistoryItemType.COFFEE
                )
            )
        ),
        TransactionDateGroup(
            dateHeader = "24/10/2026",
            netTotalFormatted = "+5.000.000 đ",
            transactions = listOf(
                HistoryTransactionItem(
                    id = "6",
                    title = "Đóng quỹ dự án đợt 1",
                    subtitle = "Lý Việt Linh · Thu quỹ · 09:15",
                    amountFormatted = "+5.000.000 đ",
                    isIncome = true,
                    type = HistoryItemType.DEPOSIT
                )
            )
        )
    )
}

// ====================== PREVIEW ======================

/**
 * Bản xem trước màn hình Lịch sử giao dịch ở chế độ sáng với danh sách thành viên mẫu.
 */
@Preview(
    name = "13 · Lịch sử giao dịch (Spendly Light)",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun TransactionHistoryScreenPreview() {
    // Dựng bản xem trước màn hình lịch sử ở chế độ sáng kèm danh sách 4 thành viên mẫu
    Nhoms8Theme {
        TransactionHistoryScreen(
            availableMembers = listOf(
                "1" to "Lê Văn Hùng",
                "2" to "Lý Việt Linh",
                "3" to "Nguyễn Phan Tấn Đạt",
                "4" to "Lê Trung Bình"
            )
        )
    }
}

/**
 * Bản xem trước màn hình Lịch sử giao dịch ở chế độ tối đang áp dụng từ khóa tìm kiếm, lọc danh mục và hiển thị thanh điều hướng dưới.
 */
@Preview(
    name = "13b · Lịch sử giao dịch (Dark + Filtered)",
    showBackground = true,
    widthDp = 412,
    heightDp = 860
)
@Composable
private fun TransactionHistoryDarkFilteredPreview() {
    // Dựng bản xem trước chế độ tối khi đang tìm theo từ khóa, lọc danh mục và bật thanh điều hướng dưới
    SpendlyTheme(darkTheme = true) {
        TransactionHistoryScreen(
            searchQuery = "đồ án",
            selectedCategoryLabel = "Ăn uống",
            showBottomBar = true
        )
    }
}
