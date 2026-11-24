package com.inmobiliaria.app_ariz.feature.ecosystem.di

import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.api.EcosystemApi
import com.inmobiliaria.app_ariz.feature.ecosystem.data.repository.EcosystemRepositoryImpl
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.repository.EcosystemRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class EcosystemModule {

    @Binds
    abstract fun bindEcosystemRepository(impl: EcosystemRepositoryImpl): EcosystemRepository

    companion object {
        @Provides
        @Singleton
        fun provideEcosystemApi(retrofit: Retrofit): EcosystemApi = retrofit.create(EcosystemApi::class.java)
    }
}
