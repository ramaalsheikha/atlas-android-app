package com.atlas.app.di

import com.atlas.app.data.repository.AdminRepositoryImpl
import com.atlas.app.data.repository.AnalyticsRepositoryImpl
import com.atlas.app.data.repository.ApplicationRepositoryImpl
import com.atlas.app.data.repository.AssessmentRepositoryImpl
import com.atlas.app.data.repository.AuthRepositoryImpl
import com.atlas.app.data.repository.BankRepositoryImpl
import com.atlas.app.data.repository.CompanyRepositoryImpl
import com.atlas.app.data.repository.DealRepositoryImpl
import com.atlas.app.data.repository.ExtractionRepositoryImpl
import com.atlas.app.data.repository.FundingRepositoryImpl
import com.atlas.app.data.repository.GovRepositoryImpl
import com.atlas.app.data.repository.ReviewRepositoryImpl
import com.atlas.app.domain.repository.AdminRepository
import com.atlas.app.domain.repository.AnalyticsRepository
import com.atlas.app.domain.repository.ApplicationRepository
import com.atlas.app.domain.repository.AssessmentRepository
import com.atlas.app.domain.repository.AuthRepository
import com.atlas.app.domain.repository.BankRepository
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.domain.repository.DealRepository
import com.atlas.app.domain.repository.ExtractionRepository
import com.atlas.app.domain.repository.FundingRepository
import com.atlas.app.domain.repository.GovRepository
import com.atlas.app.domain.repository.ReviewRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCompanyRepository(impl: CompanyRepositoryImpl): CompanyRepository

    @Binds
    @Singleton
    abstract fun bindFundingRepository(impl: FundingRepositoryImpl): FundingRepository

    @Binds
    @Singleton
    abstract fun bindApplicationRepository(impl: ApplicationRepositoryImpl): ApplicationRepository

    @Binds
    @Singleton
    abstract fun bindAssessmentRepository(impl: AssessmentRepositoryImpl): AssessmentRepository

    @Binds
    @Singleton
    abstract fun bindExtractionRepository(impl: ExtractionRepositoryImpl): ExtractionRepository

    @Binds
    @Singleton
    abstract fun bindDealRepository(impl: DealRepositoryImpl): DealRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(impl: AnalyticsRepositoryImpl): AnalyticsRepository

    @Binds
    @Singleton
    abstract fun bindReviewRepository(impl: ReviewRepositoryImpl): ReviewRepository

    @Binds
    @Singleton
    abstract fun bindBankRepository(impl: BankRepositoryImpl): BankRepository

    @Binds
    @Singleton
    abstract fun bindGovRepository(impl: GovRepositoryImpl): GovRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository
}
