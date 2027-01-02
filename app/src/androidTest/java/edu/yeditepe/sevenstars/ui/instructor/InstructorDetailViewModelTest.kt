package edu.yeditepe.sevenstars.ui.instructor

import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.yeditepe.sevenstars.data.local.CatalogRemoteSource
import edu.yeditepe.sevenstars.data.local.CatalogRepositoryImpl
import edu.yeditepe.sevenstars.data.local.CatalogSnapshot
import edu.yeditepe.sevenstars.data.local.SevenStarsDatabase
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.ReportReason
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewDraft
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.domain.repository.ReviewRepository
import edu.yeditepe.sevenstars.domain.repository.ReviewSort
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Hoca detay ViewModel'ini gerçek Room + gerçek katalog repository'siyle, yorumlar için ise sahte
 * bir ReviewRepository ile dener (emülatör/cihaz gerekir).
 */
@RunWith(AndroidJUnit4::class)
class InstructorDetailViewModelTest {

    private class FakeReviewRepository : ReviewRepository {
        val reviews = MutableStateFlow<List<Review>>(emptyList())
        var observeFails = false
        var toggleResult: AppResult<Boolean> = AppResult.Success(true)
        val toggled = mutableListOf<String>()

        override fun observeCourseReviews(courseId: String, sort: ReviewSort): Flow<List<Review>> = reviews
        override fun observeInstructorReviews(instructorId: String, sort: ReviewSort): Flow<List<Review>> =
            if (observeFails) flow { throw IllegalStateException("okunamadı") } else reviews
        override fun observeMyReviews(): Flow<List<Review>> = reviews
        override suspend fun submitReview(draft: ReviewDraft): AppResult<String> = AppResult.Success("yeni")
        override suspend fun updateReview(reviewId: String, draft: ReviewDraft): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun deleteReview(reviewId: String): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun toggleHelpful(reviewId: String): AppResult<Boolean> {
            toggled += reviewId
            return toggleResult
        }
        override suspend fun reportReview(reviewId: String, reason: ReportReason, note: String?): AppResult<Unit> =
            AppResult.Success(Unit)
    }

    private lateinit var db: SevenStarsDatabase
    private lateinit var catalog: CatalogRepositoryImpl
    private lateinit var fakeReviews: FakeReviewRepository

    private val departments = listOf(
        Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "Mühendislik ve Doğa Bilimleri Fakültesi"),
        Department("vcd", "Görsel İletişim Tasarımı Lisans Programı", "İletişim Fakültesi"),
    )

    private fun course(id: String, code: String, departmentId: String) = Course(
        id = id, code = code, nameTr = "Ders $code", nameEn = null, credits = 3, ects = 6, departmentId = departmentId,
        faculty = departments.first { it.id == departmentId }.faculty, openThisTerm = true,
    )

    private val courses = listOf(
        course("cse-344", "CSE 344", "bm"),
        course("cse-211", "CSE 211", "bm"),
        course("vcd-111", "VCD 111", "vcd"),
    )
    private val instructors = listOf(
        Instructor("ayse-yilmaz", "Ayşe Yılmaz", title = "Dr.", departmentIds = listOf("bm", "vcd"),
            rating = RatingSummary(5.9, 52)),
        Instructor("ali-veli", "Ali Veli", departmentIds = listOf("bm")),
    )
    private val offerings = listOf(
        Offering("cse-344", "ayse-yilmaz", listOf("2025 Güz", "2026 Güz"), true, RatingSummary(5.9, 34)),
        Offering("vcd-111", "ayse-yilmaz", listOf("2024 Güz"), false, RatingSummary(4.0, 5)),
        Offering("cse-211", "ali-veli", listOf("2025 Güz"), true, RatingSummary(null, 0)),
    )

    private fun review(id: String, courseId: String = "cse-344", helpful: Int = 0) = Review(
        id = id, courseId = courseId, instructorId = "ayse-yilmaz", term = "2025 Güz",
        scores = CourseCriterion.entries.associateWith { 6 }, tags = emptySet(), comment = "yorum $id",
        helpfulCount = helpful, status = ReviewStatus.PUBLISHED, createdAtMillis = 0L, updatedAtMillis = null,
    )

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), SevenStarsDatabase::class.java)
            .build()
        val remote = object : CatalogRemoteSource {
            override suspend fun fetchCatalog(): AppResult<CatalogSnapshot> =
                AppResult.Success(CatalogSnapshot(departments, courses, instructors, offerings))
        }
        catalog = CatalogRepositoryImpl(db.catalogDao(), remote)
        runBlocking { catalog.refresh() }
        fakeReviews = FakeReviewRepository()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun viewModel(instructorId: String = "ayse-yilmaz") =
        InstructorDetailViewModel(SavedStateHandle(mapOf("instructorId" to instructorId)), catalog, fakeReviews)

    private fun InstructorDetailViewModel.await(condition: (InstructorDetailUiState) -> Boolean): InstructorDetailUiState =
        runBlocking { withTimeout(5_000) { uiState.first(condition) } }

    @Test
    fun loadsInstructorDepartmentsAndOnlyTheirOwnCourses() {
        val state = viewModel().await { !it.isLoading && it.reviews != null }
        assertEquals("Ayşe Yılmaz", state.instructor?.name)
        assertEquals("Bilgisayar Mühendisliği, Görsel İletişim Tasarımı", state.departmentsLabel)
        // bu dönem verdiği önce; başka hocanın dersi (cse-211) yok
        assertEquals(listOf("cse-344", "vcd-111"), state.courses.map { it.course.id })
        assertEquals(34, state.courses.first().offering.rating.count)
    }

    @Test
    fun recentReviewsAreLimitedAndCarryTheCourseCode() {
        fakeReviews.reviews.value = (1..5).map { review("r$it", courseId = if (it == 2) "vcd-111" else "cse-344") }
        val state = viewModel().await { it.reviews?.size == RECENT_REVIEW_LIMIT }
        assertEquals(listOf("r1", "r2", "r3"), state.reviews!!.map { it.review.id })
        assertEquals(listOf("CSE 344", "VCD 111", "CSE 344"), state.reviews!!.map { it.courseCode })
    }

    @Test
    fun reviewListFollowsLiveUpdates() {
        val vm = viewModel()
        vm.await { it.reviews?.isEmpty() == true }
        fakeReviews.reviews.value = listOf(review("r1", helpful = 2))
        val state = vm.await { it.reviews?.size == 1 }
        assertEquals(2, state.reviews!!.single().review.helpfulCount)
    }

    @Test
    fun unknownInstructorEndsLoadingWithNoInstructor() {
        val state = viewModel("yok-kisi").await { !it.isLoading }
        assertNull(state.instructor)
        assertTrue(state.courses.isEmpty())
    }

    @Test
    fun failingReviewsDoNotHideTheInstructor() {
        fakeReviews.observeFails = true
        val state = viewModel().await { it.reviewsFailed }
        assertEquals("Ayşe Yılmaz", state.instructor?.name)
        assertNull(state.reviews)
    }

    @Test
    fun helpfulTapIsForwardedToTheRepository() {
        val vm = viewModel()
        vm.onHelpfulClick("r1")
        runBlocking { withTimeout(5_000) { while (fakeReviews.toggled.isEmpty()) delay(20) } }
        assertEquals(listOf("r1"), fakeReviews.toggled)
    }

    @Test
    fun failedHelpfulTapProducesAnErrorEvent() {
        fakeReviews.toggleResult = AppResult.Failure(AppError.PERMISSION_DENIED)
        val vm = viewModel()
        vm.onHelpfulClick("r1")
        val event = runBlocking { withTimeout(5_000) { vm.events.first() } }
        assertEquals(InstructorDetailEvent.ActionFailed(AppError.PERMISSION_DENIED), event)
    }
}
