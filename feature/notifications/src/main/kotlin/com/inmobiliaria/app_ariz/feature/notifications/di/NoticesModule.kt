package com.inmobiliaria.app_ariz.feature.notifications.di

import com.inmobiliaria.app_ariz.feature.notifications.data.remote.api.NoticesApi
import com.inmobiliaria.app_ariz.feature.notifications.data.repository.NoticesRepositoryImpl
import com.inmobiliaria.app_ariz.feature.notifications.domain.repository.NoticesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NoticesModule {

    @Binds
    abstract fun bindNoticesRepository(impl: NoticesRepositoryImpl): NoticesRepository

    companion object {
        @Provides
        @Singleton
        fun provideNoticesApi(retrofit: Retrofit): NoticesApi = retrofit.create(NoticesApi::class.java)
    }
}
