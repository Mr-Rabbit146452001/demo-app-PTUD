package com.example.nhoms8.data

import com.example.nhoms8.data.bank.MockBankRepository
import com.example.nhoms8.data.firestore.FirestoreSpendlyRepository
import com.example.nhoms8.domain.repository.BudgetRepository
import com.example.nhoms8.domain.repository.GroupRepository
import com.example.nhoms8.domain.repository.SettlementRepository
import com.example.nhoms8.domain.repository.TransactionRepository
import com.example.nhoms8.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Bộ định vị dịch vụ dùng chung toàn ứng dụng (SpendlyServiceLocator).
 * Khởi tạo lười (lazy) an toàn đa luồng cho Auth, Cloud Firestore, Gemini AI
 * và trạng thái nhóm/quỹ đang được chọn.
 */
object SpendlyServiceLocator {

    // ==================== KHỐI 1: KHỞI TẠO LƯỜI AN TOÀN ĐA LUỒNG (LAZY SYNCHRONIZED SINGLETONS) ====================
    // Dùng LazyThreadSafetyMode.SYNCHRONIZED để đảm bảo mỗi kho dữ liệu chỉ được khởi tạo đúng 1 lần duy nhất
    // dù có nhiều coroutine/thread gọi đồng thời khi ứng dụng mới khởi động.
    val authRepository: FirebaseAuthRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        FirebaseAuthRepository()
    }

    val spendlyRepository: FirestoreSpendlyRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        FirestoreSpendlyRepository()
    }

    val geminiChatRepository: GeminiChatRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        GeminiChatRepository()
    }

    val mockBankRepository: MockBankRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        MockBankRepository()
    }

    // ==================== KHỐI 2: CUNG CẤP REPOSITORY THEO INTERFACE (DEPENDENCY INVERSION) ====================
    // Cùng một thực thể spendlyRepository được phơi bày qua 5 interface miền (Interface Segregation)
    // để tách tầng UI/ViewModel khỏi chi tiết triển khai Firestore và dễ thay bằng In-Memory Repo khi Unit Test.
    val userRepository: UserRepository
        get() = spendlyRepository

    val groupRepository: GroupRepository
        get() = spendlyRepository

    val transactionRepository: TransactionRepository
        get() = spendlyRepository

    val settlementRepository: SettlementRepository
        get() = spendlyRepository

    val budgetRepository: BudgetRepository
        get() = spendlyRepository

    // ==================== KHỐI 3: TRẠNG THÁI QUỸ ĐANG CHỌN TOÀN ỨNG DỤNG (ACTIVE GROUP STATE) ====================
    // Chia sẻ ID quỹ hiện hành qua MutableStateFlow để các màn hình (Danh sách quỹ, Chi tiết quỹ, Hồ sơ)
    // luôn đồng bộ ngữ cảnh nhóm đang làm việc.
    val activeGroupId: MutableStateFlow<String?> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        MutableStateFlow(null)
    }

    /**
     * Cập nhật ID nhóm/quỹ đang hoạt động trên toàn ứng dụng.
     */
    fun setActiveGroup(groupId: String?) {
        activeGroupId.value = groupId?.takeIf { it.isNotBlank() }
    }
}
