package edu.yeditepe.sevenstars.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Yerel önbellek veritabanı. Veri her zaman Firestore'dan yeniden alınabildiği için şema
 * dışa aktarılmaz ve sürüm değişince önbellek silinip yeniden doldurulur (bkz. di/ modülü).
 */
@Database(
    entities = [
        DepartmentEntity::class,
        CourseEntity::class,
        InstructorEntity::class,
        OfferingEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SevenStarsDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
}
