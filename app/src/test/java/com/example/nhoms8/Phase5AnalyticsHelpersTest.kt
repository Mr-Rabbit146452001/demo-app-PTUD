package com.example.nhoms8

import com.example.nhoms8.core.navigation.SpendlyAnalyticsHelpers
import com.example.nhoms8.domain.model.RecordStatus
import com.example.nhoms8.domain.model.SpendlyCategory
import com.example.nhoms8.domain.model.SpendlyExpense
import com.example.nhoms8.domain.model.SpendlyIncome
import com.example.nhoms8.domain.usecase.DebtTransfer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * Unit Tests kiểm thử bộ hàm phân tích tài chính, gợi ý AI, bộ lọc lịch sử giao dịch
 * và xu hướng báo cáo theo tháng (Phase5AnalyticsHelpersTest).
 */
class Phase5AnalyticsHelpersTest {

    // Bảng ánh xạ mẫu UID -> Họ tên 4 thành viên Nhóm 08 dùng chung cho các ca kiểm thử
    private val memberNames = mapOf(
        "user_hung" to "Lê Văn Hùng",
        "user_linh" to "Lý Việt Linh",
        "user_dat" to "Nguyễn Phan Tấn Đạt",
        "user_binh" to "Lê Trung Bình"
    )

    // Hàm trợ giúp tạo mốc thời gian mili-giây cố định từ (năm, tháng 1..12, ngày, giờ)
    private fun timestampFor(year: Int, month: Int, day: Int, hour: Int = 10): Long {
        // Lưu ý Calendar.MONTH tính từ 0..11 nên truyền month - 1
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    // Ca test 1: kiểm thử hàm computePersonalDebtSummary tính đúng chiều nợ và chiều được trả
    @Test
    fun computePersonalDebtSummary_calculatesYouOweAndYouAreOwedCorrectly() {
        // Tạo 3 lệnh chuyển khoản mẫu: Đạt & Bình trả Hùng (tổng 400k), Hùng trả Linh (80k)
        val transfers = listOf(
            DebtTransfer(fromUserId = "user_dat", toUserId = "user_hung", amount = 250_000L),
            DebtTransfer(fromUserId = "user_binh", toUserId = "user_hung", amount = 150_000L),
            DebtTransfer(fromUserId = "user_hung", toUserId = "user_linh", amount = 80_000L)
        )

        // Kiểm tra với user_hung: nợ 80.000 đ và được trả 250.000 + 150.000 = 400.000 đ
        val (hungOwes, hungIsOwed) = SpendlyAnalyticsHelpers.computePersonalDebtSummary(
            transfers = transfers,
            currentUserId = "user_hung"
        )
        assertEquals(80_000L, hungOwes)
        assertEquals(400_000L, hungIsOwed)

        // Kiểm tra với user_dat: chỉ nợ 250.000 đ và không ai nợ lại (0 đ)
        val (datOwes, datIsOwed) = SpendlyAnalyticsHelpers.computePersonalDebtSummary(
            transfers = transfers,
            currentUserId = "user_dat"
        )
        assertEquals(250_000L, datOwes)
        assertEquals(0L, datIsOwed)

        // Kiểm tra ca biên UID chỉ chứa khoảng trắng -> phải trả về an toàn (0L, 0L)
        val (emptyOwes, emptyIsOwed) = SpendlyAnalyticsHelpers.computePersonalDebtSummary(
            transfers = transfers,
            currentUserId = "   "
        )
        assertEquals(0L, emptyOwes)
        assertEquals(0L, emptyIsOwed)
    }

    // Ca test 2: kiểm thử hàm buildHomeAiSuggestion phủ đủ 4 vùng ngân sách và các chiều nhắc nợ
    @Test
    fun buildHomeAiSuggestion_coversAllFourBudgetZonesAndDebtReminders() {
        // 1. Vùng 0-50% (Bình thường / An toàn)
        val normalAdvice = SpendlyAnalyticsHelpers.buildHomeAiSuggestion(
            budgetRatio = 0.30f,
            youOwe = 0L,
            youAreOwed = 0L,
            groupName = "Quỹ Nhóm 08"
        )
        // Xác nhận chuỗi gợi ý có chứa nhãn trạng thái, tỷ lệ 30% và tên quỹ
        assertTrue(normalAdvice.contains("Bình thường"))
        assertTrue(normalAdvice.contains("30%"))
        assertTrue(normalAdvice.contains("Quỹ Nhóm 08"))

        // 2. Vùng 50-80% (Theo dõi) + Nhắc nợ cần trả
        val watchAdvice = SpendlyAnalyticsHelpers.buildHomeAiSuggestion(
            budgetRatio = 0.65f,
            youOwe = 120_000L,
            youAreOwed = 0L,
            groupName = "Quỹ Nhóm 08"
        )
        // Xác nhận có lời khuyên mức theo dõi, 65% và số tiền đang nợ 120.000 đ
        assertTrue(watchAdvice.contains("theo dõi", ignoreCase = true))
        assertTrue(watchAdvice.contains("65%"))
        assertTrue(watchAdvice.contains("120.000 đ"))

        // 3. Vùng 80-100% (Cảnh báo) + Nhắc khoản được hoàn trả
        val warningAdvice = SpendlyAnalyticsHelpers.buildHomeAiSuggestion(
            budgetRatio = 0.90f,
            youOwe = 0L,
            youAreOwed = 350_000L,
            groupName = "Quỹ Nhóm 08"
        )
        // Xác nhận có cảnh báo mức 90% và thông báo được hoàn trả 350.000 đ
        assertTrue(warningAdvice.contains("Cảnh báo"))
        assertTrue(warningAdvice.contains("90%"))
        assertTrue(warningAdvice.contains("350.000 đ"))

        // 4. Vùng >100% (Vượt ngân sách) + Cả hai chiều nợ
        val exceededAdvice = SpendlyAnalyticsHelpers.buildHomeAiSuggestion(
            budgetRatio = 1.25f,
            youOwe = 100_000L,
            youAreOwed = 200_000L,
            groupName = "Quỹ Nhóm 08"
        )
        // Xác nhận báo vượt ngân sách 125% đồng thời hiển thị đủ cả 2 chiều nợ để bù trừ
        assertTrue(exceededAdvice.contains("Vượt ngân sách"))
        assertTrue(exceededAdvice.contains("125%"))
        assertTrue(exceededAdvice.contains("100.000 đ"))
        assertTrue(exceededAdvice.contains("200.000 đ"))
    }

    // Ca test 3: kiểm thử lọc lịch sử theo từ khóa, loại bỏ bản ghi đã hủy và lọc phạm vi Cá nhân
    @Test
    fun filterHistoryTransactions_filtersBySearchQueryAndScopePersonal() {
        // Tạo 2 mốc thời gian mẫu ngày 15/11/2026 và 14/11/2026
        val nov15 = timestampFor(2026, 11, 15)
        val nov14 = timestampFor(2026, 11, 14)

        // Chuẩn bị 2 khoản chi ACTIVE (của Hùng & Linh) và 1 khoản chi đã xóa mềm CANCELLED
        val expenses = listOf(
            SpendlyExpense(
                expenseId = "exp_1",
                groupId = "grp_1",
                title = "Mua linh kiện cảm biến",
                amount = 500_000L,
                category = SpendlyCategory.EDUCATION,
                payerId = "user_hung",
                payerName = "Lê Văn Hùng",
                expenseDateMillis = nov15,
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "exp_2",
                groupId = "grp_1",
                title = "Cà phê thảo luận sprint",
                amount = 180_000L,
                category = SpendlyCategory.FOOD,
                payerId = "user_linh",
                payerName = "Lý Việt Linh",
                expenseDateMillis = nov14,
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "exp_cancelled",
                groupId = "grp_1",
                title = "Khoản chi đã hủy",
                amount = 999_000L,
                category = SpendlyCategory.OTHER,
                payerId = "user_hung",
                payerName = "Lê Văn Hùng",
                expenseDateMillis = nov15,
                status = RecordStatus.CANCELLED
            )
        )
        // Chuẩn bị 1 khoản nạp quỹ ACTIVE của Hùng
        val incomes = listOf(
            SpendlyIncome(
                incomeId = "inc_1",
                groupId = "grp_1",
                title = "Nạp quỹ đợt 1",
                amount = 2_000_000L,
                payerId = "user_hung",
                payerName = "Lê Văn Hùng",
                incomeDateMillis = nov15,
                status = RecordStatus.ACTIVE
            )
        )

        // Lọc theo từ khóa tìm kiếm "cà phê" (không phân biệt chữ hoa/thường)
        val byQuery = SpendlyAnalyticsHelpers.filterHistoryTransactions(
            expenses = expenses,
            incomes = incomes,
            memberNamesById = memberNames,
            currentUserId = "user_hung",
            searchQuery = "cà phê",
            selectedScope = "Tất cả",
            selectedMemberId = null,
            selectedCategoryLabel = null,
            selectedMonthLabel = "Tất cả"
        )
        // Trải phẳng các nhóm ngày -> kỳ vọng khớp duy nhất khoản chi exp_2
        val queryTx = byQuery.flatMap { it.transactions }
        assertEquals(1, queryTx.size)
        assertEquals("exp_2", queryTx.first().id)

        // Lọc theo phạm vi "Cá nhân" (chỉ giao dịch có payerId == currentUserId và loại exp_cancelled)
        val byPersonalScope = SpendlyAnalyticsHelpers.filterHistoryTransactions(
            expenses = expenses,
            incomes = incomes,
            memberNamesById = memberNames,
            currentUserId = "user_hung",
            searchQuery = "",
            selectedScope = "Cá nhân",
            selectedMemberId = null,
            selectedCategoryLabel = null,
            selectedMonthLabel = "Tất cả"
        )
        // Kỳ vọng chỉ còn 2 giao dịch ACTIVE của Hùng (exp_1 và inc_1) và đều có hậu tố "Cá nhân"
        val personalTx = byPersonalScope.flatMap { it.transactions }
        assertEquals(2, personalTx.size)
        assertTrue(personalTx.map { it.id }.containsAll(listOf("exp_1", "inc_1")))
        assertTrue(personalTx.all { it.subtitle.contains("Cá nhân") })
    }

    // Ca test 4: kiểm thử bộ lọc kết hợp theo Thành viên, Danh mục chi, Danh mục Thu quỹ và Tháng
    @Test
    fun filterHistoryTransactions_filtersByMemberCategoryAndMonth() {
        // Tạo 2 mốc thời gian khác tháng: 10/11/2026 và 20/10/2026
        val nov10 = timestampFor(2026, 11, 10)
        val oct20 = timestampFor(2026, 10, 20)

        // Chuẩn bị 2 khoản chi khác thành viên, khác danh mục và khác tháng
        val expenses = listOf(
            SpendlyExpense(
                expenseId = "exp_nov_food",
                groupId = "grp_1",
                title = "Ăn trưa nhóm",
                amount = 320_000L,
                category = SpendlyCategory.FOOD,
                payerId = "user_dat",
                payerName = "Nguyễn Phan Tấn Đạt",
                expenseDateMillis = nov10,
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "exp_oct_transport",
                groupId = "grp_1",
                title = "Taxi đi hội thảo",
                amount = 150_000L,
                category = SpendlyCategory.TRANSPORT,
                payerId = "user_binh",
                payerName = "Lê Trung Bình",
                expenseDateMillis = oct20,
                status = RecordStatus.ACTIVE
            )
        )
        // Chuẩn bị 1 khoản nạp quỹ tháng 11
        val incomes = listOf(
            SpendlyIncome(
                incomeId = "inc_nov_fund",
                groupId = "grp_1",
                title = "Đóng quỹ tháng 11",
                amount = 1_500_000L,
                payerId = "user_dat",
                payerName = "Nguyễn Phan Tấn Đạt",
                incomeDateMillis = nov10,
                status = RecordStatus.ACTIVE
            )
        )

        // 1. Lọc theo thành viên "user_binh" -> chỉ trả về khoản taxi của Bình
        val byMember = SpendlyAnalyticsHelpers.filterHistoryTransactions(
            expenses = expenses,
            incomes = incomes,
            memberNamesById = memberNames,
            currentUserId = "user_hung",
            searchQuery = "",
            selectedScope = "Nhóm",
            selectedMemberId = "user_binh",
            selectedCategoryLabel = null,
            selectedMonthLabel = "Tất cả"
        )
        val memberTx = byMember.flatMap { it.transactions }
        assertEquals(1, memberTx.size)
        assertEquals("exp_oct_transport", memberTx.first().id)

        // 2. Lọc theo danh mục chi tiêu "Ăn uống" -> chỉ trả về khoản ăn trưa (loại cả khoản thu)
        val byFoodCategory = SpendlyAnalyticsHelpers.filterHistoryTransactions(
            expenses = expenses,
            incomes = incomes,
            memberNamesById = memberNames,
            currentUserId = "user_hung",
            searchQuery = "",
            selectedScope = "Nhóm",
            selectedMemberId = null,
            selectedCategoryLabel = "Ăn uống",
            selectedMonthLabel = "Tất cả"
        )
        val foodTx = byFoodCategory.flatMap { it.transactions }
        assertEquals(1, foodTx.size)
        assertEquals("exp_nov_food", foodTx.first().id)

        // 3. Lọc theo danh mục "Thu quỹ" -> chỉ trả về khoản nạp quỹ có isIncome = true
        val byFundCategory = SpendlyAnalyticsHelpers.filterHistoryTransactions(
            expenses = expenses,
            incomes = incomes,
            memberNamesById = memberNames,
            currentUserId = "user_hung",
            searchQuery = "",
            selectedScope = "Nhóm",
            selectedMemberId = null,
            selectedCategoryLabel = "Thu quỹ",
            selectedMonthLabel = "Tất cả"
        )
        val fundTx = byFundCategory.flatMap { it.transactions }
        assertEquals(1, fundTx.size)
        assertEquals("inc_nov_fund", fundTx.first().id)
        assertTrue(fundTx.first().isIncome)

        // 4. Lọc theo tháng "Tháng 11/2026" -> giữ đúng 2 giao dịch tháng 11 và loại khoản tháng 10
        val byNovMonth = SpendlyAnalyticsHelpers.filterHistoryTransactions(
            expenses = expenses,
            incomes = incomes,
            memberNamesById = memberNames,
            currentUserId = "user_hung",
            searchQuery = "",
            selectedScope = "Nhóm",
            selectedMemberId = null,
            selectedCategoryLabel = null,
            selectedMonthLabel = "Tháng 11/2026"
        )
        val novTx = byNovMonth.flatMap { it.transactions }
        assertEquals(2, novTx.size)
        assertTrue(novTx.map { it.id }.containsAll(listOf("exp_nov_food", "inc_nov_fund")))
    }

    // Ca test 5: kiểm thử gom tổng chi 5 tháng gần nhất (điền 0 đ cho tháng trống và loại khoản đã hủy)
    @Test
    fun computeMonthlyTrendPoints_aggregatesActiveExpensesAcrossLastNMonths() {
        // Chọn mốc tham chiếu là ngày 20/11/2026 -> 5 kỳ gần nhất phải là T7, T8, T9, T10, T11
        val refNov2026 = timestampFor(2026, 11, 20)
        // Tạo dữ liệu chi rải rác ở T8 (400k), T10 (600k + 400k = 1tr), T11 (1.5tr + 900k đã hủy)
        val expenses = listOf(
            SpendlyExpense(
                expenseId = "e_aug",
                amount = 400_000L,
                expenseDateMillis = timestampFor(2026, 8, 12),
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "e_oct_1",
                amount = 600_000L,
                expenseDateMillis = timestampFor(2026, 10, 5),
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "e_oct_2",
                amount = 400_000L,
                expenseDateMillis = timestampFor(2026, 10, 18),
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "e_nov_1",
                amount = 1_500_000L,
                expenseDateMillis = timestampFor(2026, 11, 15),
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "e_nov_cancelled",
                amount = 900_000L,
                expenseDateMillis = timestampFor(2026, 11, 16),
                status = RecordStatus.CANCELLED
            )
        )

        // Gọi hàm tính 5 điểm xu hướng tính tới mốc tháng 11/2026
        val trend = SpendlyAnalyticsHelpers.computeMonthlyTrendPoints(
            expenses = expenses,
            referenceTimeMillis = refNov2026,
            monthCount = 5
        )

        // Xác nhận đúng thứ tự tăng dần T7..T11, tháng trống T7/T9 bằng 0L và khoản hủy không bị cộng vào T11
        assertEquals(
            listOf(
                "T7" to 0L,
                "T8" to 400_000L,
                "T9" to 0L,
                "T10" to 1_000_000L,
                "T11" to 1_500_000L
            ),
            trend
        )
    }

    // Ca test 6: kiểm thử tính % biến động so với tháng trước và trả null khi tháng trước bằng 0 đ
    @Test
    fun computeMonthOverMonthPercent_computesDeltaOrReturnsNullWhenPrevZero() {
        // Tạo dữ liệu tháng 10 chi 1.000.000 đ và tháng 11 chi 1.250.000 đ (tăng 25%)
        val expenses = listOf(
            SpendlyExpense(
                expenseId = "e_oct",
                amount = 1_000_000L,
                expenseDateMillis = timestampFor(2026, 10, 10),
                status = RecordStatus.ACTIVE
            ),
            SpendlyExpense(
                expenseId = "e_nov",
                amount = 1_250_000L,
                expenseDateMillis = timestampFor(2026, 11, 12),
                status = RecordStatus.ACTIVE
            )
        )

        // So sánh Tháng 11/2026 với Tháng 10/2026 -> (1.250k - 1.000k) / 1.000k * 100 = +25.0%
        val novVsOct = SpendlyAnalyticsHelpers.computeMonthOverMonthPercent(
            expenses = expenses,
            targetMonthLabel = "Tháng 11/2026"
        )
        assertNotNull(novVsOct)
        assertEquals(25.0f, novVsOct!!, 0.01f)

        // Tháng 9/2026 không có chi tiêu (0 đ) -> so sánh Tháng 10/2026 với Tháng 9/2026 phải trả về null
        val octVsSep = SpendlyAnalyticsHelpers.computeMonthOverMonthPercent(
            expenses = expenses,
            targetMonthLabel = "Tháng 10/2026"
        )
        assertNull(octVsSep)
    }
}
