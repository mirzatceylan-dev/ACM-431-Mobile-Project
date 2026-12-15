package edu.yeditepe.sevenstars.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.yeditepe.sevenstars.BuildConfig
import javax.inject.Singleton

/**
 * Firebase nesnelerini tek örnek (singleton) olarak sağlar.
 *
 * USE_FIREBASE_EMULATOR açıksa istekler gerçek veritabanına değil bilgisayardaki
 * Firebase Emulator Suite'e gider. Android emülatöründen bilgisayara erişim adresi 10.0.2.2'dir.
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    private const val EMULATOR_HOST = "10.0.2.2"
    private const val AUTH_EMULATOR_PORT = 9099
    private const val FIRESTORE_EMULATOR_PORT = 8080

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth =
        FirebaseAuth.getInstance().apply {
            if (BuildConfig.USE_FIREBASE_EMULATOR) {
                useEmulator(EMULATOR_HOST, AUTH_EMULATOR_PORT)
            }
        }

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance().apply {
            if (BuildConfig.USE_FIREBASE_EMULATOR) {
                useEmulator(EMULATOR_HOST, FIRESTORE_EMULATOR_PORT)
            }
        }
}
