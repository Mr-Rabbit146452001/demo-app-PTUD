package com.example.nhoms8.domain.repository

import com.example.nhoms8.domain.model.ExpenseParticipant
import com.example.nhoms8.domain.model.GroupActivity
import com.example.nhoms8.domain.model.GroupRole
import com.example.nhoms8.domain.model.JoinRequestSubmissionResult
import com.example.nhoms8.domain.model.MemberBalance
import com.example.nhoms8.domain.model.SpendlyBudget
import com.example.nhoms8.domain.model.SpendlyExpense
import com.example.nhoms8.domain.model.SpendlyGroup
import com.example.nhoms8.domain.model.SpendlyGroupMember
import com.example.nhoms8.domain.model.SpendlyIncome
import com.example.nhoms8.domain.model.SpendlyJoinRequest
import com.example.nhoms8.domain.model.SpendlyNotification
import com.example.nhoms8.domain.model.SpendlySettlement
import com.example.nhoms8.domain.model.SpendlyUser
import kotlinx.coroutines.flow.Flow

// ==================== KHỐI 1: USERREPOSITORY — HỒ SƠ CHỦ, LIÊN KẾT MOCKBANK & THÔNG BÁO ====================
// Áp dụng Clean Architecture + Interface Segregation: tách hợp đồng nghiệp vụ của tài khoản chủ
// khỏi Firestore để GroupViewModel không phụ thuộc trực tiếp vào Firebase SDK.
/**
 * Giao diện kho dữ liệu hồ sơ người dùng và thông báo cá nhân.
 */
interface UserRepository {
    // --- Nhóm hàm 1.1: Khởi tạo, quan sát realtime & cập nhật hồ sơ cá nhân ---
    suspend fun ensureUserProfile(
        uid: String,
        fullName: String,
        email: String,
        phone: String = ""
    ): Result<SpendlyUser>

    fun observeUserProfile(uid: String): Flow<SpendlyUser?>

    suspend fun updateUserProfile(
        uid: String,
        fullName: String? = null,
        phone: String? = null,
        avatarUrl: String? = null
    ): Result<Unit>

    // --- Nhóm hàm 1.2: Liên kết / hủy liên kết tài khoản ngân hàng MockBank ---
    suspend fun updateLinkedBankAccount(
        uid: String,
        bankAccountNumber: String,
        bankOwnerName: String
    ): Result<Unit>

    // --- Nhóm hàm 1.3: Hộp thư thông báo cá nhân theo thời gian thực ---
    fun observeNotifications(uid: String): Flow<List<SpendlyNotification>>

    suspend fun markNotificationRead(uid: String, notificationId: String): Result<Unit>
}

// ==================== KHỐI 2: GROUPREPOSITORY — ĐA QUỸ, THÀNH VIÊN, DUYỆT GIA NHẬP & PHÂN QUYỀN RBAC ====================
// Hợp đồng quản trị vòng đời quỹ nhóm: quan sát realtime, tạo/gia nhập quỹ, duyệt yêu cầu Pending -> Approved/Rejected/Cancelled,
// thêm thành viên thủ công, phân quyền 4 vai trò (OWNER/ADMIN/MEMBER/VIEWER) và cài đặt quỹ.
/**
 * Giao diện kho dữ liệu quỹ nhóm, thành viên, lời mời và nhật ký hoạt động.
 */
interface GroupRepository {
    // --- Nhóm hàm 2.1: Luồng Flow quan sát danh sách quỹ, chi tiết quỹ, thành viên & nhật ký ---
    fun observeUserGroups(uid: String): Flow<List<SpendlyGroup>>

    fun observeGroup(groupId: String): Flow<SpendlyGroup?>

    fun observeGroupMembers(groupId: String): Flow<List<SpendlyGroupMember>>

    fun observeGroupActivities(groupId: String): Flow<List<GroupActivity>>

    // --- Nhóm hàm 2.2: Tạo quỹ mới & gia nhập trực tiếp qua mã mời ---
    suspend fun createGroup(
        owner: SpendlyUser,
        name: String,
        description: String = "",
        monthlyBudgetLimit: Long = 10_000_000L
    ): Result<SpendlyGroup>

    suspend fun joinGroupByInviteCode(
        user: SpendlyUser,
        inviteCode: String
    ): Result<SpendlyGroup>

    // --- Nhóm hàm 2.3: Quy trình yêu cầu gia nhập & phê duyệt (Pending -> Approved / Rejected / Cancelled) ---
    fun observeGroupJoinRequests(groupId: String): Flow<List<SpendlyJoinRequest>>

    fun observeUserJoinRequests(uid: String): Flow<List<SpendlyJoinRequest>>

    suspend fun requestJoinGroupByInviteCode(
        user: SpendlyUser,
        inviteCode: String
    ): Result<JoinRequestSubmissionResult>

    suspend fun approveJoinRequest(
        groupId: String,
        requestUserId: String,
        reviewer: SpendlyUser
    ): Result<SpendlyGroupMember>

    suspend fun rejectJoinRequest(
        groupId: String,
        requestUserId: String,
        reviewer: SpendlyUser
    ): Result<Unit>

    suspend fun cancelJoinRequest(
        groupId: String,
        userId: String
    ): Result<Unit>

    // --- Nhóm hàm 2.4: Thêm thành viên thủ công & phân quyền RBAC (OWNER/ADMIN/MEMBER/VIEWER) ---
    suspend fun addManualMember(
        groupId: String,
        actorId: String,
        displayName: String,
        phone: String = "",
        role: GroupRole = GroupRole.MEMBER
    ): Result<SpendlyGroupMember>

    suspend fun updateMemberRole(
        groupId: String,
        targetUserId: String,
        role: GroupRole,
        canAddExpense: Boolean = role != GroupRole.VIEWER
    ): Result<Unit>

    suspend fun removeOrLeaveGroup(
        groupId: String,
        targetUserId: String
    ): Result<Unit>

    // --- Nhóm hàm 2.5: Cài đặt quỹ & khởi tạo quỹ mẫu cho tài khoản mới ---
    suspend fun updateGroupSettings(
        groupId: String,
        name: String,
        description: String,
        monthlyBudgetLimit: Long
    ): Result<Unit>

    suspend fun seedStarterGroupIfEmpty(user: SpendlyUser): Result<SpendlyGroup?>
}

/**
 * Giao diện kho dữ liệu sổ cái thu chi, phần chia thành viên và số dư công nợ.
 */
interface TransactionRepository {
    fun observeExpenses(groupId: String): Flow<List<SpendlyExpense>>

    fun observeExpenseDetail(
        groupId: String,
        expenseId: String
    ): Flow<Pair<SpendlyExpense, List<ExpenseParticipant>>?>

    fun observeIncomes(groupId: String): Flow<List<SpendlyIncome>>

    fun observeMemberBalances(groupId: String): Flow<List<MemberBalance>>

    suspend fun createExpenseWithParticipants(
        groupId: String,
        expense: SpendlyExpense,
        participants: List<ExpenseParticipant>
    ): Result<SpendlyExpense>

    suspend fun updateExpenseWithParticipants(
        groupId: String,
        expense: SpendlyExpense,
        participants: List<ExpenseParticipant>
    ): Result<Unit>

    suspend fun cancelExpense(
        groupId: String,
        expenseId: String,
        actorId: String,
        actorName: String
    ): Result<Unit>

    suspend fun createIncome(
        groupId: String,
        income: SpendlyIncome
    ): Result<SpendlyIncome>

    suspend fun cancelIncome(
        groupId: String,
        incomeId: String,
        actorId: String,
        actorName: String
    ): Result<Unit>
}

/**
 * Giao diện kho dữ liệu quy trình quyết toán công nợ 2 bước (Đề xuất -> Xác nhận / Từ chối).
 */
interface SettlementRepository {
    fun observeSettlements(groupId: String): Flow<List<SpendlySettlement>>

    suspend fun createSettlementRequest(
        groupId: String,
        settlement: SpendlySettlement
    ): Result<SpendlySettlement>

    suspend fun confirmSettlement(
        groupId: String,
        settlementId: String,
        actorId: String,
        actorName: String
    ): Result<Unit>

    suspend fun rejectSettlement(
        groupId: String,
        settlementId: String,
        actorId: String,
        actorName: String,
        reason: String = ""
    ): Result<Unit>
}

/**
 * Giao diện kho dữ liệu quản lý ngân sách nhóm và ngân sách theo danh mục.
 */
interface BudgetRepository {
    fun observeBudgets(groupId: String): Flow<List<SpendlyBudget>>

    suspend fun upsertBudget(
        groupId: String,
        budget: SpendlyBudget
    ): Result<SpendlyBudget>

    suspend fun deleteBudget(
        groupId: String,
        budgetId: String
    ): Result<Unit>
}
