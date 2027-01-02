package edu.yeditepe.sevenstars.ui.course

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
 * Ders detay ViewModel'ini gerçek Room + gerçek katalog repository'siyle, yorumlar için ise sahte
 * bir ReviewRepository ile dener (emülatör/cihaz gerekir).
 */
@RunWith(AndroidJUnit4::class)
class CourseDetailViewModelTest {

    private class FakeReviewRepository : ReviewRepository {
        val reviews = MutableStateFlow<List<Review>>(emptyList())
        var observeFails = false
        var toggleResult: AppResult<Boolean> = AppResult.Success(true)
        val toggled = mutableListOf<String>()

        override fun observeCourseReviews(courseId: String, sort: ReviewSort): Flow<List<Review>> =
            if (observeFails) flow { throw IllegalStateException("okunamadı") } else reviews

        override fun observeInstructorReviews(instructorId: String, sort: ReviewSort): Flow<List<Review>> = reviews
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
    )
    private val course = Course(
        id = "cse-344", code = "CSE 344", nameTr = "Mobil Cihaz Uygulama Geliştirme", nameEn = null,
        credits = 3, ects = 6, departmentId = "bm", faculty = "Mühendislik ve Doğa Bilimleri Fakültesi",
        openThisTerm = true, rating = RatingSummary(5.6, 86),
    )
    private val instructors = listOf(
        Instructor("ali-veli", "Ali Veli", departmentIds = listOf("bm")),
        Instructor("ayse-yilmaz", "Ayşe Yılmaz", departmentIds = listOf("bm")),
    )
    private val offerings = listOf(
        Offering("cse-344", "ali-veli", listOf("2024 Güz"), false, RatingSummary(4.0, 10)),
        Offering("cse-344", "ayse-yilmaz", listOf("2025 Güz", "2026 Güz"), true, RatingSummary(5.9, 52)),
    )

    private fun review(id: String, instructorId: String, helpful: Int = 0, mine: Boolean = false) = Review(
        id = id, courseId = "cse-344", instructorId = instructorId, term = "2025 Güz",
        scores = CourseCriterion.entries.associateWith { 6 }, tags = emptySet(), comment = "yorum $id",
        helpfulCount = helpful, status = ReviewStatus.PUBLISHED, createdAtMillis = 0L, updatedAtMillis = null,
        isMine = mine,
    )

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), SevenStarsDatabase::class.java)
            .build()
        val remote = object : CatalogRemoteSource {
            override suspend fun fetchCatalog(): AppResult<CatalogSnapshot> =
                AppResult.Success(CatalogSnapshot(departments, listOf(course), instructors, offerings))
        }
        catalog = CatalogRepositoryImpl(db.catalogDao(), remote)
        runBlocking { catalog.refresh() }
        fakeReviews = FakeReviewRepository()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun viewModel(courseId: String = "cse-344") =
        CourseDetailViewModel(SavedStateHandle(mapOf("courseId" to courseId)), catalog, fakeReviews)

    private fun CourseDetailViewModel.await(condition: (CourseDetailUiState) -> Boolean): CourseDetailUiState =
        runBlocking { withTimeout(5_000) { uiState.first(condition) } }

    @Test
    fun loadsCourseDepartmentAndInstructorsInOrder() {
        val state = viewModel().await { !it.isLoading && it.reviews != null }
        assertEquals("CSE 344", state.course?.code)
        assertEquals("Bilgisayar Mühendisliği Lisans Programı", state.departmentName)
        // bu dönem veren önce
        assertEquals(listOf("ayse-yilmaz", "ali-veli"), state.instructors.map { it.instructor.id })
    }

    @Test
    fun reviewsCarryTheInstructorNameAndFollowLiveUpdates() {
        fakeReviews.reviews.value = listOf(review("r1", "ayse-yilmaz", helpful = 3))
        val vm = viewModel()
        val first = vm.await { it.reviews?.size == 1 }
        assertEquals("Ayşe Yılmaz", first.reviews!!.single().instructorName)

        fakeReviews.reviews.value = listOf(review("r2", "ali-veli"), review("r1", "ayse-yilmaz", helpful = 4))
        val second = vm.await { it.reviews?.size == 2 }
        assertEquals(listOf("Ali Veli", "Ayşe Yılmaz"), second.reviews!!.map { it.instructorName })
        assertEquals(4, second.reviews!!.last().review.helpfulCount)
    }

    @Test
    fun ownReviewIsFirstAndExposedAsMyReview() {
        fakeReviews.reviews.value = listOf(review("r1", "ali-veli"), review("mine", "ayse-yilmaz", mine = true))
        val state = viewModel().await { it.reviews?.size == 2 }
        assertEquals(listOf("mine", "r1"), state.reviews!!.map { it.review.id })
        assertEquals("mine", state.myReview?.review?.id)
    }

    @Test
    fun withoutAnOwnReviewThereIsNoMyReview() {
        fakeReviews.reviews.value = listOf(review("r1", "ali-veli"))
        val state = viewModel().await { it.reviews?.size == 1 }
        assertNull(state.myReview)
    }

    @Test
    fun noReviewsYetGivesAnEmptyListNotNull() {
        val state = viewModel().await { !it.isLoading && it.reviews != null }
        assertEquals(emptyList<CourseReview>(), state.reviews)
        assertEquals(false, state.reviewsFailed)
    }

    @Test
    fun unknownCourseEndsLoadingWithNoCourse() {
        val state = viewModel("yok-000").await { !it.isLoading }
        assertNull(state.course)
        assertTrue(state.instructors.isEmpty())
    }

    @Test
    fun failingReviewsDoNotHideTheCourse() {
        fakeReviews.observeFails = true
        val state = viewModel().await { it.reviewsFailed }
        assertEquals("CSE 344", state.course?.code)
        assertNull(state.reviews)
    }

    @Test
    fun helpfulTapIsForwardedToTheRepository() {
        val vm = viewModel()
        vm.onHelpfulClick("r1")
        runBlocking { withTimeout(5_000) { while (fakeReviews.toggled.isEmpty()) kotlinx.coroutines.delay(20) } }
        assertEquals(listOf("r1"), fakeReviews.toggled)
    }

    @Test
    fun failedHelpfulTapProducesAnErrorEvent() {
        fakeReviews.toggleResult = AppResult.Failure(AppError.PERMISSION_DENIED)
        val vm = viewModel()
        vm.onHelpfulClick("r1")
        val event = runBlocking { withTimeout(5_000) { vm.events.first() } }
        assertEquals(CourseDetailEvent.ActionFailed(AppError.PERMISSION_DENIED), event)
    }
}
