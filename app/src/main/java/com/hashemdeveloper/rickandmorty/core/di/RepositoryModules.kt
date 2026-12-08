package com.hashemdeveloper.rickandmorty.core.di

import com.hashemdeveloper.rickandmorty.data.repository.SearchCharacterRepositoryImpl
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModules {

    @Binds
    @Singleton
    abstract fun bindSearchCharacterRepository(impl: SearchCharacterRepositoryImpl): SearchCharacterRepository
}