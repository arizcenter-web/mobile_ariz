package com.inmobiliaria.app_ariz.feature.payments.di

import com.inmobiliaria.app_ariz.feature.payments.data.remote.api.MembershipsApi
import com.inmobiliaria.app_ariz.feature.payments.data.remote.api.PaymentsApi
import com.inmobiliaria.app_ariz.feature.payments.data.repository.MembershipsRepositoryImpl
import com.inmobiliaria.app_ariz.feature.payments.data.repository.PaymentsRepositoryImpl
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.MembershipsRepository
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.PaymentsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PaymentsModule {

    @Binds
    abstract fun bindPaymentsRepository(impl: PaymentsRepositoryImpl): PaymentsRepository

    @Binds
    abstract fun bindMembershipsRepository(impl: MembershipsRepositoryImpl): MembershipsRepository

    companion object {
        @Provides
        @Singleton
        fun providePaymentsApi(retrofit: Retrofit): PaymentsApi = retrofit.create(PaymentsApi::class.java)

        @Provides
        @Singleton
        fun provideMembershipsApi(retrofit: Retrofit): MembershipsApi = retrofit.create(MembershipsApi::class.java)
    }
}
