package com.example.nhoms8.core.navigation

import com.example.nhoms8.HistoryItemType
import com.example.nhoms8.HistoryTransactionItem
import com.example.nhoms8.TransactionDateGroup
import com.example.nhoms8.algorithm.FintechAlgorithm
import com.example.nhoms8.domain.model.RecordStatus
import com.example.nhoms8.domain.model.SpendlyCategory
import com.example.nhoms8.domain.model.SpendlyExpense
import com.example.nhoms8.domain.model.SpendlyIncome
import com.example.nhoms8.domain.usecase.DebtTransfer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Bộ hàm tiện ích phân tích tài chính, gợi ý AI, bộ lọc lịch sử giao dịch và xu hướng báo cáo
 * thuần JVM (Pure JVM testable) cho Spendly Phase 4-5.
 */
object SpendlyAnalyticsHelpers {

    // Cấu trúc trung gian lưu 1 dòng giao dịch sau lọc kèm mốc ngày, timestamp sắp xếp và số tiền có dấu
    private data class FilteredLedgerEntry(
        // Nhãn ngày hiển thị ("Hôm nay", "Hôm qua" hoặc "dd/MM/yyyy") dùng để gom nhóm
        val dateHeader: String,
        // Mốc thời gian mili-giây dùng để sắp xếp giao dịch mới nhất lên đầu
        val sortTimestamp: Long,
        // Số tiền có dấu (- với khoản chi, + với khoản thu) để cộng tổng ròng theo ngày
        val signedAmount: Long,
        // Đối tượng giao dịch đã định dạng sẵn cho giao diện TransactionHistoryScreen
        val item: HistoryTransactionItem
    )

    /**
     * Tính tổng số tiền người dùng hiện tại đang nợ (`youOweTotal`) và tổng số tiền
     * người dùng hiện tại được hoàn trả (`youAreOwedTotal`) từ danh sách chuyển khoản tối ưu.
     */
    fun computePersonalDebtSummary(
        transfers: List<DebtTransfer>,
        currentUserId: String
    ): Pair<Long, Long> {
        // Chuẩn hóa UID người dùng hiện tại bằng cách cắt khoảng trắng thừa
        val uid = currentUserId.trim()
        // Nếu chưa có UID hợp lệ thì trả về ngay cặp (0 đ nợ, 0 đ được trả)
        if (uid.isEmpty()) return 0L to 0L

        // Dùng Sequence lọc các lệnh chuyển tiền mà người dùng hiện tại là người phải trả (fromUserId == uid)
        val youOweTotal = transfers
            .asSequence()
            // Chỉ giữ các lệnh chuyển khoản có người gửi trùng uid và số tiền dương
            .filter { it.fromUserId == uid && it.amount > 0L }
            // Cộng dồn tổng số tiền người dùng đang nợ người khác
            .sumOf { it.amount }

        // Dùng Sequence lọc các lệnh chuyển tiền mà người dùng hiện tại là người được nhận (toUserId == uid)
        val youAreOwedTotal = transfers
            .asSequence()
            // Chỉ giữ các lệnh chuyển khoản có người nhận trùng uid và số tiền dương
            .filter { it.toUserId == uid && it.amount > 0L }
            // Cộng dồn tổng số tiền người dùng sẽ được hoàn trả
            .sumOf { it.amount }

        // Trả về cặp (Tổng tiền đang nợ, Tổng tiền được hoàn trả)
        return youOweTotal to youAreOwedTotal
    }

    /**
     * Tạo lời khuyên tiếng Việt theo ngữ cảnh 4 vùng ngân sách (0-50%, 50-80%, 80-100%, >100%)
     * kết hợp nhắc nợ cá nhân trên màn hình Trang chủ V2.
     */
    fun buildHomeAiSuggestion(
        budgetRatio: Float,
        youOwe: Long,
        youAreOwed: Long,
        groupName: String
    ): String {
        // Chuẩn hóa tên quỹ, nếu rỗng thì dùng nhãn mặc định "Quỹ nhóm"
        val safeGroupName = groupName.trim().ifBlank { "Quỹ nhóm" }
        // Quy đổi tỷ lệ sử dụng ngân sách sang số nguyên phần trăm (chặn âm bằng coerceAtLeast(0f))
        val percent = (budgetRatio.coerceAtLeast(0f) * 100f).roundToInt()

        // Phân loại lời khuyên theo đúng 4 ngưỡng sức khỏe ngân sách (>100%, 80-100%, 50-80%, 0-50%)
        val budgetAdvice = when {
            // Vùng 4: đã chi vượt quá 100% hạn mức tháng
            budgetRatio > 1.0f ->
                "Vượt ngân sách ($percent%) tại $safeGroupName! Hãy ưu tiên chi tiêu thiết yếu hoặc điều chỉnh hạn mức tháng."
            // Vùng 3: mức cảnh báo cao từ 80% đến 100% hạn mức
            budgetRatio >= 0.80f ->
                "Cảnh báo ngân sách $safeGroupName đã chạm mức $percent% (80-100%). Nên cân nhắc kỹ các khoản chi mới."
            // Vùng 2: mức cần theo dõi từ 50% đến dưới 80% hạn mức
            budgetRatio >= 0.50f ->
                "Mức theo dõi ($percent%): $safeGroupName đã dùng hơn nửa ngân sách tháng (50-80%), hãy giữ nhịp chi tiêu hợp lý."
            // Vùng 1: mức an toàn dưới 50% hạn mức
            else ->
                "Bình thường ($percent%): Ngân sách $safeGroupName đang ở vùng an toàn (0-50%). Tiếp tục duy trì thói quen tốt nhé!"
        }

        // Ghép thêm thông điệp nhắc công nợ cá nhân tùy theo trạng thái đang nợ / được trả
        val debtReminder = when {
            // Trường hợp vừa nợ người khác vừa có người nợ lại -> gợi ý mở Đối soát để bù trừ
            youOwe > 0L && youAreOwed > 0L ->
                " Bạn đang nợ ${FintechAlgorithm.formatVnd(youOwe)} và được trả ${FintechAlgorithm.formatVnd(youAreOwed)} — mở Đối soát để bù trừ."
            // Trường hợp chỉ đang nợ người khác -> nhắc thanh toán số tiền cụ thể
            youOwe > 0L ->
                " Nhắc nợ: Bạn đang cần thanh toán ${FintechAlgorithm.formatVnd(youOwe)} trong mục Đối soát."
            // Trường hợp chỉ có người nợ mình -> thông báo số tiền sắp được hoàn trả
            youAreOwed > 0L ->
                " Bạn đang được hoàn trả ${FintechAlgorithm.formatVnd(youAreOwed)} từ các thành viên."
            // Không phát sinh công nợ tồn đọng
            else -> ""
        }

        // Nối câu khuyên ngân sách với câu nhắc nợ thành chuỗi gợi ý hoàn chỉnh
        return budgetAdvice + debtReminder
    }

    /**
     * Lọc và gom nhóm lịch sử giao dịch (khoản chi + khoản thu đang hoạt động) theo:
     * - [selectedScope]: `"Tất cả"`, `"Nhóm"`, hoặc `"Cá nhân"` (lọc `payerId == currentUserId`)
     * - [selectedMemberId]: ID hoặc tên hiển thị của thành viên
     * - [selectedCategoryLabel]: 9 nhãn `SpendlyCategory.label` hoặc `"Thu quỹ"`
     * - [selectedMonthLabel]: `"Tháng MM/yyyy"` hoặc `"Tất cả"`
     * - [searchQuery]: khớp theo tiêu đề hoặc tên người chi/nạp
     */
    fun filterHistoryTransactions(
        expenses: List<SpendlyExpense>,
        incomes: List<SpendlyIncome>,
        memberNamesById: Map<String, String>,
        currentUserId: String,
        searchQuery: String,
        selectedScope: String,
        selectedMemberId: String?,
        selectedCategoryLabel: String?,
        selectedMonthLabel: String?
    ): List<TransactionDateGroup> {
        // Cắt khoảng trắng ở từ khóa tìm kiếm người dùng nhập
        val trimmedQuery = searchQuery.trim()
        // Chuẩn hóa chuỗi phạm vi đang chọn ("Nhóm", "Cá nhân" hoặc "Tất cả")
        val normalizedScope = selectedScope.trim()
        // Xác định xem người dùng có đang bật chế độ lọc riêng "Cá nhân" không
        val isPersonalScope = normalizedScope.equals("Cá nhân", ignoreCase = true)
        // Chuẩn hóa UID người dùng hiện tại để so khớp với payerId khi lọc "Cá nhân"
        val normalizedUid = currentUserId.trim()
        // Chuẩn hóa bộ lọc thành viên (bỏ qua nếu rỗng hoặc đang chọn "Tất cả")
        val normalizedMemberFilter = selectedMemberId?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals("Tất cả", ignoreCase = true)
        }
        // Chuẩn hóa bộ lọc danh mục (bỏ qua nếu rỗng hoặc đang chọn "Tất cả")
        val normalizedCategoryFilter = selectedCategoryLabel?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals("Tất cả", ignoreCase = true)
        }
        // Phân tích nhãn tháng (vd "Tháng 12/2026") thành cặp (tháng, năm) để lọc theo Calendar
        val monthYearFilter = parseMonthYearLabel(selectedMonthLabel)
        // Kiểm tra xem bộ lọc danh mục hiện tại có phải nhóm khoản thu ("Thu quỹ" / "Nạp quỹ" / "Khoản thu") không
        val isIncomeCategoryFilter = normalizedCategoryFilter != null && (
            normalizedCategoryFilter.equals("Thu quỹ", ignoreCase = true) ||
                normalizedCategoryFilter.equals("Nạp quỹ", ignoreCase = true) ||
                normalizedCategoryFilter.equals("Khoản thu", ignoreCase = true)
            )
        // Gắn hậu tố " · Cá nhân" vào dòng mô tả phụ khi đang xem ở phạm vi Cá nhân
        val scopeTag = if (isPersonalScope) " · Cá nhân" else ""

        // Dùng asSequence() để xử lý lười qua 6 bước lọc khoản chi mà không tạo 6 danh sách trung gian
        val filteredExpenses = expenses
            .asSequence()
            // Bước 1: chỉ giữ khoản chi đang hoạt động (loại bỏ các bản ghi đã xóa mềm CANCELLED)
            .filter { it.status == RecordStatus.ACTIVE }
            // Bước 2: nếu chọn phạm vi "Cá nhân", chỉ giữ khoản chi do chính người dùng hiện tại trả
            .filter { exp ->
                !isPersonalScope || (normalizedUid.isNotEmpty() && exp.payerId == normalizedUid)
            }
            // Bước 3: lọc theo thành viên được chọn (so khớp cả payerId lẫn tên hiển thị đã tra cứu)
            .filter { exp ->
                val resolvedPayer = resolvePayerName(exp.payerId, exp.payerName, memberNamesById)
                matchesMemberFilter(exp.payerId, resolvedPayer, normalizedMemberFilter, memberNamesById)
            }
            // Bước 4: lọc theo danh mục chi tiêu (nếu đang lọc "Thu quỹ" thì loại toàn bộ khoản chi)
            .filter { exp ->
                when {
                    normalizedCategoryFilter == null -> true
                    isIncomeCategoryFilter -> false
                    // Hỗ trợ cả nhãn rút gọn "Đi lại" ánh xạ tới SpendlyCategory.TRANSPORT
                    normalizedCategoryFilter.equals("Đi lại", ignoreCase = true) ->
                        exp.category == SpendlyCategory.TRANSPORT
                    else -> exp.category.label.equals(normalizedCategoryFilter, ignoreCase = true)
                }
            }
            // Bước 5: lọc theo tháng/năm dựa trên ngày chi (dự phòng createdAtMillis nếu chưa đặt ngày chi)
            .filter { exp ->
                val ts = exp.expenseDateMillis.takeIf { it > 0L } ?: exp.createdAtMillis
                matchesMonthYear(ts, monthYearFilter)
            }
            // Bước 6: lọc theo từ khóa tìm kiếm (khớp không phân biệt hoa thường trên tiêu đề hoặc người chi)
            .filter { exp ->
                if (trimmedQuery.isEmpty()) {
                    true
                } else {
                    val resolvedPayer = resolvePayerName(exp.payerId, exp.payerName, memberNamesById)
                    exp.title.contains(trimmedQuery, ignoreCase = true) ||
                        resolvedPayer.contains(trimmedQuery, ignoreCase = true)
                }
            }
            // Ánh xạ mỗi khoản chi đạt chuẩn sang FilteredLedgerEntry mang số tiền âm (-exp.amount)
            .map { exp ->
                // Lấy mốc thời gian hiệu lực của khoản chi
                val ts = exp.expenseDateMillis.takeIf { it > 0L } ?: exp.createdAtMillis
                // Tra cứu tên hiển thị đầy đủ của người chi
                val payer = resolvePayerName(exp.payerId, exp.payerName, memberNamesById)
                // Định dạng tiêu đề ngày ("Hôm nay", "Hôm qua" hoặc "dd/MM/yyyy")
                val header = formatFullRelativeDate(ts)
                FilteredLedgerEntry(
                    dateHeader = header,
                    sortTimestamp = ts,
                    // Khoản chi ghi nhận dấu âm để tính tổng ròng theo ngày chính xác
                    signedAmount = -exp.amount,
                    item = HistoryTransactionItem(
                        id = exp.expenseId,
                        title = exp.title,
                        subtitle = "${formatShortRelativeDate(ts)} · ${exp.category.label} · $payer đã trả$scopeTag",
                        amountFormatted = "-${FintechAlgorithm.formatVnd(exp.amount)}",
                        isIncome = false,
                        // Chọn biểu tượng đại diện tương ứng với danh mục chi tiêu
                        type = when (exp.category) {
                            SpendlyCategory.HOUSING,
                            SpendlyCategory.UTILITIES -> HistoryItemType.INTERNET
                            SpendlyCategory.TRANSPORT -> HistoryItemType.TAXI
                            SpendlyCategory.FOOD -> HistoryItemType.COFFEE
                            else -> HistoryItemType.GROCERY
                        }
                    )
                )
            }
            // Thu gọn kết quả lọc khoản chi thành List một lần duy nhất
            .toList()

        // Dùng asSequence() áp dụng chuỗi 6 bước lọc tương tự cho danh sách khoản thu / nạp quỹ
        val filteredIncomes = incomes
            .asSequence()
            // Bước 1: chỉ giữ khoản thu đang hoạt động (ACTIVE)
            .filter { it.status == RecordStatus.ACTIVE }
            // Bước 2: lọc phạm vi "Cá nhân" theo payerId trùng UID hiện tại
            .filter { inc ->
                !isPersonalScope || (normalizedUid.isNotEmpty() && inc.payerId == normalizedUid)
            }
            // Bước 3: lọc theo thành viên nạp quỹ
            .filter { inc ->
                val resolvedPayer = resolvePayerName(inc.payerId, inc.payerName, memberNamesById)
                matchesMemberFilter(inc.payerId, resolvedPayer, normalizedMemberFilter, memberNamesById)
            }
            // Bước 4: chỉ giữ khoản thu khi không chọn danh mục cụ thể hoặc đang chọn nhóm "Thu quỹ"
            .filter {
                normalizedCategoryFilter == null || isIncomeCategoryFilter
            }
            // Bước 5: lọc theo tháng/năm dựa trên ngày nạp (dự phòng createdAtMillis)
            .filter { inc ->
                val ts = inc.incomeDateMillis.takeIf { it > 0L } ?: inc.createdAtMillis
                matchesMonthYear(ts, monthYearFilter)
            }
            // Bước 6: lọc theo từ khóa trên tiêu đề hoặc tên người nạp quỹ
            .filter { inc ->
                if (trimmedQuery.isEmpty()) {
                    true
                } else {
                    val resolvedPayer = resolvePayerName(inc.payerId, inc.payerName, memberNamesById)
                    inc.title.contains(trimmedQuery, ignoreCase = true) ||
                        resolvedPayer.contains(trimmedQuery, ignoreCase = true)
                }
            }
            // Ánh xạ mỗi khoản thu đạt chuẩn sang FilteredLedgerEntry mang số tiền dương (+inc.amount)
            .map { inc ->
                // Lấy mốc thời gian hiệu lực của khoản thu
                val ts = inc.incomeDateMillis.takeIf { it > 0L } ?: inc.createdAtMillis
                // Tra cứu tên hiển thị đầy đủ của người nạp
                val payer = resolvePayerName(inc.payerId, inc.payerName, memberNamesById)
                // Định dạng tiêu đề ngày dùng để gom nhóm
                val header = formatFullRelativeDate(ts)
                FilteredLedgerEntry(
                    dateHeader = header,
                    sortTimestamp = ts,
                    // Khoản thu ghi nhận dấu dương để cộng vào tổng ròng trong ngày
                    signedAmount = inc.amount,
                    item = HistoryTransactionItem(
                        id = inc.incomeId,
                        title = inc.title,
                        subtitle = "${formatShortRelativeDate(ts)} · Thu quỹ · $payer nạp quỹ$scopeTag",
                        amountFormatted = "+${FintechAlgorithm.formatVnd(inc.amount)}",
                        isIncome = true,
                        type = HistoryItemType.DEPOSIT
                    )
                )
            }
            // Thu gọn kết quả lọc khoản thu thành List một lần duy nhất
            .toList()

        // Gộp cả khoản chi và khoản thu, sắp xếp mới nhất trước, rồi gom theo tiêu đề ngày và tính tổng ròng
        return (filteredExpenses + filteredIncomes)
            // Sắp xếp toàn bộ giao dịch giảm dần theo thời gian (mới nhất ở trên cùng)
            .sortedByDescending { it.sortTimestamp }
            // Gom nhóm các giao dịch cùng ngày vào từng thẻ TransactionDateGroup
            .groupBy { it.dateHeader }
            .map { (header, entries) ->
                // Tính tổng thu-chi ròng của riêng các giao dịch còn lại trong ngày sau khi lọc
                val netTotal = entries.sumOf { it.signedAmount }
                // Nếu tổng ròng >= 0 thì thêm tiền tố "+", còn âm thì formatVnd đã tự có dấu "-"
                val sign = if (netTotal >= 0L) "+" else ""
                TransactionDateGroup(
                    dateHeader = header,
                    netTotalFormatted = "$sign${FintechAlgorithm.formatVnd(netTotal)}",
                    transactions = entries.map { it.item }
                )
            }
    }

    /**
     * Gom nhóm các khoản chi đang hoạt động trong [monthCount] tháng gần nhất tính tới [referenceTimeMillis]
     * thành danh sách điểm xu hướng `("T$month" to totalAmount)` theo thứ tự thời gian tăng dần.
     */
    fun computeMonthlyTrendPoints(
        expenses: List<SpendlyExpense>,
        referenceTimeMillis: Long = System.currentTimeMillis(),
        monthCount: Int = 5
    ): List<Pair<String, Long>> {
        // Nếu số kỳ yêu cầu <= 0 thì trả về danh sách rỗng ngay
        if (monthCount <= 0) return emptyList()
        // Dùng mốc thời gian truyền vào nếu hợp lệ, ngược lại lấy giờ hệ thống hiện tại
        val effectiveRef = if (referenceTimeMillis > 0L) referenceTimeMillis else System.currentTimeMillis()
        // Chỉ tính tổng các khoản chi còn hiệu lực (loại các khoản đã xóa mềm)
        val activeExpenses = expenses.filter { it.status == RecordStatus.ACTIVE }

        // Tạo bảng băm lưu tổng chi tiêu theo từng cặp khóa (năm, tháng)
        val amountByYearMonth = mutableMapOf<Pair<Int, Int>, Long>()
        activeExpenses.forEach { exp ->
            // Ưu tiên ngày chi thực tế; nếu chưa có thì dự phòng createdAtMillis
            val ts = exp.expenseDateMillis.takeIf { it > 0L } ?: exp.createdAtMillis
            // Nếu cả hai mốc đều <= 0 thì gán về mốc tham chiếu để tránh mất dữ liệu
            val effectiveTs = if (ts > 0L) ts else effectiveRef
            // Tách năm và tháng (Calendar.MONTH chạy từ 0..11 nên cần +1)
            val cal = Calendar.getInstance().apply { timeInMillis = effectiveTs }
            val key = cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
            // Cộng dồn số tiền khoản chi vào tổng của tháng tương ứng
            amountByYearMonth[key] = (amountByYearMonth[key] ?: 0L) + exp.amount
        }

        // Khởi tạo danh sách kết quả đúng bằng monthCount mốc liên tiếp từ quá khứ tới hiện tại
        val points = ArrayList<Pair<String, Long>>(monthCount)
        // Duyệt độ lệch tháng từ -(monthCount - 1) đến 0 (ví dụ -4, -3, -2, -1, 0 cho 5 kỳ)
        for (offset in -(monthCount - 1)..0) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = effectiveRef
                // Đưa về ngày 1 trước khi lùi tháng để tránh lỗi tràn ngày 31 ở các tháng 28/30 ngày
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, offset)
            }
            // Lấy năm và tháng (1..12) của mốc đang xét
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            // Tra tổng chi của tháng đó; nếu không có chi tiêu thì điền 0L để trục hoành không bị khuyết
            val total = amountByYearMonth[year to month] ?: 0L
            points.add("T$month" to total)
        }
        // Trả về chuỗi điểm xu hướng tăng dần theo thời gian cho biểu đồ đường Canvas
        return points
    }

    /**
     * Tính tỷ lệ phần trăm thay đổi chi tiêu của tháng [targetMonthLabel] so với tháng liền trước.
     * Trả về `null` nếu tổng chi tiêu của tháng liền trước bằng `0L`.
     */
    fun computeMonthOverMonthPercent(
        expenses: List<SpendlyExpense>,
        targetMonthLabel: String?
    ): Float? {
        // Chỉ xét các khoản chi đang hoạt động (ACTIVE)
        val activeExpenses = expenses.filter { it.status == RecordStatus.ACTIVE }
        // Phân tích nhãn tháng người dùng chọn (ví dụ "Tháng 12/2026" -> 12 to 2026)
        val parsed = parseMonthYearLabel(targetMonthLabel)

        // Tìm mốc thời gian khoản chi gần nhất làm tháng dự phòng khi người dùng chọn "Tất cả"
        val latestExpenseTs = activeExpenses
            .maxOfOrNull { exp -> exp.expenseDateMillis.takeIf { it > 0L } ?: exp.createdAtMillis }
            ?.takeIf { it > 0L }
            ?: System.currentTimeMillis()
        // Khởi tạo Calendar dự phòng theo mốc giao dịch mới nhất
        val fallbackCal = Calendar.getInstance().apply { timeInMillis = latestExpenseTs }

        // Xác định tháng và năm mục tiêu cần so sánh (ưu tiên giá trị đã parse từ nhãn)
        val targetMonth = parsed?.first ?: (fallbackCal.get(Calendar.MONTH) + 1)
        val targetYear = parsed?.second ?: fallbackCal.get(Calendar.YEAR)

        // Tính tháng liền trước: nếu đang là tháng 1 thì phải lùi về tháng 12 của năm trước đó
        val (prevMonth, prevYear) = if (targetMonth == 1) {
            12 to (targetYear - 1)
        } else {
            (targetMonth - 1) to targetYear
        }

        // Khởi tạo bộ cộng dồn tổng chi tiêu tháng mục tiêu và tháng liền trước
        var targetTotal = 0L
        var prevTotal = 0L
        activeExpenses.forEach { exp ->
            // Lấy mốc thời gian hợp lệ của khoản chi
            val ts = exp.expenseDateMillis.takeIf { it > 0L } ?: exp.createdAtMillis
            if (ts > 0L) {
                val cal = Calendar.getInstance().apply { timeInMillis = ts }
                val m = cal.get(Calendar.MONTH) + 1
                val y = cal.get(Calendar.YEAR)
                // Cộng vào tổng tháng đang xem hoặc tổng tháng liền trước nếu khớp tháng/năm
                if (m == targetMonth && y == targetYear) {
                    targetTotal += exp.amount
                } else if (m == prevMonth && y == prevYear) {
                    prevTotal += exp.amount
                }
            }
        }

        // Nếu tháng trước không có chi tiêu (0 đ) thì trả về null để tránh chia cho 0 và ẩn badge %
        if (prevTotal <= 0L) return null
        // Công thức phần trăm biến động: ((tháng này - tháng trước) / tháng trước) * 100
        return ((targetTotal - prevTotal).toFloat() / prevTotal.toFloat()) * 100f
    }

    /**
     * Trích xuất danh sách nhãn tháng khả dụng (`"Tháng MM/yyyy"`) từ dữ liệu sổ cái kèm `"Tất cả"`.
     */
    fun extractAvailableMonths(
        expenses: List<SpendlyExpense>,
        incomes: List<SpendlyIncome>,
        currentMonthYearLabel: String
    ): List<String> {
        // Dùng TreeSet (sortedSetOf) để tự động loại trùng và sắp xếp giảm dần theo Năm rồi Tháng
        val yearMonths = sortedSetOf(
            compareByDescending<Pair<Int, Int>> { it.first }.thenByDescending { it.second }
        )

        // Luôn đưa tháng đang hiển thị mặc định vào tập chọn nếu tách được đủ tháng và năm
        parseMonthYearLabel(currentMonthYearLabel)?.let { (m, y) ->
            if (y != null) yearMonths.add(y to m)
        }

        // Luôn bổ sung tháng hiện tại và tháng liền trước theo đồng hồ hệ thống để bộ lọc không bị trống
        val nowCal = Calendar.getInstance()
        val nowYear = nowCal.get(Calendar.YEAR)
        val nowMonth = nowCal.get(Calendar.MONTH) + 1
        yearMonths.add(nowYear to nowMonth)
        // Xử lý ranh giới chuyển năm khi tháng hiện tại là tháng 1 -> tháng trước là tháng 12 năm cũ
        val prevPair = if (nowMonth == 1) (nowYear - 1) to 12 else nowYear to (nowMonth - 1)
        yearMonths.add(prevPair)

        // Thu thập toàn bộ các cặp (năm, tháng) xuất hiện trong danh sách khoản chi đang hoạt động
        expenses.filter { it.status == RecordStatus.ACTIVE }.forEach { exp ->
            val ts = exp.expenseDateMillis.takeIf { it > 0L } ?: exp.createdAtMillis
            if (ts > 0L) {
                val cal = Calendar.getInstance().apply { timeInMillis = ts }
                yearMonths.add(cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1))
            }
        }
        // Thu thập toàn bộ các cặp (năm, tháng) xuất hiện trong danh sách khoản thu đang hoạt động
        incomes.filter { it.status == RecordStatus.ACTIVE }.forEach { inc ->
            val ts = inc.incomeDateMillis.takeIf { it > 0L } ?: inc.createdAtMillis
            if (ts > 0L) {
                val cal = Calendar.getInstance().apply { timeInMillis = ts }
                yearMonths.add(cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1))
            }
        }

        // Định dạng từng cặp (năm, tháng) thành chuỗi hiển thị "Tháng M/yyyy"
        val labels = yearMonths.map { (year, month) -> "Tháng $month/$year" }.toMutableList()
        // Gắn tùy chọn "Tất cả" ở cuối danh sách để người dùng xem toàn bộ lịch sử
        if ("Tất cả" !in labels) {
            labels.add("Tất cả")
        }
        return labels
    }

    /**
     * Lọc danh sách `TransactionDateGroup` ở chế độ offline / legacy fallback.
     */
    fun filterLegacyHistoryGroups(
        groups: List<TransactionDateGroup>,
        currentUserName: String,
        searchQuery: String,
        selectedScope: String,
        selectedMemberName: String?,
        selectedCategoryLabel: String?,
        selectedMonthLabel: String?,
        currentMonthYearLabel: String
    ): List<TransactionDateGroup> {
        // Chuẩn hóa từ khóa tìm kiếm và xác định có đang lọc phạm vi "Cá nhân" hay không
        val trimmedQuery = searchQuery.trim()
        val isPersonalScope = selectedScope.trim().equals("Cá nhân", ignoreCase = true)
        val scopeTag = if (isPersonalScope) " · Cá nhân" else ""

        // Dùng mapNotNull để vừa lọc từng nhóm ngày vừa tự động loại bỏ các nhóm không còn giao dịch
        return groups.mapNotNull { group ->
            // Kiểm tra tiêu đề ngày của nhóm có khớp với tháng đang chọn hay không
            val monthMatches = if (selectedMonthLabel.isNullOrBlank() ||
                selectedMonthLabel.equals("Tất cả", ignoreCase = true)
            ) {
                true
            } else if (group.dateHeader.equals("Hôm nay", ignoreCase = true) ||
                group.dateHeader.equals("Hôm qua", ignoreCase = true)
            ) {
                // "Hôm nay" và "Hôm qua" luôn thuộc tháng hiện tại
                selectedMonthLabel.equals(currentMonthYearLabel, ignoreCase = true)
            } else {
                // Trích mã tháng 2 chữ số (vd "11") để đối chiếu với chuỗi ngày "/11" trong dateHeader
                val parsed = parseMonthYearLabel(selectedMonthLabel)
                val monthToken = parsed?.first?.toString()?.padStart(2, '0').orEmpty()
                monthToken.isEmpty() || group.dateHeader.contains("/$monthToken")
            }

            // Bỏ qua cả nhóm ngày nếu không thuộc tháng đang lọc
            if (!monthMatches) return@mapNotNull null

            // Lọc từng giao dịch bên trong nhóm ngày theo đồng thời 4 tiêu chí
            val filteredItems = group.transactions.filter { item ->
                // Kiểm tra phạm vi "Cá nhân" qua tên người dùng trong phụ đề
                val matchesScope = !isPersonalScope ||
                    (currentUserName.isNotBlank() && item.subtitle.contains(currentUserName, ignoreCase = true))
                // Kiểm tra thành viên đang lọc
                val matchesMember = selectedMemberName.isNullOrBlank() ||
                    item.subtitle.contains(selectedMemberName, ignoreCase = true)
                // Kiểm tra danh mục chi tiêu hoặc "Thu quỹ" (khớp cờ isIncome)
                val matchesCategory = selectedCategoryLabel.isNullOrBlank() ||
                    selectedCategoryLabel.equals("Tất cả", ignoreCase = true) ||
                    item.subtitle.contains(selectedCategoryLabel, ignoreCase = true) ||
                    (selectedCategoryLabel.equals("Thu quỹ", ignoreCase = true) && item.isIncome)
                // Kiểm tra từ khóa tìm kiếm trên cả tiêu đề lẫn phụ đề
                val matchesQuery = trimmedQuery.isEmpty() ||
                    item.title.contains(trimmedQuery, ignoreCase = true) ||
                    item.subtitle.contains(trimmedQuery, ignoreCase = true)
                matchesScope && matchesMember && matchesCategory && matchesQuery
            }.map { item ->
                // Gắn nhãn " · Cá nhân" nếu đang ở chế độ Cá nhân và phụ đề chưa có nhãn này
                if (isPersonalScope && !item.subtitle.contains("Cá nhân", ignoreCase = true)) {
                    item.copy(subtitle = item.subtitle + scopeTag)
                } else {
                    item
                }
            }

            // Nếu sau lọc nhóm ngày không còn giao dịch nào -> trả về null để ẩn nhóm
            if (filteredItems.isEmpty()) {
                null
            } else {
                // Tính lại tổng thu-chi ròng của nhóm ngày dựa trên các giao dịch còn lại
                val netTotal = filteredItems.sumOf { tx ->
                    val digits = tx.amountFormatted.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    if (tx.isIncome) digits else -digits
                }
                // Định dạng dấu +/- và chuỗi tiền tệ VND mới cho tiêu đề nhóm ngày
                val sign = if (netTotal >= 0L) "+" else "-"
                group.copy(
                    netTotalFormatted = "$sign${FintechAlgorithm.formatVnd(abs(netTotal))}",
                    transactions = filteredItems
                )
            }
        }
    }

    /**
     * Tra cứu tên hiển thị của người chi/nạp, ưu tiên tên lưu trên bản ghi, dự phòng bảng [memberNamesById].
     */
    private fun resolvePayerName(
        payerId: String,
        payerName: String,
        memberNamesById: Map<String, String>
    ): String {
        // Nếu payerName rỗng thì tìm trong memberNamesById theo payerId, cuối cùng mặc định "Thành viên"
        return payerName.trim().ifBlank {
            memberNamesById[payerId]?.trim().orEmpty()
        }.ifBlank { "Thành viên" }
    }

    /**
     * Kiểm tra một giao dịch có khớp bộ lọc thành viên theo UID, tên đầy đủ hoặc một phần tên hay không.
     */
    private fun matchesMemberFilter(
        payerId: String,
        resolvedPayerName: String,
        selectedMemberId: String?,
        memberNamesById: Map<String, String>
    ): Boolean {
        // Không chọn bộ lọc thành viên -> luôn khớp
        if (selectedMemberId.isNullOrBlank()) return true
        // Khớp trực tiếp theo mã UID người chi
        if (payerId.equals(selectedMemberId, ignoreCase = true)) return true
        // Khớp chính xác theo tên hiển thị
        if (resolvedPayerName.equals(selectedMemberId, ignoreCase = true)) return true
        // Khớp theo một phần tên (vd tìm tên ngắn)
        if (resolvedPayerName.contains(selectedMemberId, ignoreCase = true)) return true
        // Tra ngược tên từ bảng memberNamesById khi selectedMemberId là UID nhưng bản ghi chỉ có tên
        val mappedName = memberNamesById[selectedMemberId]?.trim()
        return !mappedName.isNullOrBlank() && resolvedPayerName.equals(mappedName, ignoreCase = true)
    }

    /**
     * Tách cặp `(tháng, năm?)` từ chuỗi nhãn như `"Tháng 12/2026"` hoặc `"T12/2026"`.
     */
    internal fun parseMonthYearLabel(label: String?): Pair<Int, Int?>? {
        // Cắt khoảng trắng đầu cuối của nhãn tháng
        val raw = label?.trim().orEmpty()
        // Chuỗi rỗng hoặc "Tất cả" nghĩa là không lọc theo tháng cụ thể
        if (raw.isEmpty() || raw.equals("Tất cả", ignoreCase = true)) return null
        // Trích tất cả cụm chữ số trong nhãn bằng biểu thức chính quy \d+
        val numbers = Regex("\\d+").findAll(raw).mapNotNull { it.value.toIntOrNull() }.toList()
        if (numbers.isEmpty()) return null
        // Lấy số đầu tiên thuộc [1..12] làm tháng và số >= 1970 (nếu có) làm năm
        val month = numbers.firstOrNull { it in 1..12 } ?: return null
        val year = numbers.firstOrNull { it >= 1970 }
        return month to year
    }

    /**
     * Kiểm tra mốc thời gian [timestampMillis] có rơi đúng vào cặp `(tháng, năm?)` đang lọc hay không.
     */
    private fun matchesMonthYear(timestampMillis: Long, filter: Pair<Int, Int?>?): Boolean {
        // Không có bộ lọc tháng -> luôn khớp
        if (filter == null) return true
        val (targetMonth, targetYear) = filter
        // Dự phòng giờ hệ thống nếu timestamp <= 0
        val effectiveTs = if (timestampMillis > 0L) timestampMillis else System.currentTimeMillis()
        // Tách tháng (1..12) và năm của giao dịch bằng Calendar
        val cal = Calendar.getInstance().apply { timeInMillis = effectiveTs }
        val txMonth = cal.get(Calendar.MONTH) + 1
        val txYear = cal.get(Calendar.YEAR)
        // Khớp tháng bắt buộc và khớp năm (nếu bộ lọc có chỉ định năm)
        return txMonth == targetMonth && (targetYear == null || txYear == targetYear)
    }

    /**
     * Định dạng ngày ngắn gọn (`"Hôm nay"`, `"Hôm qua"` hoặc `"dd/MM"`) cho dòng phụ đề giao dịch.
     */
    private fun formatShortRelativeDate(millis: Long): String {
        if (millis <= 0L) return "Hôm nay"
        return when {
            isSameDay(millis, 0) -> "Hôm nay"
            isSameDay(millis, -1) -> "Hôm qua"
            else -> SimpleDateFormat("dd/MM", Locale.forLanguageTag("vi-VN")).format(Date(millis))
        }
    }

    /**
     * Định dạng ngày đầy đủ (`"Hôm nay"`, `"Hôm qua"` hoặc `"dd/MM/yyyy"`) làm tiêu đề nhóm ngày.
     */
    private fun formatFullRelativeDate(millis: Long): String {
        if (millis <= 0L) return "Hôm nay"
        return when {
            isSameDay(millis, 0) -> "Hôm nay"
            isSameDay(millis, -1) -> "Hôm qua"
            else -> SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("vi-VN")).format(Date(millis))
        }
    }

    /**
     * So sánh [millis] có trùng cùng một ngày với ngày hôm nay dịch đi [offsetDaysFromToday] ngày hay không.
     */
    private fun isSameDay(millis: Long, offsetDaysFromToday: Int): Boolean {
        // Tạo Calendar cho mốc cần kiểm tra và mốc tham chiếu (hôm nay + offset)
        val target = Calendar.getInstance().apply { timeInMillis = millis }
        val reference = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offsetDaysFromToday) }
        // Khớp cả năm và thứ tự ngày trong năm (DAY_OF_YEAR)
        return target.get(Calendar.YEAR) == reference.get(Calendar.YEAR) &&
            target.get(Calendar.DAY_OF_YEAR) == reference.get(Calendar.DAY_OF_YEAR)
    }
}
