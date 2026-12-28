package edu.yeditepe.sevenstars.data.local

import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering

/** Sunucudaki katalogun tam kopyası: bölümler, dersler, hocalar ve ders–hoca eşleşmeleri. */
data class CatalogSnapshot(
    val departments: List<Department>,
    val courses: List<Course>,
    val instructors: List<Instructor>,
    val offerings: List<Offering>,
)

/**
 * Kataloğu sunucudan okur. Uygulaması data/remote içindeki Firestore sınıfıdır;
 * [CatalogRepositoryImpl] yalnızca bu arayüzü bildiği için testlerde sahtesi kullanılabilir.
 * Hata fırlatmaz, [AppResult.Failure] döner.
 */
interface CatalogRemoteSource {
    suspend fun fetchCatalog(): AppResult<CatalogSnapshot>
}
