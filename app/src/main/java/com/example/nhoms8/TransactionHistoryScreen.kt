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
    // Khởi tạo bảng màu giao diện, trạng thái làm mờ kính, bộ điều hướng quay lại và focus ô tìm kiếm
    val colors = MaterialTheme.spendlyColors
    val hazeState = rememberHazeState()
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val searchFocusRequester = remember { FocusRequester() }

    // Lưu trữ trạng thái tìm kiếm, các bộ lọc cục bộ, bottom sheet đang mở và tab điều hướng
    var localSearchQuery by rememberSaveable { mutableStateOf(searchQuery) }
    var isSearchExpanded by rememberSaveable { mutableStateOf(searchQuery.isNotBlank()) }
    var localScope by rememberSaveable { mutableStateOf(selectedScope) }
    var localMemberId by rememberSaveable { mutableStateOf(selectedMemberId) }
    var localCategoryLabel by rememberSaveable { mutableStateOf(selectedCategoryLabel) }
    var localMonthLabel by rememberSaveable { mutableStateOf(selectedMonthLabel) }
    var activePickerSheet by remember { mutableStateOf<HistoryPickerSheet?>(null) }
    var selectedNavTab by rememberSaveable { mutableStateOf(BottomNavTab.HISTORY) }

    // Đồng bộ trạng thái bộ lọc cục bộ khi các tham số truyền từ màn hình cha thay đổi
    LaunchedEffect(searchQuery) {
        localSearchQuery = searchQuery
        if (searchQuery.isNotBlank()) {
            isSearchExpanded = true
        }
    }
    LaunchedEffect(selectedScope) { localScope = selectedScope }
    LaunchedEffect(selectedMemberId) { localMemberId = selectedMemberId }
    LaunchedEffect(selectedCategoryLabel) { localCategoryLabel = selectedCategoryLabel }
    LaunchedEffect(selectedMonthLabel) { localMonthLabel = selectedMonthLabel }

    // Chuẩn bị nguồn dữ liệu giao dịch và suy diễn danh sách tùy chọn thành viên, danh mục, tháng
    val defaultGroups = remember { buildDefaultHistoryGroups() }
    val baseGroups = transactionGroups ?: defaultGroups

    val resolvedMembers = remember(availableMembers, baseGroups) {
        if (availableMembers.isNotEmpty()) {
            availableMembers
        } else {
            extractMembersFromGroups(baseGroups)
        }
    }

    val resolvedCategories = remember(availableCategories) {
        availableCategories.ifEmpty { DEFAULT_HISTORY_CATEGORIES }
    }

    val resolvedMonths = remember(availableMonths, monthText) {
        buildResolvedMonthOptions(availableMonths, monthText)
    }

    val selectedMemberName = remember(localMemberId, resolvedMembers) {
        localMemberId?.let { id ->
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
        if (transactionGroups == null) baseGroups.sumOf { it.transactions.size }
        else maxOf(totalTransactionsCount, baseGroups.sumOf { it.transactions.size })
    }
    val visibleTransactionCount = remember(filteredGroups) {
        filteredGroups.sumOf { it.transactions.size }
    }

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
        localScope = "Nhóm"
        localMemberId = null
        localCategoryLabel = null
        localMonthLabel = null
        // Thông báo đặt lại trạng thái ra các callback bên ngoài
        onSearchQueryChange("")
        onScopeSelected("Nhóm")
        onMemberSelected(null)
        onCategorySelected(null)
        onMonthSelected(null)
        onClearFilterClicked()
    }

    // Xử lý sự kiện quay lại: dùng backDispatcher hệ thống nếu không truyền callback riêng
    val handleBack: () -> Unit = {
        if (onBackClicked === DefaultHistoryBackAction) {
            backDispatcher?.onBackPressed()
        } else {
            onBackClicked()
        }
    }

    // Bố cục chính trên nền hữu cơ hỗ trợ hiệu ứng kính mờ và danh sách cuộn LazyColumn
    OrganicBackground(
        modifier = modifier.fillMaxSize(),
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = if (showBottomBar) 24.dp else 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Thanh tiêu đề hiển thị số giao dịch khớp và nút bật/tắt ô tìm kiếm
                item(key = "top_bar") {
                    HistoryTopBar(
                        title = "Lịch sử giao dịch",
                        subtitle = if (hasActiveFilter) {
                            "$visibleTransactionCount/$rawTransactionCount giao dịch · ${localMonthLabel ?: monthText}"
                        } else {
                            "$visibleTransactionCount giao dịch · ${localMonthLabel ?: monthText}"
                        },
                        showBackButton = showBackButton,
                        isSearchActive = isSearchExpanded || localSearchQuery.isNotBlank(),
                        hazeState = hazeState,
                        onBackClick = handleBack,
                        onSearchToggleClick = {
                            // Mở rộng ô tìm kiếm hoặc đóng lại kèm xóa từ khóa đang nhập
                            val expanding = !isSearchExpanded
                            isSearchExpanded = expanding
                            if (expanding) {
                                onSearchClicked()
                            } else if (localSearchQuery.isNotEmpty()) {
                                localSearchQuery = ""
                                onSearchQueryChange("")
                            }
                        }
                    )
                }

                // Thanh tìm kiếm thu gọn/mở rộng có hiệu ứng và tự động focus khi mở
                item(key = "collapsible_search") {
                    AnimatedVisibility(
                        visible = isSearchExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        LaunchedEffect(isSearchExpanded) {
                            if (isSearchExpanded) {
                                runCatching { searchFocusRequester.requestFocus() }
                            }
                        }

                        HistorySearchBar(
                            query = localSearchQuery,
                            onQueryChange = { updated ->
                                localSearchQuery = updated
                                onSearchQueryChange(updated)
                            },
                            onClearOrCollapse = {
                                if (localSearchQuery.isNotEmpty()) {
                                    localSearchQuery = ""
                                    onSearchQueryChange("")
                                } else {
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
                    ScopeSegmentedToggle(
                        options = HISTORY_SCOPE_OPTIONS,
                        selectedOption = localScope,
                        hazeState = hazeState,
                        onOptionSelected = { scope ->
                            localScope = scope
                            onScopeSelected(scope)
                        }
                    )
                }

                // Hàng chip lọc cuộn ngang theo thành viên, tháng, danh mục và nút xóa bộ lọc
                item(key = "filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val memberLabel = selectedMemberName?.let(::extractShortDisplayName) ?: "Thành viên"
                        HistoryFilterPill(
                            label = memberLabel,
                            icon = Icons.Rounded.PersonOutline,
                            isSelected = localMemberId != null,
                            showDropdownArrow = true,
                            hazeState = hazeState,
                            onClick = {
                                onFilterMemberClicked()
                                activePickerSheet = HistoryPickerSheet.MEMBER
                            }
                        )

                        val monthPillLabel = if (localMonthLabel != null && localMonthLabel != "Tất cả") {
                            localMonthLabel!!
                        } else {
                            "Tháng"
                        }
                        HistoryFilterPill(
                            label = monthPillLabel,
                            icon = Icons.Rounded.CalendarMonth,
                            isSelected = localMonthLabel != null && localMonthLabel != "Tất cả",
                            showDropdownArrow = true,
                            hazeState = hazeState,
                            onClick = {
                                onFilterMonthClicked()
                                activePickerSheet = HistoryPickerSheet.MONTH
                            }
                        )

                        HistoryFilterPill(
                            label = localCategoryLabel ?: "Danh mục",
                            icon = Icons.Rounded.Category,
                            isSelected = localCategoryLabel != null,
                            showDropdownArrow = true,
                            hazeState = hazeState,
                            onClick = {
                                onFilterCategoryClicked()
                                activePickerSheet = HistoryPickerSheet.CATEGORY
                            }
                        )

                        if (hasActiveFilter) {
                            ClearFilterChip(onClick = ::resetAllFilters)
                        }
                    }
                }

                // Thẻ tóm tắt các điều kiện lọc đang áp dụng kèm số lượng kết quả
                item(key = "filter_status_banner") {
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
                    item(key = "empty_filter_state") {
                        EmptyHistoryStateCard(
                            hasActiveFilter = hasActiveFilter,
                            scope = localScope,
                            hazeState = hazeState,
                            onClearFilters = ::resetAllFilters
                        )
                    }
                } else {
                    itemsIndexed(
                        items = filteredGroups,
                        key = { index, group -> "${index}_${group.dateHeader}" }
                    ) { _, group ->
                        TransactionDateGroupCard(
                            group = group,
                            hazeState = hazeState,
                            onTransactionClicked = onTransactionClicked
                        )
                    }

                    // Dòng gợi ý chạm giao dịch ở cuối danh sách
                    item(key = "touch_hint_footer") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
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
                HistoryLegacyGlassBottomBar(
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

    // Hiển thị ModalBottomSheet cho bộ chọn Thành viên, Tháng hoặc Danh mục khi người dùng chạm chip lọc
    activePickerSheet?.let { sheetType ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activePickerSheet = null },
            sheetState = sheetState,
            shape = SpendlyShapeTokens.BottomSheet,
            containerColor = colors.surfaceElevated,
            contentColor = colors.textPrimary,
            dragHandle = {
                BottomSheetDefaults.DragHandle(color = colors.divider)
            }
        ) {
            when (sheetType) {
                // Bộ chọn lọc theo thành viên
                HistoryPickerSheet.MEMBER -> {
                    FilterPickerSheetContent(
                        title = "Lọc theo thành viên",
                        subtitle = "Chọn thành viên đã trả hoặc nạp quỹ",
                        allOptionLabel = "Tất cả thành viên",
                        isAllSelected = localMemberId == null,
                        options = resolvedMembers,
                        selectedId = localMemberId,
                        onSelectAll = {
                            localMemberId = null
                            onMemberSelected(null)
                            activePickerSheet = null
                        },
                        onSelectOption = { memberId ->
                            localMemberId = memberId
                            onMemberSelected(memberId)
                            activePickerSheet = null
                        }
                    )
                }

                // Bộ chọn lọc theo tháng (chuẩn hóa "Tất cả" thành null để bỏ lọc)
                HistoryPickerSheet.MONTH -> {
                    val monthOptions = resolvedMonths.map { it to it }
                    FilterPickerSheetContent(
                        title = "Lọc theo tháng",
                        subtitle = "Xem giao dịch theo mốc thời gian",
                        allOptionLabel = null,
                        isAllSelected = localMonthLabel == null,
                        options = monthOptions,
                        selectedId = localMonthLabel ?: monthText,
                        onSelectAll = {
                            localMonthLabel = null
                            onMonthSelected(null)
                            activePickerSheet = null
                        },
                        onSelectOption = { month ->
                            val normalized = if (month == "Tất cả") null else month
                            localMonthLabel = normalized
                            onMonthSelected(normalized)
                            activePickerSheet = null
                        }
                    )
                }

                // Bộ chọn lọc theo danh mục thu/chi
                HistoryPickerSheet.CATEGORY -> {
                    val categoryOptions = resolvedCategories.map { it to it }
                    FilterPickerSheetContent(
                        title = "Lọc theo danh mục",
                        subtitle = "Chọn loại khoản thu hoặc chi tiêu",
                        allOptionLabel = "Tất cả danh mục",
                        isAllSelected = localCategoryLabel == null,
                        options = categoryOptions,
                        selectedId = localCategoryLabel,
                        onSelectAll = {
                            localCategoryLabel = null
                            onCategorySelected(null)
                            activePickerSheet = null
                        },
                        onSelectOption = { category ->
                            localCategoryLabel = category
                            onCategorySelected(category)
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
    // Khung kính dạng viên thuốc chứa biểu tượng tìm kiếm, ô nhập từ khóa và nút xóa/thu gọn
    val colors = MaterialTheme.spendlyColors

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        shape = SpendlyShapeTokens.Pill,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.deepLavender,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))

            // Vùng nhập từ khóa một dòng kèm văn bản gợi ý khi rỗng và gắn FocusRequester
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Tìm giao dịch, thành viên, danh mục...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
    // Khởi tạo dải màu chuyển sắc lavender-indigo cho tab phạm vi đang được chọn
    val colors = MaterialTheme.spendlyColors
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vẽ từng tab phạm vi, làm nổi bật nền gradient khi đang chọn và báo sự kiện khi chạm
            options.forEach { option ->
                val isSelected = option.equals(selectedOption, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(SpendlyShapeTokens.Pill)
                        .then(
                            if (isSelected) {
                                Modifier.background(brush = activeBrush, shape = SpendlyShapeTokens.Pill)
                            } else {
                                Modifier.background(Color.Transparent)
                            }
                        )
                        .clickable(role = Role.Tab) { onOptionSelected(option) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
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
    val tintColor = if (isSelected) {
        colors.lavenderContainer
    } else {
        colors.glassContainer
    }
    val contentColor = if (isSelected) colors.deepLavender else colors.textPrimary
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
            .spendlyGlassSurface(
                hazeState = hazeState,
                shape = SpendlyShapeTokens.Pill,
                tintColor = tintColor,
                borderBrush = borderBrush
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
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
        if (showDropdownArrow) {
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
    // Chip nổi bật tông màu san hô dùng để xóa nhanh toàn bộ bộ lọc đang bật
    val colors = MaterialTheme.spendlyColors

    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(SpendlyShapeTokens.Pill)
            .background(colors.coralContainer)
            .border(
                width = 1.dp,
                color = colors.coral.copy(alpha = 0.65f),
                shape = SpendlyShapeTokens.Pill
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.FilterAltOff,
            contentDescription = null,
            tint = colors.coralDeep,
            modifier = Modifier.size(15.dp)
        )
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
    val isNetPositive = group.netTotalFormatted.startsWith("+")
    val isNetZero = group.netTotalFormatted.startsWith("0")
    val netBg = when {
        isNetPositive -> colors.mintContainer
        isNetZero -> colors.lavenderContainer
        else -> colors.coralContainer
    }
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
            Text(
                text = group.dateHeader,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )

            Box(
                modifier = Modifier
                    .clip(SpendlyShapeTokens.Pill)
                    .background(netBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = group.netTotalFormatted,
                    style = SpendlyTextStyles.moneyCaption.copy(fontWeight = FontWeight.SemiBold),
                    color = netFg
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Hiển thị từng dòng giao dịch cùng đường kẻ mảnh ngăn cách giữa các mục
        group.transactions.forEachIndexed { index, item ->
            if (index > 0) {
                HorizontalDivider(
                    color = colors.divider.copy(alpha = 0.55f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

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
    val badgeBg = if (item.isIncome) colors.mintContainer else colors.coralContainer
    val badgeFg = if (item.isIncome) colors.mintDeep else colors.coralDeep
    val amountColor = if (item.isIncome) colors.mintDeep else colors.coralDeep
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
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
            Text(
                text = item.amountFormatted,
                style = SpendlyTextStyles.moneySmall.copy(fontWeight = FontWeight.Bold),
                color = amountColor,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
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
    // Thẻ kính thông báo danh sách trống kèm gợi ý thay đổi hoặc nút xóa toàn bộ bộ lọc
    val colors = MaterialTheme.spendlyColors

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        hazeState = hazeState,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
    ) {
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
                Spacer(modifier = Modifier.height(4.dp))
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
    // Bố cục nội dung bottom sheet gồm tiêu đề, tùy chọn "Tất cả" và danh sách mục lọc
    val colors = MaterialTheme.spendlyColors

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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
            if (allOptionLabel != null && !isAllSelected) {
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
            PickerOptionRow(
                label = allOptionLabel,
                isSelected = isAllSelected,
                onClick = onSelectAll
            )
        }

        // Hiển thị thông báo khi danh sách rỗng hoặc duyệt từng tùy chọn để người dùng chọn
        if (options.isEmpty()) {
            Text(
                text = "Không có dữ liệu tùy chọn khả dụng.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            options.forEach { (optionId, optionLabel) ->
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

    return groups.mapNotNull { group ->
        // Bỏ qua nhóm ngày không khớp với tháng đang lọc
        if (!matchesMonthHeader(group.dateHeader, selectedMonth, currentMonthText)) {
            return@mapNotNull null
        }

        // Lọc các giao dịch thỏa đồng thời từ khóa, thành viên, danh mục và phạm vi
        val matchingItems = group.transactions.filter { item ->
            val matchQuery = trimmedQuery.isEmpty() ||
                item.title.contains(trimmedQuery, ignoreCase = true) ||
                item.subtitle.contains(trimmedQuery, ignoreCase = true) ||
                item.amountFormatted.contains(trimmedQuery, ignoreCase = true)

            val matchMember = selectedMemberName.isNullOrBlank() ||
                matchesMemberItem(item, selectedMemberName)

            val matchCategory = selectedCategory.isNullOrBlank() ||
                matchesCategoryItem(item, selectedCategory)

            val matchScope = matchesScopeItem(item, scope)

            matchQuery && matchMember && matchCategory && matchScope
        }

        // Bỏ nhóm rỗng, giữ nguyên nếu khớp tất cả hoặc tính lại tổng thu chi ròng cho nhóm bị lọc bớt
        if (matchingItems.isEmpty()) {
            null
        } else if (matchingItems.size == group.transactions.size) {
            group
        } else {
            val filteredNet = matchingItems.sumOf { parseSignedVnd(it.amountFormatted, it.isIncome) }
            val prefix = if (filteredNet > 0L) "+" else if (filteredNet < 0L) "-" else ""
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
