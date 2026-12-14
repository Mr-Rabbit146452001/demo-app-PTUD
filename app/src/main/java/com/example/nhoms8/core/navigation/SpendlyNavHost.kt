package com.example.nhoms8.core.navigation

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nhoms8.BottomNavTab
import com.example.nhoms8.ChatbotScreen
import com.example.nhoms8.DebtItem
import com.example.nhoms8.EditMemberScreen
import com.example.nhoms8.FinancialReportScreen
import com.example.nhoms8.GroupMember
import com.example.nhoms8.HomeFundItem
import com.example.nhoms8.HomeScreen
import com.example.nhoms8.LoginScreen
import com.example.nhoms8.MemberBalanceStatus
import com.example.nhoms8.MembersScreen
import com.example.nhoms8.OnboardingScreen1
import com.example.nhoms8.OnboardingScreen2
import com.example.nhoms8.OnboardingScreen3
import com.example.nhoms8.ProfileScreen
import com.example.nhoms8.RecentTransaction
import com.example.nhoms8.SettlementScreen
import com.example.nhoms8.SignUpScreen
import com.example.nhoms8.SplashVideoScreen
import com.example.nhoms8.TransactionHistoryScreen
import com.example.nhoms8.TransactionIconType
import com.example.nhoms8.WelcomeScreen
import com.example.nhoms8.algorithm.FintechAlgorithm
import com.example.nhoms8.core.designsystem.SpendlyBottomBar
import com.example.nhoms8.core.designsystem.SpendlyTab
import com.example.nhoms8.data.SpendlyServiceLocator
import com.example.nhoms8.data.bank.MockBankAccount
import com.example.nhoms8.data.bank.MockBankRepository
import com.example.nhoms8.domain.model.GroupRole
import com.example.nhoms8.domain.model.RecordStatus
import com.example.nhoms8.domain.model.SpendlyCategory
import com.example.nhoms8.domain.model.SpendlyUser
import com.example.nhoms8.feature.auth.ForgotPasswordScreen
import com.example.nhoms8.feature.bank.FundDisbursementScreen
import com.example.nhoms8.feature.bank.FundQrReceiveScreen
import com.example.nhoms8.feature.bank.LinkBankAccountScreen
import com.example.nhoms8.feature.bank.formatMockBankTokens
import com.example.nhoms8.feature.budgets.BudgetManagementScreen
import com.example.nhoms8.feature.budgets.BudgetViewModel
import com.example.nhoms8.feature.chatbot.FinSproutChatPopup
import com.example.nhoms8.feature.chatbot.FinSproutFloatingBubble
import com.example.nhoms8.feature.groups.CreateGroupScreen
import com.example.nhoms8.feature.groups.GroupDetailScreen
import com.example.nhoms8.feature.groups.GroupDetailTab
import com.example.nhoms8.feature.groups.GroupDetailUiState
import com.example.nhoms8.feature.groups.GroupListScreen
import com.example.nhoms8.feature.groups.GroupListUiState
import com.example.nhoms8.feature.groups.GroupViewModel
import com.example.nhoms8.feature.groups.JoinGroupScreen
import com.example.nhoms8.feature.groups.qr.QrScannerScreen
import com.example.nhoms8.feature.notifications.NotificationsScreen
import com.example.nhoms8.feature.profile.EditProfileScreen
import com.example.nhoms8.feature.receipt.ReceiptScannerScreen
import com.example.nhoms8.feature.receipt.ReceiptScannerViewModel
import com.example.nhoms8.feature.settlements.SettlementV2Screen
import com.example.nhoms8.feature.settlements.SettlementViewModel
import com.example.nhoms8.feature.transactions.AddEditExpenseScreen
import com.example.nhoms8.feature.transactions.AddIncomeScreen
import com.example.nhoms8.feature.transactions.AddTransactionModalSheet
import com.example.nhoms8.feature.transactions.ExpenseDetailScreen
import com.example.nhoms8.feature.transactions.SplitBillV2Screen
import com.example.nhoms8.feature.transactions.TransactionViewModel
import com.example.nhoms8.model.CategoryReportItem
import com.example.nhoms8.model.ChatDisbursementProposal
import com.example.nhoms8.model.MemberReportItem
import com.example.nhoms8.ui.theme.SpendlyAmber
import com.example.nhoms8.ui.theme.SpendlyCoralDeep
import com.example.nhoms8.ui.theme.SpendlyIndigo
import com.example.nhoms8.ui.theme.SpendlyLavender
import com.example.nhoms8.ui.theme.SpendlyLavenderDeep
import com.example.nhoms8.ui.theme.SpendlyMint
import com.example.nhoms8.ui.theme.SpendlyMintDeep
import com.example.nhoms8.ui.theme.SpendlySky
import com.example.nhoms8.viewmodel.SpendTogetherViewModel
import com.google.firebase.auth.FirebaseUser
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Trung tâm điều hướng Navigation Compose của Spendly kết nối Onboarding, Auth,
 * Hub 5 tab kính mờ Haze 2.1.0, Đa quỹ nhóm, Sổ cái Thu/Chi/Chia tiền V2,
 * Đối soát V2, Quản lý Ngân sách 4 cấp độ và FinSprout AI.
 */
@Composable
fun SpendlyNavHost(
    modifier: Modifier = Modifier,
    spendTogetherViewModel: SpendTogetherViewModel = viewModel(),
    groupViewModel: GroupViewModel = viewModel(
        factory = GroupViewModel.factory(
            userRepository = SpendlyServiceLocator.userRepository,
            groupRepository = SpendlyServiceLocator.groupRepository,
            transactionRepository = SpendlyServiceLocator.transactionRepository,
            autoBindDefaultUser = SpendlyServiceLocator.authRepository.isUserLoggedIn()
        )
    ),
    transactionViewModel: TransactionViewModel = viewModel(
        factory = TransactionViewModel.factory(
            groupRepository = SpendlyServiceLocator.groupRepository,
            transactionRepository = SpendlyServiceLocator.transactionRepository
        )
    ),
    settlementViewModel: SettlementViewModel = viewModel(
        factory = SettlementViewModel.factory(
            groupRepository = SpendlyServiceLocator.groupRepository,
            transactionRepository = SpendlyServiceLocator.transactionRepository,
            settlementRepository = SpendlyServiceLocator.settlementRepository
        )
    ),
    budgetViewModel: BudgetViewModel = viewModel(
        factory = BudgetViewModel.factory(
            groupRepository = SpendlyServiceLocator.groupRepository,
            transactionRepository = SpendlyServiceLocator.transactionRepository,
            budgetRepository = SpendlyServiceLocator.budgetRepository
        )
    ),
    navController: NavHostController = rememberNavController(),
    startDestination: String = SpendlyRoutes.SPLASH
) {
    val context = LocalContext.current
    val spendTogetherUiState by spendTogetherViewModel.uiState.collectAsStateWithLifecycle()
    val groupsUiState by groupViewModel.groupsUiState.collectAsStateWithLifecycle()
    val currentUser by groupViewModel.currentUser.collectAsStateWithLifecycle()
    val notifications by groupViewModel.notifications.collectAsStateWithLifecycle()

    val emptyGroupDetailFlow = remember { MutableStateFlow(GroupDetailUiState(isLoading = false)) }
    val activeGroupId = groupsUiState.activeGroupId
    val activeGroupDetail by remember(activeGroupId, groupViewModel) {
        val validId = activeGroupId?.takeIf { it.isNotBlank() }
        if (validId != null) groupViewModel.observeGroupDetail(validId) else emptyGroupDetailFlow
    }.collectAsStateWithLifecycle()

    val bottomBarHazeState = rememberHazeState()
    val navCoroutineScope = rememberCoroutineScope()
    var showAddSheet by remember { mutableStateOf(false) }
    var isChatPopupOpen by remember { mutableStateOf(false) }

    // Trạng thái số dư tài khoản MockBank hiển thị trên thẻ tím Trang chủ
    var homeBankAccount by remember { mutableStateOf<MockBankAccount?>(null) }
    var isHomeBankLoading by remember { mutableStateOf(false) }
    var homeBankErrorMessage by remember { mutableStateOf<String?>(null) }
    var homeBankRefreshTrigger by remember { mutableIntStateOf(0) }

    // Trạng thái bộ lọc Lịch sử giao dịch & Báo cáo tài chính
    val defaultMonthYearLabel = remember { "${currentMonthLabel()}/${currentYear()}" }
    var historySearchQuery by rememberSaveable { mutableStateOf("") }
    var historySelectedScope by rememberSaveable { mutableStateOf("Nhóm") }
    var historySelectedMemberId by rememberSaveable { mutableStateOf<String?>(null) }
    var historySelectedCategoryLabel by rememberSaveable { mutableStateOf<String?>(null) }
    var historySelectedMonthLabel by rememberSaveable { mutableStateOf<String?>(null) }
    var reportActiveMonthLabel by rememberSaveable { mutableStateOf(defaultMonthYearLabel) }

    // Kết nối SpendTogetherViewModel với repository Firestore dùng chung & đồng bộ phiên Firebase hiện tại
    LaunchedEffect(Unit) {
        SpendlyServiceLocator.mockBankRepository.init(context)
        spendTogetherViewModel.bindToSpendlyRepository(
            spendlyRepo = SpendlyServiceLocator.spendlyRepository,
            activeGroupIdFlow = SpendlyServiceLocator.activeGroupId
        )
        SpendlyServiceLocator.authRepository.getCurrentUser()?.let { fbUser ->
            syncSignedInUser(
                fbUser = fbUser,
                fallbackEmailOrPhone = fbUser.email.orEmpty(),
                fallbackName = null,
                spendTogetherViewModel = spendTogetherViewModel,
                groupViewModel = groupViewModel
            )
        }
    }

    // Đồng bộ activeGroupId từ GroupViewModel -> ServiceLocator & SpendTogetherViewModel
    LaunchedEffect(groupsUiState.activeGroupId) {
        val selectedGroupId = groupsUiState.activeGroupId
        SpendlyServiceLocator.setActiveGroup(selectedGroupId)
        spendTogetherViewModel.setActiveGroupId(selectedGroupId)
    }

    // Đồng bộ số thông báo chưa đọc & hồ sơ chủ cục bộ theo tài khoản đang đăng nhập
    LaunchedEffect(currentUser.uid) {
        if (currentUser.uid.isNotBlank()) {
            spendTogetherViewModel.observeUnreadNotificationsCount(currentUser.uid)
        }
    }
    LaunchedEffect(currentUser.uid, currentUser.fullName, currentUser.email, currentUser.phone) {
        if (currentUser.uid.isNotBlank() && currentUser.fullName.isNotBlank()) {
            spendTogetherViewModel.updateLocalOwnerProfile(
                name = currentUser.fullName,
                phoneOrEmail = currentUser.phone.ifBlank { currentUser.email }
            )
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val selectedTopLevelTab = SpendlyRoutes.tabForRoute(currentRoute)
    val unreadNotificationsCount = notifications.count { !it.isRead }
        .coerceAtLeast(spendTogetherUiState.unreadNotificationsCount)

    // Tự động đồng bộ số dư MockBank cho thẻ tím Trang chủ khi mở HOME, đổi tài khoản, hoặc bấm Làm mới
    LaunchedEffect(currentRoute, currentUser.bankAccountNumber, homeBankRefreshTrigger) {
        val accountNumber = currentUser.bankAccountNumber.trim()
        if (accountNumber.isBlank()) {
            homeBankAccount = null
            isHomeBankLoading = false
            homeBankErrorMessage = null
            return@LaunchedEffect
        }
        if (homeBankAccount?.accountNumber?.equals(accountNumber, ignoreCase = true) == false) {
            homeBankAccount = null
        }
        if (currentRoute != SpendlyRoutes.HOME) {
            return@LaunchedEffect
        }
        isHomeBankLoading = true
        homeBankErrorMessage = null
        SpendlyServiceLocator.mockBankRepository.init(context)
        SpendlyServiceLocator.mockBankRepository.getAccount(accountNumber)
            .onSuccess { account ->
                homeBankAccount = account
                homeBankErrorMessage = null
            }
            .onFailure { err ->
                homeBankErrorMessage = err.message ?: "Không thể tải số dư MockBank"
            }
        isHomeBankLoading = false
    }

    fun navigateToTopLevelTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateClearingAuthToHome() {
        navController.navigate(SpendlyRoutes.HOME) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun resolveOrPromptActiveGroupId(): String? {
        val targetGroupId = resolveEffectiveGroupId(groupsUiState)
        if (targetGroupId.isNullOrBlank()) {
            Toast.makeText(context, "Vui lòng tạo hoặc chọn một quỹ nhóm trước", Toast.LENGTH_SHORT).show()
            navigateToTopLevelTab(SpendlyRoutes.GROUPS)
            return null
        }
        activateGroupEverywhere(targetGroupId, groupViewModel, spendTogetherViewModel)
        return targetGroupId
    }

    fun startExpenseFlowForActiveGroup() {
        val targetGroupId = resolveOrPromptActiveGroupId() ?: return
        transactionViewModel.startNewExpense(targetGroupId, currentUser.uid)
        navController.navigate(SpendlyRoutes.ADD_EDIT_EXPENSE)
    }

    fun startIncomeFlowForActiveGroup() {
        val targetGroupId = resolveOrPromptActiveGroupId() ?: return
        navController.navigate(SpendlyRoutes.addIncome(targetGroupId))
    }

    fun openChatDisbursementEditor(proposal: ChatDisbursementProposal) {
        val targetGid = resolveOrPromptActiveGroupId()
        if (!targetGid.isNullOrBlank()) {
            spendTogetherViewModel.setPendingDisbursementDraft(proposal)
            isChatPopupOpen = false
            navController.navigate(SpendlyRoutes.fundDisbursement(targetGid))
        }
    }

    fun startReceiptScannerForActiveGroup(target: String = "new_expense") {
        if (currentUser.uid.isBlank()) {
            Toast.makeText(
                context,
                "Vui lòng đăng nhập để quét hóa đơn thêm vào quỹ nhóm",
                Toast.LENGTH_SHORT
            ).show()
            navController.navigate(SpendlyRoutes.LOGIN)
            return
        }
        val targetGroupId = resolveOrPromptActiveGroupId() ?: return
        val currentMember = activeGroupDetail.members
            .takeIf { activeGroupDetail.group?.groupId == targetGroupId }
            ?.firstOrNull { it.userId == currentUser.uid }
        if (currentMember != null && (currentMember.role == GroupRole.VIEWER || !currentMember.canAddExpense)) {
            Toast.makeText(
                context,
                "Tài khoản Người xem không có quyền thêm khoản chi vào nhóm này",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        navController.navigate(SpendlyRoutes.receiptScanner(targetGroupId, target)) {
            launchSingleTop = true
        }
    }

    fun handleDemoLogin(displayName: String, toastMessage: String) {
        val demoPhone = "0912 345 678"
        val demoUid = GroupViewModel.DEFAULT_OFFLINE_USER.uid
        spendTogetherViewModel.onLogin(demoPhone, displayName)
        spendTogetherViewModel.observeUnreadNotificationsCount(demoUid)
        groupViewModel.bindUser(
            SpendlyUser(
                uid = demoUid,
                fullName = displayName,
                email = "hung.le@spendly.vn",
                phone = demoPhone,
                isActive = true
            )
        )
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        navigateClearingAuthToHome()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = bottomBarHazeState)
        ) {
            val emphasizedDecelerate = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = {
                    fadeIn(animationSpec = tween(220, easing = emphasizedDecelerate)) +
                        scaleIn(
                            initialScale = 0.96f,
                            animationSpec = tween(260, easing = emphasizedDecelerate)
                        )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(360, easing = LinearOutSlowInEasing)) +
                        scaleOut(
                            targetScale = 0.96f,
                            animationSpec = tween(380, easing = emphasizedDecelerate)
                        )
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(320, easing = emphasizedDecelerate)) +
                        scaleIn(
                            initialScale = 0.96f,
                            animationSpec = tween(360, easing = emphasizedDecelerate)
                        )
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(200, easing = LinearOutSlowInEasing)) +
                        scaleOut(
                            targetScale = 0.96f,
                            animationSpec = tween(220, easing = emphasizedDecelerate)
                        )
                },
                modifier = Modifier.fillMaxSize()
            ) {
                // ==================== ONBOARDING & AUTH ====================

                composable(SpendlyRoutes.SPLASH) {
                    SplashVideoScreen(
                        onSplashFinished = {
                            val isUserLoggedIn = SpendlyServiceLocator.authRepository.isUserLoggedIn()
                            val nextDestination = if (isUserLoggedIn) SpendlyRoutes.HOME else SpendlyRoutes.WELCOME
                            navController.navigate(nextDestination) {
                                popUpTo(SpendlyRoutes.SPLASH) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(SpendlyRoutes.WELCOME) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                navController.navigate(SpendlyRoutes.ONBOARDING_1)
                            }
                    ) {
                        WelcomeScreen()
                    }
                }

                composable(SpendlyRoutes.ONBOARDING_1) {
                    OnboardingScreen1(
                        onSkipClicked = {
                            navController.navigate(SpendlyRoutes.LOGIN) { launchSingleTop = true }
                        },
                        onContinueClicked = {
                            navController.navigate(SpendlyRoutes.ONBOARDING_2)
                        }
                    )
                }

                composable(SpendlyRoutes.ONBOARDING_2) {
                    OnboardingScreen2(
                        onSkipClicked = {
                            navController.navigate(SpendlyRoutes.LOGIN) { launchSingleTop = true }
                        },
                        onContinueClicked = {
                            navController.navigate(SpendlyRoutes.ONBOARDING_3)
                        }
                    )
                }

                composable(SpendlyRoutes.ONBOARDING_3) {
                    OnboardingScreen3(
                        onSkipClicked = {
                            navController.navigate(SpendlyRoutes.LOGIN) { launchSingleTop = true }
                        },
                        onGetStartedClicked = {
                            navController.navigate(SpendlyRoutes.LOGIN) { launchSingleTop = true }
                        }
                    )
                }

                composable(SpendlyRoutes.LOGIN) {
                    LoginScreen(
                        isLoading = spendTogetherUiState.authLoading,
                        errorMessage = spendTogetherUiState.authErrorMessage,
                        onLoginSubmit = { emailOrPhone, password ->
                            spendTogetherViewModel.signInWithFirebase(emailOrPhone, password) {
                                val fbUser = SpendlyServiceLocator.authRepository.getCurrentUser()
                                if (fbUser != null) {
                                    syncSignedInUser(
                                        fbUser = fbUser,
                                        fallbackEmailOrPhone = emailOrPhone,
                                        fallbackName = null,
                                        spendTogetherViewModel = spendTogetherViewModel,
                                        groupViewModel = groupViewModel
                                    )
                                } else {
                                    val profile = spendTogetherViewModel.uiState.value.userProfile
                                    groupViewModel.bindUser(
                                        SpendlyUser(
                                            uid = GroupViewModel.DEFAULT_OFFLINE_USER.uid,
                                            fullName = profile.name,
                                            email = emailOrPhone,
                                            phone = profile.phoneNumber,
                                            isActive = true
                                        )
                                    )
                                }
                                Toast.makeText(
                                    context,
                                    "Đăng nhập Firebase thành công!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navigateClearingAuthToHome()
                            }
                        },
                        onRegisterClicked = {
                            spendTogetherViewModel.clearAuthError()
                            navController.navigate(SpendlyRoutes.SIGN_UP)
                        },
                        onForgotPasswordClicked = { emailOrPhone ->
                            spendTogetherViewModel.clearAuthError()
                            navController.navigate(SpendlyRoutes.forgotPassword(emailOrPhone))
                        },
                        onGoogleLoginClicked = {
                            handleDemoLogin(
                                displayName = "Lê Văn Hùng (Google)",
                                toastMessage = "Đăng nhập với Google thành công"
                            )
                        },
                        onAppleLoginClicked = {
                            handleDemoLogin(
                                displayName = "Lê Văn Hùng (Apple)",
                                toastMessage = "Đăng nhập với Apple thành công"
                            )
                        }
                    )
                }

                composable(SpendlyRoutes.SIGN_UP) {
                    SignUpScreen(
                        isLoading = spendTogetherUiState.authLoading,
                        errorMessage = spendTogetherUiState.authErrorMessage,
                        onBackClicked = {
                            spendTogetherViewModel.clearAuthError()
                            navController.popBackStack()
                        },
                        onSignUpSubmit = { name, emailOrPhone, password ->
                            spendTogetherViewModel.signUpWithFirebase(name, emailOrPhone, password) {
                                val fbUser = SpendlyServiceLocator.authRepository.getCurrentUser()
                                if (fbUser != null) {
                                    syncSignedInUser(
                                        fbUser = fbUser,
                                        fallbackEmailOrPhone = emailOrPhone,
                                        fallbackName = name,
                                        spendTogetherViewModel = spendTogetherViewModel,
                                        groupViewModel = groupViewModel
                                    )
                                } else {
                                    groupViewModel.bindUser(
                                        SpendlyUser(
                                            uid = GroupViewModel.DEFAULT_OFFLINE_USER.uid,
                                            fullName = name.ifBlank { "Thành viên Spendly" },
                                            email = emailOrPhone,
                                            isActive = true
                                        )
                                    )
                                }
                                Toast.makeText(
                                    context,
                                    "Đăng ký tài khoản Firebase thành công!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navigateClearingAuthToHome()
                            }
                        },
                        onLoginClicked = {
                            spendTogetherViewModel.clearAuthError()
                            navController.popBackStack()
                        },
                        onPickAvatarClicked = {
                            Toast.makeText(
                                context,
                                "Chọn ảnh đại diện từ thư viện",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }

                composable(
                    route = SpendlyRoutes.FORGOT_PASSWORD,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_EMAIL_OR_PHONE) {
                            type = NavType.StringType
                            defaultValue = ""
                            nullable = true
                        }
                    )
                ) { backStackEntry ->
                    val prefill = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_EMAIL_OR_PHONE).orEmpty()
                    var isResetLoading by remember { mutableStateOf(false) }
                    var statusMessage by remember { mutableStateOf<String?>(null) }
                    var isResetError by remember { mutableStateOf(false) }

                    ForgotPasswordScreen(
                        initialEmailOrPhone = prefill,
                        isLoading = isResetLoading,
                        statusMessage = statusMessage,
                        isError = isResetError,
                        onSendResetClicked = { emailOrPhone ->
                            isResetLoading = true
                            statusMessage = null
                            isResetError = false
                            spendTogetherViewModel.sendPasswordReset(emailOrPhone) { msg ->
                                isResetLoading = false
                                statusMessage = msg
                                isResetError = !msg.startsWith("Đã gửi liên kết khôi phục")
                            }
                        },
                        onBackToLoginClicked = {
                            navController.popBackStack()
                        }
                    )
                }

                // ==================== TOP-LEVEL 5-TAB HUB ====================

                composable(SpendlyRoutes.HOME) {
                    val hasLiveGroup = !activeGroupId.isNullOrBlank() && activeGroupDetail.group != null
                    val displayUserName = currentUser.fullName.ifBlank { spendTogetherUiState.userProfile.name }.ifBlank { "Thành viên" }
                    val displayUserInitials = computeInitials(displayUserName)
                    val displayGroupName = if (hasLiveGroup) {
                        activeGroupDetail.group?.name.orEmpty().ifBlank { spendTogetherUiState.activeGroupName }
                    } else {
                        spendTogetherUiState.activeGroupName
                    }
                    val displayBalance = if (hasLiveGroup) {
                        FintechAlgorithm.formatVnd(activeGroupDetail.groupBalance)
                    } else {
                        spendTogetherUiState.budget.totalBalanceFormatted
                    }
                    val displayDeposited = if (hasLiveGroup) {
                        FintechAlgorithm.formatVnd(activeGroupDetail.totalIncome)
                    } else {
                        spendTogetherUiState.budget.depositedAmountFormatted
                    }
                    val displaySpent = if (hasLiveGroup) {
                        FintechAlgorithm.formatVnd(activeGroupDetail.totalExpense)
                    } else {
                        spendTogetherUiState.budget.spentAmountFormatted
                    }
                    val displayRecentTx = if (hasLiveGroup) {
                        buildHomeRecentTransactions(activeGroupDetail)
                    } else {
                        spendTogetherUiState.recentTransactions
                    }

                    val (youOwe, youAreOwed) = SpendlyAnalyticsHelpers.computePersonalDebtSummary(
                        transfers = activeGroupDetail.simplifiedTransfers,
                        currentUserId = currentUser.uid
                    )
                    val youOweFormatted = FintechAlgorithm.formatVnd(youOwe)
                    val youAreOwedFormatted = FintechAlgorithm.formatVnd(youAreOwed)

                    val fundsList = remember(groupsUiState.groups, groupsUiState.groupStats) {
                        groupsUiState.groups.map { g ->
                            val stats = groupsUiState.statsFor(g.groupId)
                            HomeFundItem(
                                groupId = g.groupId,
                                name = g.name,
                                balanceFormatted = FintechAlgorithm.formatVnd(stats.balance),
                                memberCount = g.memberCount.coerceAtLeast(1),
                                transactionCount = stats.transactionCount,
                                budgetRatio = stats.budgetRatio
                            )
                        }
                    }

                    val budgetUsageRatio = if (hasLiveGroup) {
                        activeGroupDetail.budgetRatio
                    } else {
                        val limit = spendTogetherUiState.budget.monthlyLimit.takeIf { it > 0L } ?: 10_000_000L
                        spendTogetherUiState.budget.spentAmount.toFloat() / limit.toFloat()
                    }

                    val aiSuggestionText = SpendlyAnalyticsHelpers.buildHomeAiSuggestion(
                        budgetRatio = budgetUsageRatio,
                        youOwe = youOwe,
                        youAreOwed = youAreOwed,
                        groupName = displayGroupName
                    )

                    val linkedBankNumber = currentUser.bankAccountNumber.trim()
                    val matchedHomeBankAccount = homeBankAccount?.takeIf {
                        linkedBankNumber.isNotBlank() &&
                            it.accountNumber.equals(linkedBankNumber, ignoreCase = true)
                    }
                    val homeBankOwnerName = matchedHomeBankAccount?.ownerName?.ifBlank { currentUser.bankOwnerName }
                        ?: currentUser.bankOwnerName.ifBlank { displayUserName }
                    val homeBankVndFormatted = matchedHomeBankAccount?.let { account ->
                        val resolvedVnd = if (account.vndBalance > 0L || account.tokenBalance == 0.0) {
                            account.vndBalance
                        } else {
                            MockBankRepository.tokensToVnd(account.tokenBalance)
                        }
                        FintechAlgorithm.formatVnd(resolvedVnd)
                    }.orEmpty()
                    val homeBankTokenFormatted = matchedHomeBankAccount?.let { account ->
                        formatMockBankTokens(account.tokenBalance)
                    }.orEmpty()

                    HomeScreen(
                        userName = displayUserName,
                        userInitials = displayUserInitials,
                        groupName = displayGroupName,
                        totalBalance = displayBalance,
                        monthLabel = currentMonthLabel(),
                        depositedAmount = displayDeposited,
                        spentAmount = displaySpent,
                        recentTransactions = displayRecentTx,
                        onNotificationClicked = {
                            navigateToTopLevelTab(SpendlyRoutes.NOTIFICATIONS)
                        },
                        onAddExpenseClicked = {
                            startExpenseFlowForActiveGroup()
                        },
                        onTopUpFundClicked = {
                            startIncomeFlowForActiveGroup()
                        },
                        onSplitBillClicked = {
                            startExpenseFlowForActiveGroup()
                        },
                        onMembersClicked = {
                            val targetGroupId = resolveEffectiveGroupId(groupsUiState)
                            if (targetGroupId.isNullOrBlank()) {
                                navigateToTopLevelTab(SpendlyRoutes.GROUPS)
                            } else {
                                navController.navigate(SpendlyRoutes.groupDetail(targetGroupId))
                            }
                        },
                        onViewAllTransactionsClicked = {
                            navController.navigate(SpendlyRoutes.HISTORY)
                        },
                        onTransactionClicked = { tx ->
                            val liveGroupId = activeGroupDetail.group?.groupId
                            val matchingExpense = if (hasLiveGroup && !liveGroupId.isNullOrBlank()) {
                                activeGroupDetail.expenses.firstOrNull { it.expenseId == tx.id }
                            } else {
                                null
                            }
                            if (matchingExpense != null && !liveGroupId.isNullOrBlank()) {
                                navController.navigate(SpendlyRoutes.expenseDetail(liveGroupId, matchingExpense.expenseId))
                            } else {
                                Toast.makeText(
                                    context,
                                    "Chi tiết: ${tx.title} (${tx.amountFormatted})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onChatbotClicked = {
                            isChatPopupOpen = true
                        },
                        showBottomBar = false,
                        onReportsClicked = {
                            navController.navigate(SpendlyRoutes.REPORTS)
                        },
                        youOweFormatted = youOweFormatted,
                        youAreOwedFormatted = youAreOwedFormatted,
                        budgetUsageRatio = budgetUsageRatio,
                        fundsList = fundsList,
                        aiSuggestionText = aiSuggestionText,
                        onGroupsClicked = {
                            navigateToTopLevelTab(SpendlyRoutes.GROUPS)
                        },
                        onFundClicked = { gId ->
                            activateGroupEverywhere(gId, groupViewModel, spendTogetherViewModel)
                            navController.navigate(SpendlyRoutes.groupDetail(gId))
                        },
                        onSettlementClicked = {
                            val gId = resolveEffectiveGroupId(groupsUiState)
                            if (!gId.isNullOrBlank()) {
                                navController.navigate(SpendlyRoutes.settlementV2(gId))
                            } else {
                                navController.navigate(SpendlyRoutes.SETTLEMENT)
                            }
                        },
                        onBudgetsClicked = {
                            val gId = resolveEffectiveGroupId(groupsUiState)
                            if (!gId.isNullOrBlank()) {
                                navController.navigate(SpendlyRoutes.budgets(gId))
                            } else {
                                navigateToTopLevelTab(SpendlyRoutes.GROUPS)
                            }
                        },
                        bankAccountNumber = linkedBankNumber,
                        bankOwnerName = homeBankOwnerName,
                        bankBalanceVndFormatted = homeBankVndFormatted,
                        bankTokenBalanceFormatted = homeBankTokenFormatted,
                        isBankLoading = isHomeBankLoading,
                        bankErrorMessage = homeBankErrorMessage,
                        onRefreshBankClicked = {
                            if (linkedBankNumber.isNotBlank()) {
                                homeBankRefreshTrigger += 1
                            }
                        },
                        onManageBankClicked = {
                            if (currentUser.uid.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Vui lòng đăng nhập để liên kết tài khoản ngân hàng",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate(SpendlyRoutes.LOGIN)
                            } else {
                                navController.navigate(SpendlyRoutes.LINK_BANK)
                            }
                        }
                    )
                }

                composable(SpendlyRoutes.PROFILE) {
                    val displayUserName = currentUser.fullName.ifBlank { spendTogetherUiState.userProfile.name }.ifBlank { "Thành viên" }
                    val displayInitials = computeInitials(displayUserName)
                    val ownerEmail = currentUser.email.ifBlank {
                        SpendlyServiceLocator.authRepository.getCurrentUser()?.email.orEmpty()
                    }.trim()
                    val ownerPhone = currentUser.phone.trim()
                    val userSubtitle = listOf(ownerEmail, ownerPhone)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                        .ifBlank { "Tài khoản Spendly" }

                    val activeGroup = activeGroupDetail.group
                        ?: groupsUiState.groups.firstOrNull { it.groupId == activeGroupId }
                    val displayGroupName = activeGroup?.name ?: spendTogetherUiState.activeGroupName
                    val displayGroupSubtitle = when {
                        activeGroupDetail.group != null -> {
                            val count = activeGroupDetail.members.size
                                .coerceAtLeast(activeGroupDetail.group?.memberCount ?: 0)
                            "$count thành viên · ${FintechAlgorithm.formatVnd(activeGroupDetail.groupBalance)}"
                        }
                        activeGroup != null -> {
                            "${activeGroup.memberCount} thành viên · ${
                                FintechAlgorithm.formatVnd(groupsUiState.statsFor(activeGroup.groupId).balance)
                            }"
                        }
                        else -> {
                            "${spendTogetherUiState.members.size} thành viên · ${spendTogetherUiState.budget.totalBalanceFormatted}"
                        }
                    }

                    val (profileYouOwe, profileYouAreOwed) = SpendlyAnalyticsHelpers.computePersonalDebtSummary(
                        transfers = activeGroupDetail.simplifiedTransfers,
                        currentUserId = currentUser.uid
                    )
                    val personalDebtsSummary = when {
                        profileYouOwe > 0L && profileYouAreOwed > 0L ->
                            "Bạn nợ ${FintechAlgorithm.formatVnd(profileYouOwe)} · Được trả ${FintechAlgorithm.formatVnd(profileYouAreOwed)}"
                        profileYouOwe > 0L ->
                            "Bạn đang nợ ${FintechAlgorithm.formatVnd(profileYouOwe)}"
                        profileYouAreOwed > 0L ->
                            "Được hoàn trả ${FintechAlgorithm.formatVnd(profileYouAreOwed)}"
                        else ->
                            "Không có khoản nợ tồn đọng"
                    }
                    val linkedBankSummary = if (currentUser.bankAccountNumber.isNotBlank()) {
                        "${currentUser.bankAccountNumber} · ${currentUser.bankOwnerName.ifBlank { currentUser.fullName }}"
                    } else {
                        "Chưa liên kết · Chạm để kết nối"
                    }

                    ProfileScreen(
                        userName = displayUserName,
                        userInitials = displayInitials,
                        userSubtitle = userSubtitle,
                        userAvatarUrl = currentUser.avatarUrl,
                        groupName = displayGroupName,
                        groupSubtitle = displayGroupSubtitle,
                        onEditProfileClicked = {
                            if (currentUser.uid.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Vui lòng đăng nhập để chỉnh sửa thông tin cá nhân",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate(SpendlyRoutes.LOGIN)
                            } else {
                                navController.navigate(SpendlyRoutes.EDIT_PROFILE)
                            }
                        },
                        onChangeGroupClicked = {
                            navigateToTopLevelTab(SpendlyRoutes.GROUPS)
                        },
                        onThemeClicked = {
                            Toast.makeText(context, "Giao diện Spendly Lavender Pastel", Toast.LENGTH_SHORT).show()
                        },
                        onCurrencyClicked = {
                            Toast.makeText(context, "Đơn vị tiền tệ: Việt Nam Đồng (đ)", Toast.LENGTH_SHORT).show()
                        },
                        onSecurityClicked = {
                            Toast.makeText(context, "Cài đặt bảo mật & sinh trắc học", Toast.LENGTH_SHORT).show()
                        },
                        onHelpClicked = {
                            navController.navigate(SpendlyRoutes.WELCOME)
                        },
                        onLogoutClicked = {
                            spendTogetherViewModel.signOutFromFirebase()
                            SpendlyServiceLocator.setActiveGroup(null)
                            spendTogetherViewModel.setActiveGroupId(null)
                            groupViewModel.resetSession()
                            Toast.makeText(context, "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show()
                            navController.navigate(SpendlyRoutes.LOGIN) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        showBottomBar = false,
                        onPersonalHistoryClicked = {
                            historySelectedScope = "Cá nhân"
                            navController.navigate(SpendlyRoutes.HISTORY)
                        },
                        onPersonalBudgetClicked = {
                            val gId = resolveEffectiveGroupId(groupsUiState)
                            if (!gId.isNullOrBlank()) {
                                navController.navigate(SpendlyRoutes.budgets(gId))
                            } else {
                                navigateToTopLevelTab(SpendlyRoutes.GROUPS)
                            }
                        },
                        onPersonalDebtsClicked = {
                            val gId = resolveEffectiveGroupId(groupsUiState)
                            if (!gId.isNullOrBlank()) {
                                navController.navigate(SpendlyRoutes.settlementV2(gId))
                            } else {
                                navController.navigate(SpendlyRoutes.SETTLEMENT)
                            }
                        },
                        personalDebtsSummary = personalDebtsSummary,
                        linkedBankSummary = linkedBankSummary,
                        onLinkBankClicked = {
                            if (currentUser.uid.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Vui lòng đăng nhập để liên kết tài khoản ngân hàng",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate(SpendlyRoutes.LOGIN)
                            } else {
                                navController.navigate(SpendlyRoutes.LINK_BANK)
                            }
                        }
                    )
                }

                composable(SpendlyRoutes.GROUPS) {
                    GroupListScreen(
                        viewModel = groupViewModel,
                        onGroupClick = { groupId ->
                            navController.navigate(SpendlyRoutes.groupDetail(groupId))
                        },
                        onCreateGroupClick = {
                            if (currentUser.uid.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Vui lòng đăng nhập để đồng bộ quỹ trên Cloud Firestore",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate(SpendlyRoutes.LOGIN)
                            } else {
                                groupViewModel.clearMessages()
                                navController.navigate(SpendlyRoutes.CREATE_GROUP)
                            }
                        },
                        onJoinGroupClick = {
                            if (currentUser.uid.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Vui lòng đăng nhập để tham gia quỹ bằng mã mời",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate(SpendlyRoutes.LOGIN)
                            } else {
                                groupViewModel.clearMessages()
                                navController.navigate(SpendlyRoutes.JOIN_GROUP)
                            }
                        },
                        onScanQrClick = {
                            if (currentUser.uid.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Vui lòng đăng nhập để quét mã QR tham gia quỹ",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate(SpendlyRoutes.LOGIN)
                            } else {
                                groupViewModel.clearMessages()
                                navController.navigate(SpendlyRoutes.JOIN_GROUP)
                                navController.navigate(SpendlyRoutes.QR_SCANNER) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(SpendlyRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        viewModel = groupViewModel,
                        onNavigateToGroup = { groupId ->
                            navController.navigate(SpendlyRoutes.groupDetail(groupId))
                        },
                        onNavigateToGroupMembers = { groupId ->
                            navController.navigate(
                                SpendlyRoutes.groupDetail(
                                    groupId = groupId,
                                    initialTab = GroupDetailTab.MEMBERS.name
                                )
                            )
                        }
                    )
                }

                // ==================== MULTI-GROUP FLOWS ====================

                composable(SpendlyRoutes.CREATE_GROUP) {
                    CreateGroupScreen(
                        viewModel = groupViewModel,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onGroupCreated = { group ->
                            activateGroupEverywhere(group.groupId, groupViewModel, spendTogetherViewModel)
                            navController.navigate(SpendlyRoutes.groupDetail(group.groupId)) {
                                popUpTo(SpendlyRoutes.CREATE_GROUP) { inclusive = true }
                            }
                        }
                    )
                }

                composable(SpendlyRoutes.JOIN_GROUP) { backStackEntry ->
                    var scannedInviteCode by rememberSaveable { mutableStateOf("") }
                    var scannedCodeNonce by rememberSaveable { mutableStateOf(0L) }
                    val pendingScannedCode by backStackEntry.savedStateHandle
                        .getStateFlow<String?>(SpendlyRoutes.RESULT_SCANNED_INVITE_CODE, null)
                        .collectAsStateWithLifecycle()

                    LaunchedEffect(pendingScannedCode) {
                        val incoming = pendingScannedCode?.trim()?.uppercase().orEmpty()
                        if (incoming.isNotBlank()) {
                            scannedInviteCode = incoming
                            scannedCodeNonce += 1L
                            backStackEntry.savedStateHandle.remove<String>(
                                SpendlyRoutes.RESULT_SCANNED_INVITE_CODE
                            )
                        }
                    }

                    JoinGroupScreen(
                        viewModel = groupViewModel,
                        initialInviteCode = scannedInviteCode,
                        scannedCodeNonce = scannedCodeNonce,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onScanQrClick = {
                            navController.navigate(SpendlyRoutes.QR_SCANNER) {
                                launchSingleTop = true
                            }
                        },
                        onJoinedGroup = { group ->
                            activateGroupEverywhere(group.groupId, groupViewModel, spendTogetherViewModel)
                            navController.navigate(SpendlyRoutes.groupDetail(group.groupId)) {
                                popUpTo(SpendlyRoutes.JOIN_GROUP) { inclusive = true }
                            }
                        }
                    )
                }

                composable(SpendlyRoutes.QR_SCANNER) {
                    QrScannerScreen(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onInviteCodeScanned = { code ->
                            navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set(SpendlyRoutes.RESULT_SCANNED_INVITE_CODE, code)
                            navController.popBackStack()
                        },
                        onManualInputClick = {
                            navController.popBackStack()
                        }
                    )
                }

                pageFlipComposable(
                    route = SpendlyRoutes.GROUP_DETAIL,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType },
                        navArgument(SpendlyRoutes.ARG_INITIAL_TAB) {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    val rawTab = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_INITIAL_TAB)
                    val resolvedInitialTab = GroupDetailTab.entries.firstOrNull {
                        it.name.equals(rawTab, ignoreCase = true)
                    } ?: GroupDetailTab.OVERVIEW
                    LaunchedEffect(groupId) {
                        if (groupId.isNotBlank()) {
                            activateGroupEverywhere(groupId, groupViewModel, spendTogetherViewModel)
                        }
                    }

                    GroupDetailScreen(
                        groupId = groupId,
                        viewModel = groupViewModel,
                        initialTab = resolvedInitialTab,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onAddExpenseClick = { gId ->
                            transactionViewModel.startNewExpense(gId, currentUser.uid)
                            navController.navigate(SpendlyRoutes.ADD_EDIT_EXPENSE)
                        },
                        onAddIncomeClick = { gId ->
                            navController.navigate(SpendlyRoutes.addIncome(gId))
                        },
                        onAiChatClick = { gId ->
                            activateGroupEverywhere(gId, groupViewModel, spendTogetherViewModel)
                            isChatPopupOpen = true
                        },
                        onExpenseClicked = { expId ->
                            navController.navigate(SpendlyRoutes.expenseDetail(groupId, expId))
                        },
                        onOpenFullSettlement = {
                            navController.navigate(SpendlyRoutes.settlementV2(groupId))
                        },
                        onOpenFullReport = {
                            navController.navigate(SpendlyRoutes.REPORTS)
                        },
                        onOpenBudgets = {
                            navController.navigate(SpendlyRoutes.budgets(groupId))
                        },
                        onOpenFundQr = {
                            navController.navigate(SpendlyRoutes.fundQr(groupId))
                        },
                        onOpenDisbursement = {
                            navController.navigate(SpendlyRoutes.fundDisbursement(groupId))
                        },
                        onLeftGroup = {
                            navController.popBackStack()
                        }
                    )
                }

                // ==================== MOCKBANK LINKING, FUND QR & DISBURSEMENT ====================

                pageFlipComposable(SpendlyRoutes.LINK_BANK) {
                    LinkBankAccountScreen(
                        currentUser = currentUser,
                        mockBankRepository = SpendlyServiceLocator.mockBankRepository,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onAccountLinked = { accountNumber, ownerName, onDone, onError ->
                            groupViewModel.updateLinkedBankAccount(
                                bankAccountNumber = accountNumber,
                                bankOwnerName = ownerName,
                                onSuccess = { onDone() },
                                onError = onError
                            )
                        },
                        onUnlinkAccount = { onDone, onError ->
                            groupViewModel.unlinkBankAccount(
                                onSuccess = { onDone() },
                                onError = onError
                            )
                        }
                    )
                }

                pageFlipComposable(
                    route = SpendlyRoutes.FUND_QR,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    val detail by remember(groupId, groupViewModel) {
                        if (groupId.isNotBlank()) groupViewModel.observeGroupDetail(groupId) else emptyGroupDetailFlow
                    }.collectAsStateWithLifecycle()

                    FundQrReceiveScreen(
                        group = detail.group,
                        mockBankRepository = SpendlyServiceLocator.mockBankRepository,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onPaymentConfirmed = { amountVnd, note, transactionId, onDone, onError ->
                            groupViewModel.recordFundQrIncome(
                                groupId = groupId,
                                amountVnd = amountVnd,
                                note = note,
                                transactionId = transactionId,
                                onSuccess = { onDone() },
                                onError = onError
                            )
                        }
                    )
                }

                pageFlipComposable(
                    route = SpendlyRoutes.FUND_DISBURSEMENT,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    val detail by remember(groupId, groupViewModel) {
                        if (groupId.isNotBlank()) groupViewModel.observeGroupDetail(groupId) else emptyGroupDetailFlow
                    }.collectAsStateWithLifecycle()
                    val pendingDraft by spendTogetherViewModel.pendingDisbursementDraft.collectAsStateWithLifecycle()
                    val draftSnapshot = remember { pendingDraft }

                    LaunchedEffect(draftSnapshot) {
                        if (draftSnapshot != null) {
                            spendTogetherViewModel.clearPendingDisbursementDraft()
                        }
                    }

                    val prefilledTitle = remember(draftSnapshot) { draftSnapshot?.title.orEmpty() }
                    val prefilledTotalAmount = remember(draftSnapshot) { draftSnapshot?.totalAmount ?: 0L }
                    val prefilledAmountsByUserId = remember(draftSnapshot, detail.members) {
                        val draft = draftSnapshot ?: return@remember emptyMap()
                        val resolved = linkedMapOf<String, Long>()
                        draft.recipients.forEach { recipient ->
                            if (recipient.amount <= 0L) return@forEach
                            val matchedMember = detail.members.firstOrNull { member ->
                                recipient.userId.isNotBlank() && member.userId == recipient.userId
                            } ?: detail.members.firstOrNull { member ->
                                val recipientName = recipient.memberName.trim().lowercase()
                                val memberName = member.displayName.trim().lowercase()
                                recipientName.isNotBlank() && (
                                    memberName == recipientName ||
                                        memberName.contains(recipientName) ||
                                        recipientName.contains(memberName)
                                    )
                            }
                            if (matchedMember != null) {
                                resolved[matchedMember.userId] =
                                    (resolved[matchedMember.userId] ?: 0L) + recipient.amount
                            }
                        }
                        resolved
                    }

                    FundDisbursementScreen(
                        group = detail.group,
                        members = detail.members,
                        groupBalanceVnd = detail.groupBalance,
                        mockBankRepository = SpendlyServiceLocator.mockBankRepository,
                        prefilledTitle = prefilledTitle,
                        prefilledTotalAmount = prefilledTotalAmount,
                        prefilledAmountsByUserId = prefilledAmountsByUserId,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onDisbursementCompleted = { title, totalAmountVnd, recipientSplits, batchId, onDone, onError ->
                            groupViewModel.recordFundDisbursement(
                                groupId = groupId,
                                title = title,
                                totalAmountVnd = totalAmountVnd,
                                recipientSplits = recipientSplits,
                                batchId = batchId,
                                onSuccess = { onDone() },
                                onError = onError
                            )
                        }
                    )
                }

                // ==================== SETTLEMENT V2 & BUDGETS 4-LEVEL ====================

                pageFlipComposable(
                    route = SpendlyRoutes.SETTLEMENT_V2,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    SettlementV2Screen(
                        groupId = groupId,
                        currentUserId = currentUser.uid,
                        currentUserName = currentUser.fullName,
                        viewModel = settlementViewModel,
                        onBackClicked = {
                            navController.popBackStack()
                        }
                    )
                }

                pageFlipComposable(
                    route = SpendlyRoutes.BUDGETS,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    BudgetManagementScreen(
                        groupId = groupId,
                        currentUserId = currentUser.uid,
                        viewModel = budgetViewModel,
                        onBackClicked = {
                            navController.popBackStack()
                        }
                    )
                }

                // ==================== TRANSACTIONS & SPLIT BILL V2 ====================

                pageFlipComposable(SpendlyRoutes.ADD_EDIT_EXPENSE) {
                    AddEditExpenseScreen(
                        viewModel = transactionViewModel,
                        onContinueToSplit = {
                            navController.navigate(SpendlyRoutes.SPLIT_BILL_V2)
                        },
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onScanReceiptClicked = {
                            startReceiptScannerForActiveGroup("fill_draft")
                        }
                    )
                }

                composable(
                    route = SpendlyRoutes.RECEIPT_SCANNER,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType },
                        navArgument(SpendlyRoutes.ARG_RETURN_TARGET) {
                            type = NavType.StringType
                            defaultValue = "new_expense"
                        }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    val targetMode = backStackEntry.arguments
                        ?.getString(SpendlyRoutes.ARG_RETURN_TARGET)
                        .orEmpty()
                        .ifBlank { "new_expense" }
                    val scannerViewModel: ReceiptScannerViewModel = viewModel(
                        factory = ReceiptScannerViewModel.factory(
                            groupRepository = SpendlyServiceLocator.groupRepository,
                            transactionRepository = SpendlyServiceLocator.transactionRepository,
                            geminiChatRepository = SpendlyServiceLocator.geminiChatRepository
                        )
                    )

                    ReceiptScannerScreen(
                        groupId = groupId,
                        currentUserId = currentUser.uid,
                        targetMode = targetMode,
                        viewModel = scannerViewModel,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onContinueWithReceipt = { reviewedResult, payerId, payerName ->
                            when (targetMode) {
                                "fill_draft" -> {
                                    transactionViewModel.applyScannedReceiptToDraft(reviewedResult)
                                    navController.popBackStack()
                                }
                                "chat", "chat_popup" -> {
                                    spendTogetherViewModel.attachReceiptProposalToChat(
                                        receipt = reviewedResult,
                                        payerName = payerName,
                                        groupName = activeGroupDetail.group?.name
                                    )
                                    navController.popBackStack()
                                    if (targetMode == "chat_popup") {
                                        isChatPopupOpen = true
                                    }
                                }
                                else -> {
                                    transactionViewModel.startNewExpenseFromReceipt(
                                        groupId = groupId,
                                        currentUserId = currentUser.uid,
                                        receipt = reviewedResult,
                                        preferredPayerId = payerId,
                                        preferredPayerName = payerName
                                    )
                                    navController.navigate(SpendlyRoutes.ADD_EDIT_EXPENSE) {
                                        popUpTo(SpendlyRoutes.RECEIPT_SCANNER) { inclusive = true }
                                    }
                                }
                            }
                        },
                        onQuickSaved = { successMessage ->
                            Toast.makeText(context, successMessage, Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onManualEntryClick = { savedPath ->
                            if (targetMode == "fill_draft") {
                                if (savedPath.isNotBlank()) {
                                    transactionViewModel.updateDraft(receiptUrl = savedPath)
                                }
                                navController.popBackStack()
                            } else {
                                transactionViewModel.startNewExpenseWithReceiptPath(
                                    groupId = groupId,
                                    currentUserId = currentUser.uid,
                                    receiptPath = savedPath
                                )
                                navController.navigate(SpendlyRoutes.ADD_EDIT_EXPENSE) {
                                    popUpTo(SpendlyRoutes.RECEIPT_SCANNER) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                pageFlipComposable(SpendlyRoutes.SPLIT_BILL_V2) {
                    SplitBillV2Screen(
                        viewModel = transactionViewModel,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onSavedSuccess = {
                            Toast.makeText(
                                context,
                                "Đã lưu khoản chi thành công!",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.popBackStack(SpendlyRoutes.ADD_EDIT_EXPENSE, inclusive = true)
                        }
                    )
                }

                pageFlipComposable(
                    route = SpendlyRoutes.ADD_INCOME,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    AddIncomeScreen(
                        viewModel = transactionViewModel,
                        groupId = groupId,
                        currentUserId = currentUser.uid,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onSavedSuccess = {
                            Toast.makeText(
                                context,
                                "Đã ghi nhận khoản nạp quỹ thành công!",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.popBackStack()
                        }
                    )
                }

                pageFlipComposable(
                    route = SpendlyRoutes.EXPENSE_DETAIL,
                    arguments = listOf(
                        navArgument(SpendlyRoutes.ARG_GROUP_ID) { type = NavType.StringType },
                        navArgument(SpendlyRoutes.ARG_EXPENSE_ID) { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val groupId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_GROUP_ID).orEmpty()
                    val expenseId = backStackEntry.arguments?.getString(SpendlyRoutes.ARG_EXPENSE_ID).orEmpty()

                    ExpenseDetailScreen(
                        viewModel = transactionViewModel,
                        groupId = groupId,
                        expenseId = expenseId,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onEditExpenseClicked = { expId ->
                            transactionViewModel.loadExpenseForEdit(groupId, expId)
                            navController.navigate(SpendlyRoutes.ADD_EDIT_EXPENSE)
                        },
                        currentUserId = currentUser.uid,
                        currentUserName = currentUser.fullName
                    )
                }

                // ==================== FINSPROUT AI CHATBOT ====================

                pageFlipComposable(SpendlyRoutes.CHATBOT) {
                    val resolvedActiveGroupName = activeGroupDetail.group?.name
                        ?: spendTogetherUiState.activeGroupName
                    ChatbotScreen(
                        messages = spendTogetherUiState.chatMessages,
                        isTyping = spendTogetherUiState.isChatbotTyping,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onSendMessage = spendTogetherViewModel::sendMessageToChatbot,
                        onConfirmExpense = { messageId ->
                            spendTogetherViewModel.confirmChatExpense(messageId)
                            Toast.makeText(
                                context,
                                "Đã lưu khoản chi vào quỹ nhóm!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onClearChat = spendTogetherViewModel::clearChatHistory,
                        activeGroupName = resolvedActiveGroupName,
                        onScanReceiptClick = {
                            startReceiptScannerForActiveGroup("chat")
                        },
                        onConfirmDisbursement = spendTogetherViewModel::confirmChatDisbursement,
                        onEditDisbursement = ::openChatDisbursementEditor
                    )
                }

                // ==================== LEGACY & FULL-VIEW ROUTES ====================

                // Tuyến màn hình Lịch sử giao dịch mở bằng hiệu ứng lật trang 3D
                pageFlipComposable(SpendlyRoutes.HISTORY) {
                    // Xác định có đang sử dụng nhóm dữ liệu thật (live) hay dữ liệu mẫu dự phòng (legacy)
                    val hasLiveGroup = !activeGroupId.isNullOrBlank() && activeGroupDetail.group != null
                    // Ghép nhãn tháng/năm hiện tại (ví dụ: "Tháng 11/2026") làm mốc mặc định cho bộ lọc
                    val currentMonthYear = "${currentMonthLabel()}/${currentYear()}"
                    // Xây dựng danh sách cặp (mã thành viên -> tên hiển thị) phục vụ bộ lọc thành viên
                    val availableMembers = if (hasLiveGroup) {
                        // Lấy trực tiếp danh sách thành viên từ nhóm dữ liệu thật đang mở
                        activeGroupDetail.members.map { it.userId to it.displayName }
                    } else {
                        // Dự phòng lấy danh sách thành viên từ trạng thái legacy khi chưa có nhóm thật
                        spendTogetherUiState.members.map { it.id to it.name }
                    }
                    // Trích xuất danh sách các tháng có phát sinh thu hoặc chi để hiển thị trong bộ lọc tháng
                    val availableMonths = SpendlyAnalyticsHelpers.extractAvailableMonths(
                        expenses = activeGroupDetail.expenses,
                        incomes = activeGroupDetail.incomes,
                        currentMonthYearLabel = currentMonthYear
                    )
                    // Ghi nhớ danh sách toàn bộ nhãn danh mục chi tiêu cộng thêm mục "Thu quỹ" cho bộ lọc
                    val availableCategories = remember {
                        SpendlyCategory.entries.map { it.label } + "Thu quỹ"
                    }

                    // Lọc và gom nhóm danh sách giao dịch hiển thị theo từ khóa, phạm vi, thành viên, danh mục và tháng
                    val displayGroups = if (hasLiveGroup) {
                        // Áp dụng bộ lọc trên các khoản chi và khoản thu thật của nhóm hiện tại
                        SpendlyAnalyticsHelpers.filterHistoryTransactions(
                            expenses = activeGroupDetail.expenses,
                            incomes = activeGroupDetail.incomes,
                            memberNamesById = activeGroupDetail.memberNamesById,
                            currentUserId = currentUser.uid,
                            searchQuery = historySearchQuery,
                            selectedScope = historySelectedScope,
                            selectedMemberId = historySelectedMemberId,
                            selectedCategoryLabel = historySelectedCategoryLabel,
                            selectedMonthLabel = historySelectedMonthLabel
                        )
                    } else {
                        // Quy đổi mã thành viên đang chọn sang tên hiển thị để so khớp với dữ liệu legacy
                        val selectedMemberName = historySelectedMemberId?.let { id ->
                            availableMembers.firstOrNull { it.first == id }?.second ?: id
                        }
                        // Áp dụng bộ lọc tương ứng trên các nhóm lịch sử mẫu (legacy)
                        SpendlyAnalyticsHelpers.filterLegacyHistoryGroups(
                            groups = spendTogetherUiState.historyGroups,
                            currentUserName = currentUser.fullName.ifBlank { spendTogetherUiState.userProfile.name }.ifBlank { "Thành viên" },
                            searchQuery = historySearchQuery,
                            selectedScope = historySelectedScope,
                            selectedMemberName = selectedMemberName,
                            selectedCategoryLabel = historySelectedCategoryLabel,
                            selectedMonthLabel = historySelectedMonthLabel,
                            currentMonthYearLabel = currentMonthYear
                        )
                    }

                    // Tính tổng số giao dịch đang hoạt động để hiển thị ở phần thống kê đầu màn hình
                    val totalCount = if (hasLiveGroup) {
                        // Đếm tổng số khoản chi và khoản thu có trạng thái ACTIVE trong nhóm thật
                        activeGroupDetail.expenses.count { it.status == RecordStatus.ACTIVE } +
                            activeGroupDetail.incomes.count { it.status == RecordStatus.ACTIVE }
                    } else {
                        // Dự phòng lấy số lượng giao dịch gần đây từ trạng thái legacy
                        spendTogetherUiState.recentTransactions.size
                    }

                    // Dựng màn hình Lịch sử giao dịch kèm dữ liệu đã lọc và các callback tương tác bộ lọc/điều hướng
                    TransactionHistoryScreen(
                        totalTransactionsCount = totalCount,
                        monthText = currentMonthYear,
                        transactionGroups = displayGroups,
                        searchQuery = historySearchQuery,
                        // Cập nhật từ khóa tìm kiếm giao dịch
                        onSearchQueryChange = { historySearchQuery = it },
                        selectedScope = historySelectedScope,
                        // Cập nhật phạm vi lọc giao dịch (Nhóm / Cá nhân)
                        onScopeSelected = { historySelectedScope = it },
                        availableMembers = availableMembers,
                        selectedMemberId = historySelectedMemberId,
                        // Cập nhật thành viên đang lọc
                        onMemberSelected = { historySelectedMemberId = it },
                        availableCategories = availableCategories,
                        selectedCategoryLabel = historySelectedCategoryLabel,
                        // Cập nhật danh mục giao dịch đang lọc
                        onCategorySelected = { historySelectedCategoryLabel = it },
                        availableMonths = availableMonths,
                        selectedMonthLabel = historySelectedMonthLabel,
                        // Cập nhật tháng đang lọc
                        onMonthSelected = { historySelectedMonthLabel = it },
                        // Đặt lại toàn bộ bộ lọc tìm kiếm và đồng bộ xóa bộ lọc về ViewModel legacy
                        onClearFilterClicked = {
                            // Xóa từ khóa tìm kiếm hiện tại
                            historySearchQuery = ""
                            // Đưa phạm vi lọc về mặc định toàn "Nhóm"
                            historySelectedScope = "Nhóm"
                            // Bỏ lọc theo thành viên
                            historySelectedMemberId = null
                            // Bỏ lọc theo danh mục
                            historySelectedCategoryLabel = null
                            // Bỏ lọc theo tháng
                            historySelectedMonthLabel = null
                            // Gọi xóa bộ lọc trên ViewModel legacy cho đồng bộ
                            spendTogetherViewModel.onClearFilter()
                        },
                        // Xử lý khi người dùng nhấn chọn một dòng giao dịch trong danh sách
                        onTransactionClicked = { tx ->
                            // Lấy mã nhóm hiện tại đang xem
                            val liveGroupId = activeGroupDetail.group?.groupId
                            // Tìm khoản chi thật khớp mã giao dịch nếu đang hiển thị nhóm live
                            val matchedExpense = if (hasLiveGroup && !liveGroupId.isNullOrBlank()) {
                                activeGroupDetail.expenses.firstOrNull { it.expenseId == tx.id }
                            } else {
                                null
                            }
                            // Nếu tìm thấy khoản chi thật thì mở màn hình chi tiết khoản chi
                            if (matchedExpense != null && !liveGroupId.isNullOrBlank()) {
                                navController.navigate(SpendlyRoutes.expenseDetail(liveGroupId, matchedExpense.expenseId))
                            } else {
                                // Với khoản thu hoặc dữ liệu mẫu, hiện thông báo Toast tóm tắt nhanh giao dịch
                                Toast.makeText(
                                    context,
                                    "Giao dịch: ${tx.title} (${tx.amountFormatted})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        // Điều hướng sang tab tương ứng khi người dùng chọn mục trên thanh điều hướng đáy
                        onNavTabSelected = { tab ->
                            handleLegacyTabNavigation(tab, navController, ::navigateToTopLevelTab)
                        },
                        // Quay lại màn hình trước đó trên ngăn xếp điều hướng
                        onBackClicked = {
                            navController.popBackStack()
                        }
                    )
                }

                // Tuyến màn hình Báo cáo tài chính mở bằng hiệu ứng lật trang 3D
                pageFlipComposable(SpendlyRoutes.REPORTS) {
                    // Xác định đang lấy số liệu báo cáo từ nhóm dữ liệu thật hay trạng thái dự phòng legacy
                    val hasLiveGroup = !activeGroupId.isNullOrBlank() && activeGroupDetail.group != null
                    // Tạo chuỗi tháng/năm hiện tại để đảm bảo luôn có mặt trong danh sách tháng lọc
                    val currentMonthYear = "${currentMonthLabel()}/${currentYear()}"
                    // Lấy tên nhóm để hiển thị ở phần phụ đề phân tích
                    val reportGroupName = if (hasLiveGroup) {
                        activeGroupDetail.group?.name.orEmpty()
                    } else {
                        spendTogetherUiState.activeGroupName
                    }
                    // Định dạng ngắn gọn tổng tiền thu quỹ cho thẻ tóm tắt
                    val totalIncomeText = if (hasLiveGroup) {
                        FintechAlgorithm.formatShortVnd(activeGroupDetail.totalIncome)
                    } else {
                        spendTogetherUiState.budget.depositedAmountFormatted.replace(" đ", "")
                    }
                    // Định dạng ngắn gọn tổng tiền đã chi cho thẻ tóm tắt
                    val totalExpenseText = if (hasLiveGroup) {
                        FintechAlgorithm.formatShortVnd(activeGroupDetail.totalExpense)
                    } else {
                        spendTogetherUiState.budget.spentAmountFormatted.replace(" đ", "")
                    }
                    // Định dạng ngắn gọn số dư quỹ kèm dấu âm/dương
                    val totalBalanceText = if (hasLiveGroup) {
                        formatCompactSignedVnd(activeGroupDetail.groupBalance)
                    } else {
                        spendTogetherUiState.budget.totalBalanceFormatted.replace(" đ", "")
                    }
                    // Định dạng đầy đủ tổng chi tiêu bằng VND để hiển thị nổi bật trên biểu đồ tròn
                    val totalSpentFormatted = if (hasLiveGroup) {
                        FintechAlgorithm.formatVnd(activeGroupDetail.totalExpense)
                    } else {
                        spendTogetherUiState.totalSpentFormatted
                    }
                    // Xây dựng dữ liệu phân bổ chi tiêu theo danh mục cho biểu đồ tròn
                    val categoryItems = if (hasLiveGroup) {
                        buildCategoryReportItems(activeGroupDetail)
                    } else {
                        spendTogetherUiState.categoryReportItems
                    }
                    // Xây dựng dữ liệu mức chi theo từng thành viên cho biểu đồ cột
                    val memberItems = if (hasLiveGroup) {
                        buildMemberReportItems(activeGroupDetail)
                    } else {
                        spendTogetherUiState.memberReportItems
                    }
                    // Tạo ghi chú tóm tắt thành viên chi tiêu nhiều nhất trong nhóm
                    val topSpenderNote = if (hasLiveGroup) {
                        buildHighestSpenderNote(memberItems)
                    } else {
                        spendTogetherUiState.highestSpenderNote
                    }

                    // Trích xuất danh sách các tháng có dữ liệu thu/chi phục vụ chuyển kỳ báo cáo
                    val availableMonths = SpendlyAnalyticsHelpers.extractAvailableMonths(
                        expenses = activeGroupDetail.expenses,
                        incomes = activeGroupDetail.incomes,
                        currentMonthYearLabel = currentMonthYear
                    )
                    // Tính chuỗi điểm xu hướng chi tiêu qua các tháng cho biểu đồ xu hướng
                    val monthlyTrendPoints = SpendlyAnalyticsHelpers.computeMonthlyTrendPoints(
                        expenses = activeGroupDetail.expenses
                    )
                    // Tính tỷ lệ phần trăm tăng/giảm chi tiêu của tháng đang chọn so với tháng trước đó
                    val monthComparisonPercent = SpendlyAnalyticsHelpers.computeMonthOverMonthPercent(
                        expenses = activeGroupDetail.expenses,
                        targetMonthLabel = reportActiveMonthLabel
                    )

                    // Dựng màn hình Báo cáo tài chính với đầy đủ tổng quan, phân bổ danh mục/thành viên và xu hướng tháng
                    FinancialReportScreen(
                        groupTitle = "Báo cáo",
                        groupSubtitle = "Phân tích $reportGroupName",
                        totalIncomeText = totalIncomeText,
                        totalExpenseText = totalExpenseText,
                        totalBalanceText = totalBalanceText,
                        totalSpentFormatted = totalSpentFormatted,
                        categoryBreakdown = categoryItems,
                        memberBreakdown = memberItems,
                        highestSpenderNote = topSpenderNote,
                        monthlyTrendPoints = monthlyTrendPoints,
                        monthComparisonPercent = monthComparisonPercent,
                        activeMonthLabel = reportActiveMonthLabel,
                        availableMonths = availableMonths,
                        // Cập nhật tháng báo cáo đang chọn khi người dùng đổi bộ lọc kỳ thống kê
                        onMonthSelected = { selectedMonth ->
                            reportActiveMonthLabel = selectedMonth
                        },
                        // Quay lại màn hình trước đó trên ngăn xếp điều hướng
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        // Callback xuất báo cáo (chờ mở rộng ở phiên bản sau)
                        onExportReportClicked = {},
                        // Hiển thị Toast gợi ý chọn tháng báo cáo
                        onFilterMonthClicked = {
                            Toast.makeText(context, "Chọn tháng báo cáo", Toast.LENGTH_SHORT).show()
                        },
                        // Hiển thị Toast mô tả chức năng so sánh chi tiêu với tháng trước
                        onCompareMonthClicked = {
                            Toast.makeText(context, "So sánh chi tiêu với tháng trước", Toast.LENGTH_SHORT).show()
                        },
                        // Điều hướng sang tab tương ứng khi người dùng bấm thanh điều hướng đáy
                        onNavTabSelected = { tab ->
                            handleLegacyTabNavigation(tab, navController, ::navigateToTopLevelTab)
                        }
                    )
                }

                pageFlipComposable(SpendlyRoutes.SETTLEMENT) {
                    val hasLiveGroup = !activeGroupId.isNullOrBlank() && activeGroupDetail.group != null
                    val settlementGroupName = if (hasLiveGroup) {
                        activeGroupDetail.group?.name.orEmpty()
                    } else {
                        spendTogetherUiState.activeGroupName
                    }
                    val debtsList = if (hasLiveGroup) {
                        buildDebtItems(activeGroupDetail)
                    } else {
                        spendTogetherUiState.debts
                    }

                    SettlementScreen(
                        groupTitle = "Ai nợ ai?",
                        groupSubtitle = "Quyết toán $settlementGroupName",
                        debtsList = debtsList,
                        autoReminder = spendTogetherUiState.autoReminderEnabled,
                        onToggleAutoReminder = spendTogetherViewModel::onToggleAutoReminder,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onHistoryClicked = {
                            navController.navigate(SpendlyRoutes.HISTORY)
                        },
                        onSettleDebtClicked = { debt ->
                            if (hasLiveGroup) {
                                Toast.makeText(
                                    context,
                                    "Đã ghi nhận nhắc quyết toán ${debt.amountFormatted} cho ${debt.debtorName}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                spendTogetherViewModel.onSettleDebt(debt.id)
                                Toast.makeText(
                                    context,
                                    "Đã xác nhận thanh toán cho ${debt.debtorName}!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }

                composable(SpendlyRoutes.MEMBERS) {
                    val hasLiveGroup = !activeGroupId.isNullOrBlank() && activeGroupDetail.group != null
                    val membersGroupName = if (hasLiveGroup) {
                        activeGroupDetail.group?.name.orEmpty()
                    } else {
                        spendTogetherUiState.activeGroupName
                    }
                    val membersList = if (hasLiveGroup) {
                        buildGroupMembers(activeGroupDetail)
                    } else {
                        spendTogetherUiState.members
                    }
                    val totalContributed = if (hasLiveGroup) {
                        FintechAlgorithm.formatVnd(activeGroupDetail.totalIncome)
                    } else {
                        spendTogetherUiState.totalContributedAmount
                    }

                    MembersScreen(
                        groupTitle = "Thành viên",
                        groupSubtitle = "${membersList.size} người trong $membersGroupName",
                        totalContributedAmount = totalContributed,
                        membersList = membersList,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onAddMemberSubmit = { name, phone, isLeader ->
                            val liveGroupId = activeGroupDetail.group?.groupId
                            if (hasLiveGroup && !liveGroupId.isNullOrBlank()) {
                                groupViewModel.addManualMember(
                                    groupId = liveGroupId,
                                    name = name,
                                    phone = phone,
                                    role = if (isLeader) GroupRole.ADMIN else GroupRole.MEMBER
                                )
                            } else {
                                spendTogetherViewModel.onAddMember(name, phone, isLeader)
                            }
                            Toast.makeText(
                                context,
                                "Đã thêm thành viên $name vào nhóm!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onMemberClicked = { member ->
                            spendTogetherViewModel.onSelectMemberForEdit(member)
                            navController.navigate(SpendlyRoutes.EDIT_MEMBER)
                        }
                    )
                }

                composable(SpendlyRoutes.EDIT_PROFILE) {
                    var isSavingProfile by remember { mutableStateOf(false) }
                    var profileErrorMessage by remember { mutableStateOf<String?>(null) }
                    val ownerEmail = currentUser.email.ifBlank {
                        SpendlyServiceLocator.authRepository.getCurrentUser()?.email.orEmpty()
                    }
                    val ownerUser = currentUser.copy(email = ownerEmail)

                    EditProfileScreen(
                        user = ownerUser,
                        isSaving = isSavingProfile,
                        errorMessage = profileErrorMessage,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onChangePasswordClicked = {
                            navController.navigate(SpendlyRoutes.forgotPassword(ownerUser.email))
                        },
                        onSaveClicked = { fullName, phone, avatarUrl ->
                            isSavingProfile = true
                            profileErrorMessage = null
                            groupViewModel.updateCurrentUserProfile(
                                fullName = fullName,
                                phone = phone,
                                avatarUrl = avatarUrl,
                                onSuccess = { updated ->
                                    navCoroutineScope.launch {
                                        SpendlyServiceLocator.authRepository.updateDisplayName(updated.fullName)
                                    }
                                    spendTogetherViewModel.updateLocalOwnerProfile(
                                        name = updated.fullName,
                                        phoneOrEmail = updated.phone.ifBlank { updated.email }
                                    )
                                    isSavingProfile = false
                                    Toast.makeText(
                                        context,
                                        "Đã cập nhật thông tin cá nhân",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    navController.popBackStack()
                                },
                                onError = { message ->
                                    isSavingProfile = false
                                    profileErrorMessage = message
                                }
                            )
                        }
                    )
                }

                composable(SpendlyRoutes.EDIT_MEMBER) {
                    val activeMember = spendTogetherUiState.selectedMember
                        ?: spendTogetherUiState.members.firstOrNull()
                    val fallbackName = currentUser.fullName.ifBlank { "Nguyễn Phan Tấn Đạt" }
                    EditMemberScreen(
                        initialMemberName = activeMember?.name ?: fallbackName,
                        initialInitials = activeMember?.initials ?: computeInitials(fallbackName),
                        initialPhoneNumber = activeMember?.phoneNumber
                            ?: currentUser.phone.ifBlank { "0986 420 115" },
                        initialIsLeader = activeMember?.isLeader ?: false,
                        initialCanAddExpense = true,
                        onBackClicked = {
                            navController.popBackStack()
                        },
                        onChangeAvatarClicked = {
                            Toast.makeText(context, "Chọn ảnh đại diện mới", Toast.LENGTH_SHORT).show()
                        },
                        onSaveClicked = { name, phone, isLeader, canAddExpense ->
                            spendTogetherViewModel.onSaveMember(name, phone, isLeader, canAddExpense)
                            Toast.makeText(context, "Đã lưu thông tin của $name", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onDeleteMemberClicked = {
                            activeMember?.let { spendTogetherViewModel.onDeleteMember(it.id) }
                            Toast.makeText(
                                context,
                                "Đã xóa ${activeMember?.name ?: "thành viên"} khỏi nhóm",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        if (selectedTopLevelTab != null) {
            SpendlyBottomBar(
                selectedTab = selectedTopLevelTab,
                onTabSelected = { tab ->
                    when (tab) {
                        SpendlyTab.HOME -> navigateToTopLevelTab(SpendlyRoutes.HOME)
                        SpendlyTab.PROFILE -> navigateToTopLevelTab(SpendlyRoutes.PROFILE)
                        SpendlyTab.ADD -> showAddSheet = true
                        SpendlyTab.GROUPS -> navigateToTopLevelTab(SpendlyRoutes.GROUPS)
                        SpendlyTab.NOTIFICATIONS -> navigateToTopLevelTab(SpendlyRoutes.NOTIFICATIONS)
                    }
                },
                onAddClick = { showAddSheet = true },
                unreadNotificationsCount = unreadNotificationsCount,
                hazeState = bottomBarHazeState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        val showChatbotEntry = selectedTopLevelTab != null ||
            currentRoute == SpendlyRoutes.GROUP_DETAIL ||
            currentRoute?.startsWith("group_detail/") == true
        if (showChatbotEntry && !showAddSheet && !isChatPopupOpen) {
            FinSproutFloatingBubble(
                onClick = { isChatPopupOpen = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(
                        end = 16.dp,
                        bottom = if (selectedTopLevelTab != null) 104.dp else 20.dp
                    )
            )
        }

        val popupGroupName = activeGroupDetail.group?.name ?: spendTogetherUiState.activeGroupName
        FinSproutChatPopup(
            visible = isChatPopupOpen,
            messages = spendTogetherUiState.chatMessages,
            isTyping = spendTogetherUiState.isChatbotTyping,
            activeGroupName = popupGroupName,
            hazeState = bottomBarHazeState,
            onDismiss = { isChatPopupOpen = false },
            onExpandFullScreen = {
                isChatPopupOpen = false
                navController.navigate(SpendlyRoutes.CHATBOT) {
                    launchSingleTop = true
                }
            },
            onSendMessage = spendTogetherViewModel::sendMessageToChatbot,
            onConfirmExpense = { messageId ->
                spendTogetherViewModel.confirmChatExpense(messageId)
                Toast.makeText(
                    context,
                    "Đã lưu khoản chi vào quỹ nhóm!",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onClearChat = spendTogetherViewModel::clearChatHistory,
            onScanReceiptClick = {
                isChatPopupOpen = false
                startReceiptScannerForActiveGroup("chat_popup")
            },
            onConfirmDisbursement = spendTogetherViewModel::confirmChatDisbursement,
            onEditDisbursement = ::openChatDisbursementEditor
        )
    }

    if (showAddSheet) {
        val effectiveGroupId = resolveEffectiveGroupId(groupsUiState)
        val effectiveGroupName = activeGroupDetail.group?.name
            ?: groupsUiState.groups.firstOrNull { it.groupId == effectiveGroupId }?.name
            ?: spendTogetherUiState.activeGroupName

        AddTransactionModalSheet(
            onDismissRequest = { showAddSheet = false },
            activeGroupName = effectiveGroupName,
            hazeState = bottomBarHazeState,
            onAddExpenseClick = {
                startExpenseFlowForActiveGroup()
            },
            onAddIncomeClick = {
                startIncomeFlowForActiveGroup()
            },
            onAiQuickEntryClick = {
                if (!effectiveGroupId.isNullOrBlank()) {
                    activateGroupEverywhere(effectiveGroupId, groupViewModel, spendTogetherViewModel)
                }
                isChatPopupOpen = true
            },
            onScanReceiptClick = {
                startReceiptScannerForActiveGroup("new_expense")
            }
        )
    }
}

private fun syncSignedInUser(
    fbUser: FirebaseUser,
    fallbackEmailOrPhone: String,
    fallbackName: String?,
    spendTogetherViewModel: SpendTogetherViewModel,
    groupViewModel: GroupViewModel
) {
    val resolvedEmail = fbUser.email?.takeIf { it.isNotBlank() } ?: fallbackEmailOrPhone
    val resolvedName = fallbackName?.takeIf { it.isNotBlank() }
        ?: fbUser.displayName?.takeIf { it.isNotBlank() }
        ?: resolvedEmail.substringBefore('@').takeIf { it.isNotBlank() }
        ?: "Thành viên Spendly"

    spendTogetherViewModel.syncFirebaseUser(
        uid = fbUser.uid,
        name = resolvedName,
        email = resolvedEmail
    )
    groupViewModel.bindUser(
        SpendlyUser(
            uid = fbUser.uid,
            fullName = resolvedName,
            email = resolvedEmail,
            phone = fbUser.phoneNumber.orEmpty(),
            isActive = true
        )
    )
}

private fun resolveEffectiveGroupId(groupsUiState: GroupListUiState): String? {
    return groupsUiState.activeGroupId?.takeIf { it.isNotBlank() }
        ?: groupsUiState.groups.firstOrNull()?.groupId?.takeIf { it.isNotBlank() }
}

private fun activateGroupEverywhere(
    groupId: String,
    groupViewModel: GroupViewModel,
    spendTogetherViewModel: SpendTogetherViewModel
) {
    groupViewModel.setActiveGroup(groupId)
    SpendlyServiceLocator.setActiveGroup(groupId)
    spendTogetherViewModel.setActiveGroupId(groupId)
}

private fun handleLegacyTabNavigation(
    tab: BottomNavTab,
    navController: NavHostController,
    navigateToTopLevelTab: (String) -> Unit
) {
    when (tab) {
        BottomNavTab.HOME -> navigateToTopLevelTab(SpendlyRoutes.HOME)
        BottomNavTab.HISTORY -> navController.navigate(SpendlyRoutes.HISTORY) {
            launchSingleTop = true
        }
        BottomNavTab.REPORTS -> navController.navigate(SpendlyRoutes.REPORTS) {
            launchSingleTop = true
        }
        BottomNavTab.PROFILE -> navigateToTopLevelTab(SpendlyRoutes.PROFILE)
    }
}

private data class HomeLedgerFeedItem(
    val sortTimestamp: Long,
    val recentTransaction: RecentTransaction
)

private fun buildHomeRecentTransactions(detail: GroupDetailUiState): List<RecentTransaction> {
    val expenseItems = detail.expenses
        .filter { it.status == RecordStatus.ACTIVE }
        .map { exp ->
            val ts = exp.expenseDateMillis.takeIf { it > 0L } ?: exp.createdAtMillis
            val payer = exp.payerName.ifBlank {
                detail.memberNamesById[exp.payerId].orEmpty().ifBlank { "Thành viên" }
            }
            HomeLedgerFeedItem(
                sortTimestamp = ts,
                recentTransaction = RecentTransaction(
                    id = exp.expenseId,
                    title = exp.title,
                    subtitle = "${formatShortRelativeDate(ts)} · $payer đã trả",
                    amountFormatted = "-${FintechAlgorithm.formatVnd(exp.amount)}",
                    isIncome = false,
                    iconType = when (exp.category) {
                        SpendlyCategory.HOUSING,
                        SpendlyCategory.UTILITIES -> TransactionIconType.INTERNET
                        else -> TransactionIconType.GROCERY
                    }
                )
            )
        }

    val incomeItems = detail.incomes
        .filter { it.status == RecordStatus.ACTIVE }
        .map { inc ->
            val ts = inc.incomeDateMillis.takeIf { it > 0L } ?: inc.createdAtMillis
            val payer = inc.payerName.ifBlank {
                detail.memberNamesById[inc.payerId].orEmpty().ifBlank { "Thành viên" }
            }
            HomeLedgerFeedItem(
                sortTimestamp = ts,
                recentTransaction = RecentTransaction(
                    id = inc.incomeId,
                    title = inc.title,
                    subtitle = "${formatShortRelativeDate(ts)} · $payer nạp quỹ",
                    amountFormatted = "+${FintechAlgorithm.formatVnd(inc.amount)}",
                    isIncome = true,
                    iconType = TransactionIconType.DEPOSIT
                )
            )
        }

    return (expenseItems + incomeItems)
        .sortedByDescending { it.sortTimestamp }
        .take(10)
        .map { it.recentTransaction }
}

/**
 * Chuyển đổi dữ liệu phân bổ chi tiêu theo danh mục của nhóm thành danh sách lát cắt biểu đồ tròn kèm tỷ lệ phần trăm, góc quét và màu sắc.
 */
private fun buildCategoryReportItems(detail: GroupDetailUiState): List<CategoryReportItem> {
    // Bảng màu luân phiên dùng để tô các lát cắt danh mục trên biểu đồ tròn
    val palette = listOf(
        SpendlyLavenderDeep,
        SpendlyMintDeep,
        SpendlySky,
        SpendlyAmber,
        SpendlyCoralDeep,
        SpendlyIndigo,
        SpendlyLavender,
        SpendlyMint,
        Color(0xFF7B6F99)
    )
    // Duyệt từng danh mục chi tiêu kèm chỉ số để tạo đối tượng CategoryReportItem tương ứng
    return detail.categoryBreakdown.mapIndexed { index, item ->
        // Quy đổi tỷ trọng [0..1] sang phần trăm [0..100]
        val pct = item.ratio * 100f
        // Đóng gói thông tin hiển thị và góc vẽ của từng danh mục trên biểu đồ
        CategoryReportItem(
            // Ánh xạ sang enum danh mục tương thích với màn hình báo cáo
            category = item.category.toLegacyExpenseCategory(),
            // Tên hiển thị tiếng Việt của danh mục
            categoryName = item.category.label,
            // Tổng số tiền chi (VND) thuộc danh mục này
            amount = item.totalAmount,
            // Số tiền định dạng rút gọn hiển thị cạnh chú thích danh mục
            amountFormatted = FintechAlgorithm.formatShortVnd(item.totalAmount),
            // Tỷ lệ phần trăm chi tiêu của danh mục
            percentage = pct,
            // Tính góc quét trên đường tròn 360° (mỗi 1% tương ứng 3.6°)
            sweepAngle = pct * 3.6f,
            // Lấy màu xoay vòng theo chỉ số trong bảng màu palette
            color = palette[index % palette.size]
        )
    }
}

/**
 * Tổng hợp mức chi tiêu của từng thành viên trong nhóm và chuẩn hóa tỷ lệ chiều cao cột cho biểu đồ so sánh thành viên.
 */
private fun buildMemberReportItems(detail: GroupDetailUiState): List<MemberReportItem> {
    // Lọc lấy các khoản chi còn hiệu lực (ACTIVE), bỏ qua khoản đã xóa hoặc hủy
    val activeExpenses = detail.expenses.filter { it.status == RecordStatus.ACTIVE }
    // Gom nhóm và cộng tổng số tiền đã chi trả theo từng mã thành viên
    val spendByMember = detail.members.associate { member ->
        // Lọc các khoản chi do thành viên này trả rồi tính tổng tiền
        member.userId to activeExpenses.filter { it.payerId == member.userId }.sumOf { it.amount }
    }
    // Tìm mức chi lớn nhất làm chuẩn tỷ lệ cột (mặc định 1L khi chưa có chi để tránh chia cho 0)
    val maxSpent = spendByMember.values.maxOrNull()?.takeIf { it > 0L } ?: 1L
    // Ánh xạ từng thành viên sang đối tượng cột dữ liệu trên biểu đồ báo cáo
    return detail.members.map { member ->
        // Lấy tổng số tiền đã chi của thành viên hiện tại (0L nếu chưa chi khoản nào)
        val spent = spendByMember[member.userId] ?: 0L
        // Tính tỷ lệ chi tiêu so với người chi nhiều nhất
        val ratio = spent.toFloat() / maxSpent.toFloat()
        // Chuẩn hóa chiều cao cột: giữ tối thiểu 8% khi bằng 0 và trong khoảng 18%..100% khi có chi để dễ quan sát
        val heightRatio = if (spent == 0L) 0.08f else ratio.coerceIn(0.18f, 1.0f)
        // Tách lấy tên gọi cuối cùng để hiển thị gọn bên dưới chân cột biểu đồ
        val shortName = member.displayName.trim().split(" ").lastOrNull() ?: member.displayName
        // Khởi tạo dữ liệu biểu đồ cột cho thành viên
        MemberReportItem(
            memberId = member.userId,
            memberName = member.displayName,
            shortName = shortName,
            amount = spent,
            amountFormatted = FintechAlgorithm.formatShortVnd(spent),
            heightRatio = heightRatio
        )
    }
}

/**
 * Tạo chuỗi ghi chú ngắn nêu tên thành viên chi tiêu nhiều nhất trong danh sách báo cáo thành viên.
 */
private fun buildHighestSpenderNote(memberItems: List<MemberReportItem>): String {
    // Tìm phần tử thành viên có tổng mức chi tiêu lớn nhất
    val top = memberItems.maxByOrNull { it.amount }
    // Nếu có thành viên chi lớn hơn 0 thì trả về ghi chú nổi bật, ngược lại báo chưa có khoản chi
    return if (top != null && top.amount > 0L) {
        "${top.memberName} chi nhiều nhất"
    } else {
        "Chưa có khoản chi"
    }
}

private fun buildDebtItems(detail: GroupDetailUiState): List<DebtItem> {
    val avatarColors = listOf(
        Color(0xFFC4E2D3),
        Color(0xFFEDE6FA),
        Color(0xFFDEE7A8),
        Color(0xFFF2D7C8)
    )
    return detail.simplifiedTransfers.mapIndexed { index, transfer ->
        val debtorName = detail.memberNamesById[transfer.fromUserId] ?: transfer.fromUserId
        val creditorName = detail.memberNamesById[transfer.toUserId] ?: transfer.toUserId
        DebtItem(
            id = "${transfer.fromUserId}->${transfer.toUserId}",
            debtorName = debtorName,
            debtorInitials = computeInitials(debtorName),
            debtorAvatarBg = avatarColors[index % avatarColors.size],
            creditorName = creditorName,
            creditorInitials = computeInitials(creditorName),
            creditorAvatarBg = avatarColors[(index + 1) % avatarColors.size],
            rawAmount = transfer.amount,
            amountFormatted = FintechAlgorithm.formatVnd(transfer.amount),
            statusText = "Cần thanh toán",
            isPaid = false
        )
    }
}

private fun buildGroupMembers(detail: GroupDetailUiState): List<GroupMember> {
    val avatarColors = listOf(
        Color(0xFFC4E2D3),
        Color(0xFFDEE7A8),
        Color(0xFFCBE3DC),
        Color(0xFFF2D7C8)
    )
    val balancesByUser = detail.balances.associateBy { it.userId }
    return detail.members.mapIndexed { index, member ->
        val net = balancesByUser[member.userId]?.netBalance ?: 0L
        val status = when {
            net > 0L -> MemberBalanceStatus.Positive("+${FintechAlgorithm.formatVnd(net)}")
            net < 0L -> MemberBalanceStatus.Negative(FintechAlgorithm.formatVnd(net))
            else -> MemberBalanceStatus.Balanced
        }
        GroupMember(
            id = member.userId,
            name = member.displayName,
            initials = member.initials.ifBlank { computeInitials(member.displayName) },
            phoneNumber = member.phone.ifBlank { "Thành viên Spendly" },
            isLeader = member.role == GroupRole.OWNER || member.role == GroupRole.ADMIN,
            avatarBgColor = avatarColors[index % avatarColors.size],
            balanceStatus = status
        )
    }
}

private fun formatCompactSignedVnd(amount: Long): String {
    return if (amount < 0L) "-${FintechAlgorithm.formatShortVnd(-amount)}" else FintechAlgorithm.formatShortVnd(amount)
}

private fun computeInitials(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "SP"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> {
            val first = parts[parts.size - 2].first()
            val second = parts.last().first()
            "$first$second".uppercase()
        }
    }
}

private fun currentMonthLabel(): String {
    val month = Calendar.getInstance().get(Calendar.MONTH) + 1
    return "Tháng $month"
}

private fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

private fun formatShortRelativeDate(millis: Long): String {
    if (millis <= 0L) return "Hôm nay"
    return when {
        isSameDay(millis, 0) -> "Hôm nay"
        isSameDay(millis, -1) -> "Hôm qua"
        else -> SimpleDateFormat("dd/MM", Locale.forLanguageTag("vi-VN")).format(Date(millis))
    }
}

private fun isSameDay(millis: Long, offsetDaysFromToday: Int): Boolean {
    val target = Calendar.getInstance().apply { timeInMillis = millis }
    val reference = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offsetDaysFromToday) }
    return target.get(Calendar.YEAR) == reference.get(Calendar.YEAR) &&
        target.get(Calendar.DAY_OF_YEAR) == reference.get(Calendar.DAY_OF_YEAR)
}

/**
 * Khai báo điểm đến Navigation với hiệu ứng lật trang 3D thuần GPU quanh gáy trái (mở vào và lật trả lại khi Back).
 */
private fun NavGraphBuilder.pageFlipComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    // Đăng ký điểm đến trong NavGraph với thời lượng fade phối hợp khớp nhịp hiệu ứng lật trang 3D
    composable(
        // Đường dẫn định danh của màn hình đích
        route = route,
        // Danh sách tham số tuyến đường (nếu có)
        arguments = arguments,
        // Hiện nhanh trong 80ms khi vào để hiển thị rõ ngay chuyển động lật trang 3D
        enterTransition = { fadeIn(animationSpec = tween(durationMillis = 80)) },
        // Mờ dần trong 360ms khi màn hình mới chồng lên phía trên
        exitTransition = { fadeOut(animationSpec = tween(durationMillis = 360)) },
        // Hiện nhanh trong 80ms khi màn hình bên trên quay lui (Back)
        popEnterTransition = { fadeIn(animationSpec = tween(durationMillis = 80)) },
        // Giữ màn hình tồn tại đủ 420ms khớp trọn thời lượng lật đóng trang khi nhấn Back
        popExitTransition = { fadeOut(animationSpec = tween(durationMillis = 420)) }
    ) { backStackEntry ->
        // Bọc toàn bộ giao diện điểm đến trong bề mặt lật trang 3D chạy thuần GPU
        PageFlipSurface {
            // Render nội dung Composable của màn hình với thông tin backStackEntry
            content(backStackEntry)
        }
    }
}

/**
 * Bọc nội dung màn hình với hiệu ứng lật trang 3D (xoay trục Y quanh gáy trái, phối cảnh 3D,
 * đổ bóng gáy sách và viền sáng mép giấy) đọc hoàn toàn trong pha Draw/Layer để không gây Recomposition.
 */
@Composable
private fun AnimatedContentScope.PageFlipSurface(
    content: @Composable () -> Unit
) {
    // Đường cong giảm tốc mượt (bật mở nhanh đầu nhịp và hạ phẳng êm ở cuối nhịp)
    val pageFlipEasing = remember { CubicBezierEasing(0.20f, 0.90f, 0.30f, 1.0f) }

    // Tiến độ lật trang: 1f = gập mở sang phải (84°), 0f = nằm phẳng trên màn hình
    // Gắn hoạt ảnh tiến độ vào transition của AnimatedContentScope để tự đảo chiều mượt khi vào/thoát
    val flipProgressState = transition.animateFloat(
        // Thời lượng 420ms kết hợp đường cong pageFlipEasing tạo cảm giác lật giấy tự nhiên
        transitionSpec = { tween(durationMillis = 420, easing = pageFlipEasing) },
        // Nhãn định danh hoạt ảnh phục vụ kiểm tra trong công cụ Animation Preview
        label = "spendly_3d_page_flip"
    ) { state ->
        // Ánh xạ trạng thái vào/hiển thị/thoát sang mốc tiến độ lật trang tương ứng
        when (state) {
            // Trước khi vào màn hình: trang khởi đầu ở góc mở nghiêng tối đa (1f)
            EnterExitState.PreEnter -> 1f
            // Khi đang hiển thị ổn định: trang nằm phẳng hoàn toàn trên màn hình (0f)
            EnterExitState.Visible -> 0f
            // Khi rời màn hình (Back): trang gập lật ngược trở về góc 1f
            EnterExitState.PostExit -> 1f
        }
    }

    // Khung toàn màn hình áp dụng biến đổi phối cảnh 3D trên GPU Layer và lớp bóng/ánh sáng giấy trên pha Draw
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                // Đọc giá trị tiến độ trực tiếp trên GPU Layer để tránh gây Recomposition mỗi khung hình
                val p = flipProgressState.value
                // Phối cảnh 3D chuẩn sách mở xoay quanh cạnh gáy trái (0f, 0.5f)
                // Đặt khoảng cách camera phối cảnh theo mật độ điểm ảnh để độ méo 3D cân đối và tự nhiên
                cameraDistance = 16f * density
                // Neo tâm xoay vào chính giữa mép trái (x = 0%, y = 50%) mô phỏng gáy sách cố định
                transformOrigin = TransformOrigin(0f, 0.5f)
                // Xoay bề mặt quanh trục tung Y từ 0° (phẳng) đến 84° (lật nghiêng mạnh)
                rotationY = p * 84f
                // Dịch nhẹ trang sang phải tối đa 8% chiều rộng màn hình để tăng cảm giác trượt mở trong không gian 3D
                translationX = p * size.width * 0.08f
                // Tính hệ số thu nhẹ tối đa 4% khi trang đang nghiêng để nhấn mạnh chiều sâu phối cảnh
                val s = 1f - p * 0.04f
                // Áp dụng hệ số co nhẹ theo trục ngang X
                scaleX = s
                // Áp dụng hệ số co nhẹ theo trục dọc Y giữ đúng tỷ lệ trang
                scaleY = s
                // Giữ độ rõ 100% khi p <= 0.78f rồi làm mờ mượt trong 22% cuối (0.78f..1f) khi trang xoay sát cạnh
                alpha = (1f - ((p - 0.78f).coerceAtLeast(0f) / 0.22f)).coerceIn(0f, 1f)
            }
            .drawWithContent {
                // Vẽ toàn bộ nội dung giao diện màn hình trước khi phủ các lớp đổ bóng và phản sáng giấy
                drawContent()
                // Đọc tiến độ lật trực tiếp trong pha Draw để điều chỉnh độ đậm bóng tức thời theo góc xoay
                val p = flipProgressState.value
                // Chỉ vẽ bóng gáy và viền sáng khi trang đang nghiêng (p > 0.01f) nhằm tiết kiệm GPU lúc đứng yên
                if (p > 0.01f) {
                    // Đổ bóng gáy sách phía bên trái khi trang đang nghiêng lật vào
                    // Vẽ dải gradient tối từ mép trái (0f) lan tới 36% chiều rộng mô phỏng bóng sâu ở khe gáy sách
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                // Độ đậm bóng tối đa 32% ngay sát mép gáy bên trái
                                Color(0xFF140D26).copy(alpha = 0.32f * p),
                                // Vùng chuyển tiếp bóng dịu dần xuống 9% ở giữa dải bóng
                                Color(0xFF140D26).copy(alpha = 0.09f * p),
                                // Tan hoàn toàn vào trong suốt để không tạo vệt ranh giới cứng
                                Color.Transparent
                            ),
                            startX = 0f,
                            endX = size.width * 0.36f
                        )
                    )
                    // Ánh sáng phản chiếu nhẹ dọc mép trang đang lật tạo cảm giác độ dày giấy
                    // Phủ dải sáng trắng dịu từ 84% đến 100% chiều rộng mô phỏng ánh sáng hắt dọc mép phải mặt trang
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                // Bắt đầu trong suốt từ mốc 84% chiều rộng
                                Color.Transparent,
                                // Sáng nhẹ tối đa 16% độ mờ khi tiến sát mép phải của tờ giấy
                                Color.White.copy(alpha = 0.16f * p)
                            ),
                            startX = size.width * 0.84f,
                            endX = size.width
                        )
                    )
                    // Vẽ viền sáng sắc nét rộng 1.5dp dọc sát cạnh phải (alpha tối đa 45%) tạo hiệu ứng cạnh cắt dày của giấy
                    drawRect(
                        color = Color.White.copy(alpha = 0.45f * p),
                        topLeft = Offset(size.width - 1.5.dp.toPx(), 0f),
                        size = Size(1.5.dp.toPx(), size.height)
                    )
                }
            }
    ) {
        // Hiển thị nội dung thực tế của màn hình bên trong bề mặt lật 3D
        content()
    }
}
