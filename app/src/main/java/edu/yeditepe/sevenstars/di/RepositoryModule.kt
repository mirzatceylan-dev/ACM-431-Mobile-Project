package edu.yeditepe.sevenstars.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.yeditepe.sevenstars.data.remote.FirebaseAuthRepository
import edu.yeditepe.sevenstars.data.remote.FirestoreReviewRepository
import edu.yeditepe.sevenstars.data.remote.FirestoreUserRepository
import edu.yeditepe.sevenstars.domain.repository.AuthRepository
import edu.yeditepe.sevenstars.domain.repository.ReviewRepository
import edu.yeditepe.sevenstars.domain.repository.UserRepository
import javax.inject.Singleton

/** domain/repository arayüzlerini data katmanındaki uygulamalarına bağlar. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindReviewRepository(impl: FirestoreReviewRepository): ReviewRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: FirestoreUserRepository): UserRepository
}
