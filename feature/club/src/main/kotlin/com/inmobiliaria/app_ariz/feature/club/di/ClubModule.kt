package com.inmobiliaria.app_ariz.feature.club.di

import com.inmobiliaria.app_ariz.feature.club.data.remote.api.ClubApi
import com.inmobiliaria.app_ariz.feature.club.data.repository.ClubRepositoryImpl
import com.inmobiliaria.app_ariz.feature.club.domain.repository.ClubRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ClubModule {

    @Binds
    abstract fun bindClubRepository(impl: ClubRepositoryImpl): ClubRepository

    companion object {
        @Provides
        @Singleton
        fun provideClubApi(retrofit: Retrofit): ClubApi = retrofit.create(ClubApi::class.java)
    }
}
