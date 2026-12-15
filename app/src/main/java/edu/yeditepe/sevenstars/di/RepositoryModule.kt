package edu.yeditepe.sevenstars.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.yeditepe.sevenstars.data.remote.FirebaseAuthRepository
import edu.yeditepe.sevenstars.domain.repository.AuthRepository
import javax.inject.Singleton

/** domain/repository arayüzlerini data katmanındaki uygulamalarına bağlar. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository
}
