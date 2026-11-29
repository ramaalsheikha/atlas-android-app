package com.atlas.app.presentation.navigation

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.atlas.app.R
import com.atlas.app.domain.model.InsightAction
import com.atlas.app.domain.model.ReadinessAction
import com.atlas.app.domain.model.UserRole
import com.atlas.app.presentation.admin.AdminDashboardScreen
import com.atlas.app.presentation.admin.AdminSystemScreen
import com.atlas.app.presentation.admin.AdminUsersScreen
import com.atlas.app.presentation.admin.AdminVerificationScreen
import com.atlas.app.presentation.advisor.AdvisorScreen
import com.atlas.app.presentation.applications.ApplicationsScreen
import com.atlas.app.presentation.auth.AccountTypeScreen
import com.atlas.app.presentation.auth.LoginScreen
import com.atlas.app.presentation.auth.OrgSignupScreen
import com.atlas.app.presentation.auth.SignupScreen
import com.atlas.app.presentation.bank.BankDashboardScreen
import com.atlas.app.presentation.bank.BankPortfolioScreen
import com.atlas.app.presentation.bank.CreditMemoScreen
import com.atlas.app.presentation.bank.ReviewDetailScreen
import com.atlas.app.presentation.bank.ReviewListScreen
import com.atlas.app.presentation.bank.SmeDiscoveryScreen
import com.atlas.app.presentation.carbon.CarbonScreen
import com.atlas.app.presentation.companies.CompaniesScreen
import com.atlas.app.presentation.companies.CompanyDetailScreen
import com.atlas.app.presentation.dashboard.DashboardScreen
import com.atlas.app.presentation.dealroom.DealRoomScreen
import com.atlas.app.presentation.esg.EsgScreen
import com.atlas.app.presentation.financial.FinancialIdentityScreen
import com.atlas.app.presentation.gov.GovDashboardScreen
import com.atlas.app.presentation.gov.GovImpactScreen
import com.atlas.app.presentation.gov.ProgramBuilderScreen
import com.atlas.app.presentation.gov.ProgramDetailScreen
import com.atlas.app.presentation.gov.ProgramsScreen
import com.atlas.app.presentation.kyb.KybScreen
import com.atlas.app.presentation.marketplace.MarketplaceScreen
import com.atlas.app.presentation.notifications.NotificationsScreen
import com.atlas.app.presentation.opportunity.ConfirmationScreen
import com.atlas.app.presentation.opportunity.OpportunityDetailScreen
import com.atlas.app.presentation.portal.PortalLink
import com.atlas.app.presentation.portal.PortalProfileScreen
import com.atlas.app.presentation.profile.ProfileScreen
import com.atlas.app.presentation.readiness.ReadinessScreen
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft

private data class BottomDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

private val smeDestinations = listOf(
    BottomDestination(Routes.HOME, R.string.common_tab_home, Icons.Outlined.Home),
    BottomDestination(Routes.MARKETPLACE, R.string.common_tab_marketplace, Icons.Outlined.Search),
    BottomDestination(Routes.APPLICATIONS, R.string.common_tab_applications, Icons.AutoMirrored.Outlined.List),
    BottomDestination(Routes.PROFILE, R.string.common_tab_profile, Icons.Outlined.Person)
)

private val adminDestinations = listOf(
    BottomDestination(Routes.ADMIN_HOME, R.string.common_tab_dashboard, Icons.Outlined.Home),
    BottomDestination(Routes.COMPANIES, R.string.common_tab_companies, Icons.Outlined.Place),
    BottomDestination(Routes.REVIEW_LIST, R.string.common_tab_applications, Icons.AutoMirrored.Outlined.List),
    BottomDestination(Routes.ADMIN_VERIFICATION, R.string.common_tab_verification, Icons.Outlined.CheckCircle),
    BottomDestination(Routes.PROFILE, R.string.common_tab_profile, Icons.Outlined.Person)
)

private val bankDestinations = listOf(
    BottomDestination(Routes.BANK_HOME, R.string.common_tab_dashboard, Icons.Outlined.Home),
    BottomDestination(Routes.MARKETPLACE, R.string.common_tab_marketplace, Icons.Outlined.Search),
    BottomDestination(Routes.PROGRAMS, R.string.common_tab_programmes, Icons.Outlined.AccountBox),
    BottomDestination(Routes.REVIEW_LIST, R.string.common_tab_applications, Icons.AutoMirrored.Outlined.List),
    BottomDestination(Routes.PROFILE, R.string.common_tab_profile, Icons.Outlined.Person)
)

private val govDestinations = listOf(
    BottomDestination(Routes.GOV_HOME, R.string.common_tab_dashboard, Icons.Outlined.Home),
    BottomDestination(Routes.GOV_IMPACT, R.string.common_tab_impact, Icons.Outlined.Star),
    BottomDestination(Routes.PROGRAMS, R.string.common_tab_programmes, Icons.Outlined.AccountBox),
    BottomDestination(Routes.REVIEW_LIST, R.string.common_tab_applications, Icons.AutoMirrored.Outlined.List),
    BottomDestination(Routes.PROFILE, R.string.common_tab_profile, Icons.Outlined.Person)
)

private fun destinationsFor(role: UserRole): List<BottomDestination> = when (role) {
    UserRole.ADMIN -> adminDestinations
    UserRole.BANK -> bankDestinations
    UserRole.GOV -> govDestinations
    UserRole.SME -> smeDestinations
}

private fun homeFor(role: UserRole): String = when (role) {
    UserRole.ADMIN -> Routes.ADMIN_HOME
    UserRole.BANK -> Routes.BANK_HOME
    UserRole.GOV -> Routes.GOV_HOME
    UserRole.SME -> Routes.HOME
}

@Composable
fun AtlasNavRoot(
    startLoggedIn: Boolean,
    role: UserRole = UserRole.SME,
    providerLabel: String = "Company"
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val destinations = destinationsFor(role)
    val showBottomBar = destinations.any { it.route == currentRoute }
    val portalLabel = when (role) {
        UserRole.ADMIN -> stringResource(R.string.portal_admin)
        UserRole.BANK -> stringResource(R.string.portal_bank)
        UserRole.GOV -> providerLabel
        UserRole.SME -> stringResource(R.string.common_sme_portal)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                AtlasBottomBar(
                    navController = navController,
                    currentRoute = currentRoute,
                    destinations = destinations
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (startLoggedIn) homeFor(role) else Routes.LOGIN,
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoggedIn = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onSignup = { navController.navigate(Routes.ACCOUNT_TYPE) }
                )
            }
            composable(Routes.ACCOUNT_TYPE) {
                AccountTypeScreen(
                    onCompany = { navController.navigate(Routes.SIGNUP) },
                    onGovernment = { navController.navigate(Routes.orgSignup("government")) },
                    onFundingInstitution = { navController.navigate(Routes.orgSignup("funding")) },
                    onBank = { navController.navigate(Routes.orgSignup("bank")) },
                    onSignIn = { navController.popBackStack(Routes.LOGIN, inclusive = false) }
                )
            }
            composable(
                route = Routes.ORG_SIGNUP,
                arguments = listOf(navArgument("orgType") { type = NavType.StringType })
            ) {
                OrgSignupScreen(
                    onRegistered = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onSignIn = { navController.popBackStack(Routes.LOGIN, inclusive = false) }
                )
            }
            composable(Routes.SIGNUP) {
                SignupScreen(
                    onRegistered = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onSignIn = { navController.popBackStack(Routes.LOGIN, inclusive = false) }
                )
            }
            composable(Routes.HOME) {
                DashboardScreen(
                    onRequestFunding = { navController.navigateToTab(Routes.MARKETPLACE) },
                    onBuildFinancialId = { navController.navigate(Routes.FINANCIAL_IDENTITY) },
                    onReadiness = { navController.navigate(Routes.READINESS) },
                    onKyb = { navController.navigate(Routes.KYB) },
                    onAdvisor = { navController.navigate(Routes.ADVISOR) },
                    onEsg = { navController.navigate(Routes.ESG) },
                    onCarbon = { navController.navigate(Routes.CARBON) },
                    onNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
                )
            }
            composable(Routes.READINESS) {
                ReadinessScreen(
                    onBack = { navController.popBackStack() },
                    onAction = { action ->
                        when (action) {
                            ReadinessAction.FINANCIAL_IDENTITY -> navController.navigate(Routes.FINANCIAL_IDENTITY)
                            ReadinessAction.DOCUMENTS -> navController.navigate(Routes.KYB)
                            ReadinessAction.PROFILE -> navController.navigateToTab(Routes.PROFILE)
                            ReadinessAction.ESG -> navController.navigate(Routes.ESG)
                        }
                    }
                )
            }
            composable(Routes.KYB) {
                KybScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.FINANCIAL_IDENTITY) {
                FinancialIdentityScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ESG) {
                EsgScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.CARBON) {
                CarbonScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ADVISOR) {
                AdvisorScreen(
                    onBack = { navController.popBackStack() },
                    onAction = { action ->
                        when (action) {
                            InsightAction.ESG -> navController.navigate(Routes.ESG)
                            InsightAction.DOCUMENTS -> navController.navigate(Routes.KYB)
                            InsightAction.FINANCIAL_IDENTITY -> navController.navigate(Routes.FINANCIAL_IDENTITY)
                            InsightAction.MARKETPLACE -> navController.navigateToTab(Routes.MARKETPLACE)
                            InsightAction.READINESS -> navController.navigate(Routes.READINESS)
                        }
                    }
                )
            }
            composable(Routes.MARKETPLACE) {
                MarketplaceScreen(
                    onOpportunityClick = { navController.navigate(Routes.opportunity(it)) },
                    smeView = role == UserRole.SME
                )
            }
            composable(
                route = Routes.OPPORTUNITY,
                arguments = listOf(navArgument("opportunityId") { type = NavType.StringType })
            ) {
                OpportunityDetailScreen(
                    onBack = { navController.popBackStack() },
                    onApplied = { applicationId, title ->
                        navController.navigate(Routes.confirmation(applicationId, title)) {
                            popUpTo(Routes.MARKETPLACE)
                        }
                    }
                )
            }
            composable(
                route = Routes.CONFIRMATION,
                arguments = listOf(
                    navArgument("applicationId") { type = NavType.StringType },
                    navArgument("title") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                ConfirmationScreen(
                    applicationId = entry.arguments?.getString("applicationId").orEmpty(),
                    opportunityTitle = entry.arguments?.getString("title").orEmpty(),
                    onViewApplications = { navController.navigateToTab(Routes.APPLICATIONS) },
                    onBackToMarketplace = { navController.navigateToTab(Routes.MARKETPLACE) }
                )
            }
            composable(Routes.APPLICATIONS) {
                ApplicationsScreen(
                    onBrowseMarketplace = { navController.navigateToTab(Routes.MARKETPLACE) },
                    onOpenDealRoom = { navController.navigate(Routes.dealRoom(it)) }
                )
            }
            composable(
                route = Routes.DEAL_ROOM,
                arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
            ) {
                DealRoomScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.PROFILE) {
                if (role == UserRole.SME) {
                    ProfileScreen(
                        onSignedOut = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onFinancialIdentity = { navController.navigate(Routes.FINANCIAL_IDENTITY) }
                    )
                } else {
                    PortalProfileScreen(
                        portalLabel = portalLabel,
                        links = portalLinks(role, navController),
                        onSignedOut = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(Routes.ADMIN_HOME) {
                AdminDashboardScreen(
                    onCompanies = { navController.navigateToTab(Routes.COMPANIES) },
                    onApplications = { navController.navigateToTab(Routes.REVIEW_LIST) },
                    onUsers = { navController.navigate(Routes.ADMIN_USERS) },
                    onVerification = { navController.navigateToTab(Routes.ADMIN_VERIFICATION) },
                    onSystem = { navController.navigate(Routes.ADMIN_SYSTEM) },
                    onMarketplace = { navController.navigate(Routes.MARKETPLACE) }
                )
            }
            composable(Routes.ADMIN_USERS) {
                AdminUsersScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ADMIN_VERIFICATION) {
                AdminVerificationScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ADMIN_SYSTEM) {
                AdminSystemScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.COMPANIES) {
                CompaniesScreen(
                    portalLabel = portalLabel,
                    onCompanyClick = { navController.navigate(Routes.companyDetail(it)) }
                )
            }
            composable(
                route = Routes.COMPANY_DETAIL,
                arguments = listOf(navArgument("companyId") { type = NavType.StringType })
            ) {
                CompanyDetailScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.REVIEW_LIST) {
                ReviewListScreen(
                    portalLabel = portalLabel,
                    onApplicationClick = { navController.navigate(Routes.reviewDetail(it)) }
                )
            }
            composable(
                route = Routes.REVIEW_DETAIL,
                arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
            ) {
                ReviewDetailScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() },
                    onCreditMemo = { navController.navigate(Routes.creditMemo(it)) },
                    onDealRoom = { navController.navigate(Routes.dealRoom(it.toString())) }
                )
            }
            composable(
                route = Routes.CREDIT_MEMO,
                arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
            ) {
                CreditMemoScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.BANK_HOME) {
                BankDashboardScreen(
                    portalLabel = portalLabel,
                    onApplications = { navController.navigateToTab(Routes.REVIEW_LIST) },
                    onPortfolio = { navController.navigate(Routes.BANK_PORTFOLIO) },
                    onDiscovery = { navController.navigate(Routes.BANK_DISCOVERY) },
                    onPrograms = { navController.navigateToTab(Routes.PROGRAMS) }
                )
            }
            composable(Routes.BANK_PORTFOLIO) {
                BankPortfolioScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() },
                    onCompanyClick = { navController.navigate(Routes.companyDetail(it)) }
                )
            }
            composable(Routes.BANK_DISCOVERY) {
                SmeDiscoveryScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() },
                    onCompanyClick = { navController.navigate(Routes.companyDetail(it)) }
                )
            }

            composable(Routes.GOV_HOME) {
                GovDashboardScreen(
                    portalLabel = portalLabel,
                    onPrograms = { navController.navigateToTab(Routes.PROGRAMS) },
                    onApplications = { navController.navigateToTab(Routes.REVIEW_LIST) },
                    onImpact = { navController.navigateToTab(Routes.GOV_IMPACT) },
                    onProgramClick = { navController.navigate(Routes.programDetail(it)) }
                )
            }
            composable(Routes.GOV_IMPACT) {
                GovImpactScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROGRAMS) {
                ProgramsScreen(
                    portalLabel = portalLabel,
                    onNewProgram = { navController.navigate(Routes.PROGRAM_BUILDER) },
                    onProgramClick = { navController.navigate(Routes.programDetail(it)) }
                )
            }
            composable(Routes.PROGRAM_BUILDER) {
                ProgramBuilderScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() },
                    onCreated = { navController.popBackStack() }
                )
            }
            composable(
                route = Routes.PROGRAM_DETAIL,
                arguments = listOf(navArgument("programId") { type = NavType.StringType })
            ) {
                ProgramDetailScreen(
                    portalLabel = portalLabel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun portalLinks(
    role: UserRole,
    navController: NavHostController
): List<PortalLink> = when (role) {
    UserRole.ADMIN -> listOf(
        PortalLink("User management", "Accounts, statuses and audit log") {
            navController.navigate(Routes.ADMIN_USERS)
        },
        PortalLink("System monitor", "Database health and record counts") {
            navController.navigate(Routes.ADMIN_SYSTEM)
        },
        PortalLink("Funding marketplace", "Every published opportunity") {
            navController.navigate(Routes.MARKETPLACE)
        }
    )
    UserRole.BANK -> listOf(
        PortalLink("Portfolio", "Approved SMEs and exposure") {
            navController.navigate(Routes.BANK_PORTFOLIO)
        },
        PortalLink("SME discovery", "Companies matched to your programmes") {
            navController.navigate(Routes.BANK_DISCOVERY)
        },
        PortalLink("Companies", "Every SME registered on Atlas") {
            navController.navigate(Routes.COMPANIES)
        }
    )
    UserRole.GOV -> listOf(
        PortalLink("Impact dashboard", "Jobs, reach and ESG outcomes") {
            navController.navigate(Routes.GOV_IMPACT)
        },
        PortalLink("Funding marketplace", "Every published opportunity") {
            navController.navigate(Routes.MARKETPLACE)
        }
    )
    UserRole.SME -> emptyList()
}

@Composable
private fun AtlasBottomBar(
    navController: NavHostController,
    currentRoute: String?,
    destinations: List<BottomDestination>
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        destinations.forEach { destination ->
            val label = stringResource(destination.labelRes)
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { navController.navigateToTab(destination.route) },
                icon = { Icon(imageVector = destination.icon, contentDescription = label) },
                label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Gold,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = GoldSoft,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
