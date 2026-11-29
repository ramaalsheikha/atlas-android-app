package com.atlas.app.presentation.navigation

import android.net.Uri

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val ACCOUNT_TYPE = "account-type"
    const val ORG_SIGNUP = "signup/org/{orgType}"
    const val HOME = "home"
    const val MARKETPLACE = "marketplace"
    const val APPLICATIONS = "applications"
    const val PROFILE = "profile"
    const val OPPORTUNITY = "opportunity/{opportunityId}"
    const val CONFIRMATION = "confirmation/{applicationId}?title={title}"
    const val READINESS = "readiness"
    const val KYB = "kyb"
    const val FINANCIAL_IDENTITY = "financial-identity"
    const val ESG = "esg"
    const val CARBON = "carbon"
    const val NOTIFICATIONS = "notifications"
    const val ADVISOR = "advisor"
    const val DEAL_ROOM = "deal-room/{applicationId}"

    const val ADMIN_HOME = "admin/home"
    const val ADMIN_USERS = "admin/users"
    const val ADMIN_VERIFICATION = "admin/verification"
    const val ADMIN_SYSTEM = "admin/system"

    const val COMPANIES = "companies"
    const val COMPANY_DETAIL = "companies/{companyId}"

    const val REVIEW_LIST = "review"
    const val REVIEW_DETAIL = "review/{applicationId}"
    const val CREDIT_MEMO = "credit-memo/{applicationId}"

    const val BANK_HOME = "bank/home"
    const val BANK_PORTFOLIO = "bank/portfolio"
    const val BANK_DISCOVERY = "bank/discovery"

    const val GOV_HOME = "gov/home"
    const val GOV_IMPACT = "gov/impact"

    const val PROGRAMS = "programs"
    const val PROGRAM_BUILDER = "programs/new"
    const val PROGRAM_DETAIL = "programs/detail/{programId}"

    fun orgSignup(type: String): String = "signup/org/$type"

    fun opportunity(id: String): String = "opportunity/${Uri.encode(id)}"

    fun dealRoom(applicationId: String): String = "deal-room/${Uri.encode(applicationId)}"

    fun confirmation(applicationId: String, title: String): String =
        "confirmation/${Uri.encode(applicationId)}?title=${Uri.encode(title)}"

    fun companyDetail(id: Int): String = "companies/$id"

    fun reviewDetail(applicationId: Int): String = "review/$applicationId"

    fun creditMemo(applicationId: Int): String = "credit-memo/$applicationId"

    fun programDetail(id: Int): String = "programs/detail/$id"
}
