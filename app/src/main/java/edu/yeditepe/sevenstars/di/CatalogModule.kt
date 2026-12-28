package edu.yeditepe.sevenstars.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import edu.yeditepe.sevenstars.data.local.CatalogDao
import edu.yeditepe.sevenstars.data.local.CatalogRemoteSource
import edu.yeditepe.sevenstars.data.local.CatalogRepositoryImpl
import edu.yeditepe.sevenstars.data.local.SevenStarsDatabase
import edu.yeditepe.sevenstars.data.remote.FirestoreCatalogSource
import edu.yeditepe.sevenstars.domain.repository.CatalogRepository
import javax.inject.Singleton

/** Katalog (ders, hoca, bölüm) arayüzlerini uygulamalarına bağlar (görev 14). */
@Module
@InstallIn(SingletonComponent::class)
abstract class CatalogBindingsModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRemoteSource(impl: FirestoreCatalogSource): CatalogRemoteSource
}

/** Room önbellek veritabanını sağlar. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "sevenstars.db"

    // Önbellek Firestore'dan yeniden doldurulabildiği için sürüm değişince tablolar silinip yeniden kurulur.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SevenStarsDatabase =
        Room.databaseBuilder(context, SevenStarsDatabase::class.java, DATABASE_NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideCatalogDao(database: SevenStarsDatabase): CatalogDao = database.catalogDao()
}
