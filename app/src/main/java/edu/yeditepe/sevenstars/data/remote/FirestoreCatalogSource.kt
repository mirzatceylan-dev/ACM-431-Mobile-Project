package edu.yeditepe.sevenstars.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import edu.yeditepe.sevenstars.data.local.CatalogRemoteSource
import edu.yeditepe.sevenstars.data.local.CatalogSnapshot
import edu.yeditepe.sevenstars.data.remote.FirestoreSchema as S
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Katalog koleksiyonlarını (departments, courses, instructors, offerings) Firestore'dan okur (görev 14).
 * Yerel Room önbelleğini doldurmak için kullanılır; belge biçimi docs/ARCHITECTURE.md'dedir.
 * Okuma her zaman sunucudan yapılır: internet yoksa hata döner, ekranlar Room önbelleğini göstermeye devam eder.
 */
@Singleton
class FirestoreCatalogSource @Inject constructor(
    private val db: FirebaseFirestore,
) : CatalogRemoteSource {

    override suspend fun fetchCatalog(): AppResult<CatalogSnapshot> = firebaseCall {
        coroutineScope {
            val departments = async { db.collection(S.DEPARTMENTS).get(Source.SERVER).await() }
            val courses = async { db.collection(S.COURSES).get(Source.SERVER).await() }
            val instructors = async { db.collection(S.INSTRUCTORS).get(Source.SERVER).await() }
            val offerings = async { db.collection(S.OFFERINGS).get(Source.SERVER).await() }
            CatalogSnapshot(
                departments = departments.await().documents.mapNotNull { it.toDepartment() },
                courses = courses.await().documents.mapNotNull { it.toCourse() },
                instructors = instructors.await().documents.mapNotNull { it.toInstructor() },
                offerings = offerings.await().documents.mapNotNull { it.toOffering() },
            )
        }
    }
}

/** Katalog belgelerindeki alan adları (script tarafından yazılır; bkz. scripts/firestore_aktar.py). */
private object CatalogFields {
    const val NAME = "name"
    const val FACULTY = "faculty"
    const val CODE = "code"
    const val NAME_TR = "nameTr"
    const val NAME_EN = "nameEn"
    const val CREDITS = "credits"
    const val ECTS = "ects"
    const val DEPARTMENT_ID = "departmentId"
    const val DEPARTMENT_IDS = "departmentIds"
    const val OPEN_THIS_TERM = "openThisTerm"
    const val IS_ELECTIVE = "isElective"
    const val TITLE = "title"
    const val TERMS = "terms"
    const val IS_CURRENT_TERM = "isCurrentTerm"
}

// Zorunlu alanı eksik (bozuk) belge null döner ve listeden atlanır; tek bozuk belge tüm kataloğu düşürmez.

private fun DocumentSnapshot.toDepartment(): Department? = Department(
    id = id,
    name = getString(CatalogFields.NAME) ?: return null,
    faculty = getString(CatalogFields.FACULTY).orEmpty(),
)

private fun DocumentSnapshot.toCourse(): Course? = Course(
    id = id,
    code = getString(CatalogFields.CODE) ?: return null,
    nameTr = getString(CatalogFields.NAME_TR) ?: return null,
    nameEn = getString(CatalogFields.NAME_EN),
    credits = getLong(CatalogFields.CREDITS)?.toInt(),
    ects = getLong(CatalogFields.ECTS)?.toInt(),
    departmentId = getString(CatalogFields.DEPARTMENT_ID) ?: return null,
    faculty = getString(CatalogFields.FACULTY).orEmpty(),
    openThisTerm = getBoolean(CatalogFields.OPEN_THIS_TERM) ?: false,
    isElective = getBoolean(CatalogFields.IS_ELECTIVE),
    rating = (get(S.RATING) as? Map<*, *>).toCourseRating(),
    structureTags = majorityTags(),
)

private fun DocumentSnapshot.toInstructor(): Instructor? = Instructor(
    id = id,
    name = getString(CatalogFields.NAME) ?: return null,
    title = getString(CatalogFields.TITLE),
    departmentIds = (get(CatalogFields.DEPARTMENT_IDS) as? List<*>).orEmpty().filterIsInstance<String>(),
    rating = (get(S.RATING) as? Map<*, *>).toInstructorRating(),
)

private fun DocumentSnapshot.toOffering(): Offering? = Offering(
    courseId = getString(S.COURSE_ID) ?: return null,
    instructorId = getString(S.INSTRUCTOR_ID) ?: return null,
    terms = (get(CatalogFields.TERMS) as? List<*>).orEmpty().filterIsInstance<String>(),
    isCurrentTerm = getBoolean(CatalogFields.IS_CURRENT_TERM) ?: false,
    rating = (get(S.RATING) as? Map<*, *>).toCourseRating(),
)
