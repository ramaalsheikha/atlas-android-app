package com.atlas.app.data.remote

import com.atlas.app.data.remote.dto.AdminUserDto
import com.atlas.app.data.remote.dto.AppConfigDto
import com.atlas.app.data.remote.dto.ApplicationDto
import com.atlas.app.data.remote.dto.ApplicationStatusUpdateDto
import com.atlas.app.data.remote.dto.AuditEntryDto
import com.atlas.app.data.remote.dto.AuthResponseDto
import com.atlas.app.data.remote.dto.BankDashboardDto
import com.atlas.app.data.remote.dto.BankPortfolioDto
import com.atlas.app.data.remote.dto.CarbonRecordDto
import com.atlas.app.data.remote.dto.CompanyDto
import com.atlas.app.data.remote.dto.CompanySummaryDto
import com.atlas.app.data.remote.dto.CreateApplicationDto
import com.atlas.app.data.remote.dto.CreateCarbonRecordDto
import com.atlas.app.data.remote.dto.CreateEsgAssessmentDto
import com.atlas.app.data.remote.dto.CreditMemoDto
import com.atlas.app.data.remote.dto.DealRoomDto
import com.atlas.app.data.remote.dto.DocumentDto
import com.atlas.app.data.remote.dto.EsgAssessmentDto
import com.atlas.app.data.remote.dto.ExtractionDto
import com.atlas.app.data.remote.dto.FinancialDataStatusDto
import com.atlas.app.data.remote.dto.FinancialIdentityDto
import com.atlas.app.data.remote.dto.FundingProgramDto
import com.atlas.app.data.remote.dto.FundingTrendPointDto
import com.atlas.app.data.remote.dto.GenerateFinancialIdentityDto
import com.atlas.app.data.remote.dto.GovDashboardDto
import com.atlas.app.data.remote.dto.GovImpactDto
import com.atlas.app.data.remote.dto.LoginRequestDto
import com.atlas.app.data.remote.dto.MarkNotificationReadDto
import com.atlas.app.data.remote.dto.MatchedOpportunityDto
import com.atlas.app.data.remote.dto.NotificationDto
import com.atlas.app.data.remote.dto.OpportunityDetailDto
import com.atlas.app.data.remote.dto.OpportunityDto
import com.atlas.app.data.remote.dto.PagedResultDto
import com.atlas.app.data.remote.dto.PlatformOverviewDto
import com.atlas.app.data.remote.dto.ProviderApplicationDto
import com.atlas.app.data.remote.dto.RefreshRequestDto
import com.atlas.app.data.remote.dto.RegisterFundingInstitutionDto
import com.atlas.app.data.remote.dto.RegistrationResponseDto
import com.atlas.app.data.remote.dto.ScoreBucketDto
import com.atlas.app.data.remote.dto.SmeDiscoveryItemDto
import com.atlas.app.data.remote.dto.StartExtractionDto
import com.atlas.app.data.remote.dto.SystemStatusDto
import com.atlas.app.data.remote.dto.UpdateAccountStatusDto
import com.atlas.app.data.remote.dto.UpdateProgramStatusDto
import com.atlas.app.data.remote.dto.VerificationDecisionDto
import com.atlas.app.data.remote.dto.VerificationQueueItemDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

interface AtlasApi {

    @POST("api/Auth/login")
    suspend fun login(@Body body: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/Auth/refresh")
    fun refresh(@Body body: RefreshRequestDto): Call<AuthResponseDto>

    @Multipart
    @POST("api/Auth/register/sme")
    suspend fun registerSme(
        @Part("CompanyLegalName") companyLegalName: RequestBody,
        @Part("CommercialRegistrationNumber") commercialRegistrationNumber: RequestBody,
        @Part("BusinessEmail") businessEmail: RequestBody,
        @Part("CompanyPhoneNumber") companyPhoneNumber: RequestBody,
        @Part("CompanyAddress") companyAddress: RequestBody,
        @Part("Governorate") governorate: RequestBody,
        @Part("BusinessSector") businessSector: RequestBody,
        @Part("OwnerFullName") ownerFullName: RequestBody,
        @Part("OwnerNationalId") ownerNationalId: RequestBody,
        @Part("OwnerPhoneNumber") ownerPhoneNumber: RequestBody,
        @Part("OwnerEmail") ownerEmail: RequestBody,
        @Part("Password") password: RequestBody,
        @Part("ConfirmPassword") confirmPassword: RequestBody,
        @Part("TermsAccepted") termsAccepted: RequestBody,
        @Part personalIdDocument: MultipartBody.Part,
        @Part authorizationLetterDocument: MultipartBody.Part?
    ): Response<RegistrationResponseDto>

    @Multipart
    @POST("api/Auth/register/bank")
    suspend fun registerBank(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part commercialRegisterDocument: MultipartBody.Part?
    ): Response<RegistrationResponseDto>

    @Multipart
    @POST("api/Auth/register/government")
    suspend fun registerGovernment(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part commercialRegisterDocument: MultipartBody.Part?,
        @Part employeeIdDocument: MultipartBody.Part?,
        @Part assignmentLetterDocument: MultipartBody.Part?
    ): Response<RegistrationResponseDto>

    @POST("api/Auth/register/funding-institution")
    suspend fun registerFundingInstitution(
        @Body body: RegisterFundingInstitutionDto
    ): Response<RegistrationResponseDto>

    @GET("api/companies/me")
    suspend fun myCompany(): Response<CompanyDto>

    @GET("api/companies/{id}/summary")
    suspend fun companySummary(@Path("id") id: Int): Response<CompanySummaryDto>

    @GET("api/funding/opportunities")
    suspend fun opportunities(): Response<List<OpportunityDto>>

    @GET("api/funding/matched-opportunities")
    suspend fun matchedOpportunities(): Response<List<MatchedOpportunityDto>>

    @GET("api/funding/opportunities/{id}")
    suspend fun opportunity(@Path("id") id: String): Response<OpportunityDetailDto>

    @GET("api/applications")
    suspend fun applications(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): Response<PagedResultDto<ApplicationDto>>

    @POST("api/applications")
    suspend fun createApplication(@Body body: CreateApplicationDto): Response<ApplicationDto>

    @GET("api/deals/{applicationId}")
    suspend fun dealRoom(@Path("applicationId") applicationId: String): Response<DealRoomDto>

    @POST("api/deals/{applicationId}/sign")
    suspend fun signDeal(@Path("applicationId") applicationId: String): Response<DealRoomDto>

    @GET("api/documents")
    suspend fun documents(
        @Query("companyId") companyId: Int,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): Response<PagedResultDto<DocumentDto>>

    @Multipart
    @POST("api/documents")
    suspend fun uploadDocument(
        @Part("Name") name: RequestBody,
        @Part("Type") type: RequestBody,
        @Part file: MultipartBody.Part
    ): Response<DocumentDto>

    @GET("api/config")
    suspend fun appConfig(): Response<AppConfigDto>

    @POST("api/documents/{id}/extract")
    suspend fun startExtraction(
        @Path("id") documentId: Int,
        @Body body: StartExtractionDto
    ): Response<ExtractionDto>

    @GET("api/documents/{id}/extraction")
    suspend fun extraction(@Path("id") documentId: Int): Response<ExtractionDto>

    @POST("api/documents/{id}/extraction/confirm")
    suspend fun confirmExtraction(
        @Path("id") documentId: Int,
        @Body body: RequestBody
    ): Response<ExtractionDto>

    @GET("api/notifications")
    suspend fun notifications(): Response<List<NotificationDto>>

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(
        @Path("id") id: Int,
        @Body body: MarkNotificationReadDto
    ): Response<NotificationDto>

    @GET("api/companies/{id}/financial-identity")
    suspend fun financialIdentity(@Path("id") companyId: Int): Response<FinancialIdentityDto>

    @POST("api/companies/{id}/financial-identity")
    suspend fun generateFinancialIdentity(
        @Path("id") companyId: Int,
        @Body body: GenerateFinancialIdentityDto
    ): Response<FinancialIdentityDto>

    @GET("api/companies/{id}/financial-data-status")
    suspend fun financialDataStatus(@Path("id") companyId: Int): Response<FinancialDataStatusDto>

    @POST("api/companies/{id}/financial-identity/from-documents")
    suspend fun generateFinancialIdentityFromDocuments(
        @Path("id") companyId: Int
    ): Response<FinancialIdentityDto>

    @GET("api/companies/{id}/esg")
    suspend fun esgAssessment(@Path("id") companyId: Int): Response<EsgAssessmentDto>

    @POST("api/companies/{id}/esg")
    suspend fun createEsgAssessment(
        @Path("id") companyId: Int,
        @Body body: CreateEsgAssessmentDto
    ): Response<EsgAssessmentDto>

    @GET("api/companies/{id}/carbon")
    suspend fun carbonRecord(@Path("id") companyId: Int): Response<CarbonRecordDto>

    @POST("api/companies/{id}/carbon")
    suspend fun createCarbonRecord(
        @Path("id") companyId: Int,
        @Body body: CreateCarbonRecordDto
    ): Response<CarbonRecordDto>

    @GET("api/companies")
    suspend fun companies(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): Response<PagedResultDto<CompanyDto>>

    @GET("api/companies/{id}")
    suspend fun company(@Path("id") id: Int): Response<CompanyDto>

    @GET("api/analytics/platform-overview")
    suspend fun platformOverview(): Response<PlatformOverviewDto>

    @GET("api/analytics/funding-trends")
    suspend fun fundingTrends(): Response<List<FundingTrendPointDto>>

    @GET("api/analytics/score-distribution")
    suspend fun scoreDistribution(): Response<List<ScoreBucketDto>>

    @GET("api/applications")
    suspend fun providerApplications(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): Response<PagedResultDto<ProviderApplicationDto>>

    @GET("api/applications/{id}")
    suspend fun application(@Path("id") id: Int): Response<ProviderApplicationDto>

    @PATCH("api/applications/{id}")
    suspend fun updateApplication(
        @Path("id") id: Int,
        @Body body: ApplicationStatusUpdateDto
    ): Response<ProviderApplicationDto>

    @GET("api/bank/dashboard")
    suspend fun bankDashboard(): Response<BankDashboardDto>

    @GET("api/bank/portfolio")
    suspend fun bankPortfolio(): Response<BankPortfolioDto>

    @GET("api/bank/sme-discovery")
    suspend fun smeDiscovery(
        @Query("search") search: String? = null,
        @Query("minScore") minScore: Int? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): Response<PagedResultDto<SmeDiscoveryItemDto>>

    @GET("api/bank/credit-memo/{applicationId}")
    suspend fun creditMemo(@Path("applicationId") applicationId: Int): Response<CreditMemoDto>

    @GET("api/gov/dashboard")
    suspend fun govDashboard(): Response<GovDashboardDto>

    @GET("api/gov/impact")
    suspend fun govImpact(): Response<GovImpactDto>

    @GET("api/gov/programs")
    suspend fun programs(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): Response<PagedResultDto<FundingProgramDto>>

    @GET("api/gov/programs/{id}")
    suspend fun program(@Path("id") id: Int): Response<FundingProgramDto>

    @Multipart
    @POST("api/gov/programs")
    suspend fun createProgram(@PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>): Response<FundingProgramDto>

    @PATCH("api/gov/programs/{id}")
    suspend fun updateProgramStatus(
        @Path("id") id: Int,
        @Body body: UpdateProgramStatusDto
    ): Response<FundingProgramDto>

    @GET("api/admin/users")
    suspend fun adminUsers(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): Response<PagedResultDto<AdminUserDto>>

    @PATCH("api/admin/users/{id}/status")
    suspend fun updateUserStatus(
        @Path("id") id: Int,
        @Body body: UpdateAccountStatusDto
    ): Response<AdminUserDto>

    @GET("api/admin/audit")
    suspend fun adminAudit(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): Response<PagedResultDto<AuditEntryDto>>

    @GET("api/admin/verification-queue")
    suspend fun verificationQueue(): Response<List<VerificationQueueItemDto>>

    @PATCH("api/admin/verification/{accountId}")
    suspend fun decideVerification(
        @Path("accountId") accountId: Int,
        @Body body: VerificationDecisionDto
    ): Response<AdminUserDto>

    @GET("api/admin/system")
    suspend fun systemStatus(): Response<SystemStatusDto>
}
