package edu.yeditepe.sevenstars.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.domain.model.Term
import edu.yeditepe.sevenstars.domain.model.UserProfile
import edu.yeditepe.sevenstars.ui.auth.LightStatusBarIcons
import edu.yeditepe.sevenstars.ui.components.CourseCard
import edu.yeditepe.sevenstars.ui.components.EmptyContent
import edu.yeditepe.sevenstars.ui.components.ErrorContent
import edu.yeditepe.sevenstars.ui.components.LoadingContent
import edu.yeditepe.sevenstars.ui.components.ReviewCard
import edu.yeditepe.sevenstars.ui.components.SectionHeader
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme
import kotlinx.coroutines.launch

/**
 * Profil (Figma: 08 · Profil). Başlıkta ad, mail ve istatistikler; "Değerlendirme" ve "Favori"
 * kutucukları alttaki bölümü değiştirir, "Faydalı oy" yalnızca sayı gösterir. En altta Hesap ayarları.
 * Figma'daki geri butonu ana sekmede olduğu için kullanılmadı (kullanıcı kararı).
 */
@Composable
fun ProfileScreen(
    onCourseClick: (String) -> Unit,
    onCommunityRulesClick: () -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ProfileEvent.SignedOut -> onSignedOut()
            }
        }
    }

    // Bildirimler ve Tema henüz yok (görev 46, 45; isteğe bağlı)
    val showComingSoon: () -> Unit = {
        scope.launch { snackbarHostState.showSnackbar(resources.getString(R.string.profile_coming_soon)) }
    }

    ProfileContent(
        uiState = uiState,
        onSectionSelect = viewModel::onSectionSelect,
        onCourseClick = onCourseClick,
        onNotificationsClick = showComingSoon,
        onThemeClick = showComingSoon,
        onCommunityRulesClick = onCommunityRulesClick,
        onSignOutClick = viewModel::onSignOut,
        onRetry = viewModel::load,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onSectionSelect: (ProfileSection) -> Unit,
    onCourseClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onThemeClick: () -> Unit,
    onCommunityRulesClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val profile = uiState.profile
        when {
            uiState.isLoading -> LoadingContent(Modifier.padding(innerPadding))
            uiState.loadFailed || profile == null -> ErrorContent(
                message = stringResource(R.string.profile_load_error),
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            else -> LazyColumn(modifier = Modifier.padding(innerPadding)) {
                item {
                    ProfileHeader(profile = profile, section = uiState.section, onSectionSelect = onSectionSelect)
                }
                // Figma "İçerik": 20 dp kenar, üstte 20, altta 24 dp; öğeler arası 14 dp
                item { Spacer(Modifier.height(20.dp)) }
                when (uiState.section) {
                    ProfileSection.REVIEWS -> {
                        item { ContentItem { SectionHeader(stringResource(R.string.profile_section_reviews)) } }
                        if (uiState.reviews.isEmpty()) {
                            item { ContentItem { EmptyContent(stringResource(R.string.profile_reviews_empty)) } }
                        }
                        items(uiState.reviews, key = { it.id }) { review ->
                            ContentItem {
                                ReviewCard(
                                    title = review.cardTitle(),
                                    rating = review.overall,
                                    comment = review.comment,
                                    helpfulCount = review.helpfulCount,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    ProfileSection.FAVORITES -> {
                        item { ContentItem { SectionHeader(stringResource(R.string.profile_section_favorites)) } }
                        if (uiState.favoriteCourses.isEmpty()) {
                            item { ContentItem { EmptyContent(stringResource(R.string.profile_favorites_empty)) } }
                        }
                        items(uiState.favoriteCourses, key = { it.id }) { course ->
                            ContentItem { CourseCard(course = course, onClick = { onCourseClick(course.id) }) }
                        }
                    }
                }
                item { ContentItem { SectionHeader(stringResource(R.string.profile_section_account)) } }
                item {
                    ContentItem(bottom = 24.dp) {
                        AccountSettings(
                            onNotificationsClick = onNotificationsClick,
                            onThemeClick = onThemeClick,
                            onCommunityRulesClick = onCommunityRulesClick,
                            onSignOutClick = onSignOutClick,
                        )
                    }
                }
            }
        }
    }
}

/** İçerik öğesi: 20 dp yan boşluk, altında 14 dp aralık (son öğede 24 dp alt boşluk). */
@Composable
private fun ContentItem(bottom: Dp = 14.dp, content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = bottom)) { content() }
}

/**
 * Figma "Başlık alanı": mor zemin, alt köşeler 28 dp; 32/24/20 dp boşluk, öğeler arası 10 dp.
 * 72 dp avatar, Başlık/Ekran ad, Metin/Küçük mail, 8 dp aralıklı üç istatistik kutucuğu.
 */
@Composable
private fun ProfileHeader(
    profile: UserProfile,
    section: ProfileSection,
    onSectionSelect: (ProfileSection) -> Unit,
) {
    LightStatusBarIcons()
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            )
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .border(BorderStroke(1.dp, onPrimary), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_profile_avatar), contentDescription = null, tint = onPrimary)
        }
        Text(
            text = profile.displayName,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium,
            color = onPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = profile.email,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            color = SevenStarsTheme.extendedColors.onPrimarySecondary,
            textAlign = TextAlign.Center,
        )
        // Figma "İstatistikler": 1 dp görünmez çerçeve payı, kutucuklar arası 8 dp
        Row(
            modifier = Modifier.fillMaxWidth().padding(1.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatBox(
                value = profile.reviewCount,
                label = stringResource(R.string.profile_stat_reviews),
                selected = section == ProfileSection.REVIEWS,
                onClick = { onSectionSelect(ProfileSection.REVIEWS) },
                modifier = Modifier.weight(1f),
            )
            StatBox(
                value = profile.helpfulReceived,
                label = stringResource(R.string.profile_stat_helpful),
                selected = false,
                onClick = null,
                modifier = Modifier.weight(1f),
            )
            StatBox(
                value = profile.favoriteCount,
                label = stringResource(R.string.profile_stat_favorites),
                selected = section == ProfileSection.FAVORITES,
                onClick = { onSectionSelect(ProfileSection.FAVORITES) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * İstatistik kutucuğu: 1 dp beyaz çerçeve, 16 dp köşe, 8/10 dp iç boşluk, satırlar arası 2 dp.
 * Seçili hali Figma'da yok: beyaz zemin ve mor yazı (tasarım ekibine iletilecek).
 */
@Composable
private fun StatBox(
    value: Int,
    label: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) onPrimary else primary)
            .border(1.dp, onPrimary, shape)
            .then(
                if (onClick != null) {
                    Modifier.selectable(selected = selected, role = Role.Tab, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = if (selected) primary else onPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) primary else SevenStarsTheme.extendedColors.onPrimarySecondary,
            maxLines = 1,
        )
    }
}

/** Figma "Ayarlar": 20 dp köşeli kart, 47 dp satırlar 1 dp ayırıcıyla; satırda 16 dp boşluk ve 18 dp ok. */
@Composable
private fun AccountSettings(
    onNotificationsClick: () -> Unit,
    onThemeClick: () -> Unit,
    onCommunityRulesClick: () -> Unit,
    onSignOutClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.outlineVariant,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            SettingsRow(stringResource(R.string.profile_notifications), onNotificationsClick)
            SettingsRow(stringResource(R.string.profile_theme_system), onThemeClick)
            SettingsRow(stringResource(R.string.profile_community_rules), onCommunityRulesClick)
            SettingsRow(stringResource(R.string.profile_sign_out), onSignOutClick, showChevron = false)
        }
    }
}

@Composable
private fun SettingsRow(text: String, onClick: () -> Unit, showChevron: Boolean = true) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(PaddingValues(horizontal = 16.dp, vertical = 14.dp)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        if (showChevron) {
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Kart başlığı. Figma'da "VCD 344 · Güz 2025"; ders kodu CatalogRepository (Kişi 2, görev 14) gelince
 * eklenecek, şimdilik yalnızca dönem ("Güz 2025") gösterilir.
 */
private fun Review.cardTitle(): String =
    Term.parse(term)?.let { "${it.season.label} ${it.year}" } ?: term

private val PreviewProfile = UserProfile(
    uid = "preview",
    displayName = "Deniz Yılmaz",
    email = "deniz.yilmaz@std.yeditepe.edu.tr",
    reviewCount = 4,
    helpfulReceived = 37,
    favoriteCount = 3,
)

private val PreviewReview = Review(
    id = "r1",
    courseId = "vcd-344",
    instructorId = "i1",
    term = "2025 Güz",
    scores = CourseCriterion.entries.associateWith { 5 },
    tags = emptySet(),
    comment = "İlk haftalar yoğun ama ders kayıtları paylaşıldığı için yetişmek mümkün.",
    helpfulCount = 9,
    status = ReviewStatus.PUBLISHED,
    createdAtMillis = 0L,
    updatedAtMillis = null,
    isMine = true,
)

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun ProfileReviewsPreview() {
    SevenStarsTheme {
        ProfileContent(
            uiState = ProfileUiState(isLoading = false, profile = PreviewProfile, reviews = listOf(PreviewReview)),
            onSectionSelect = {},
            onCourseClick = {},
            onNotificationsClick = {},
            onThemeClick = {},
            onCommunityRulesClick = {},
            onSignOutClick = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun ProfileFavoritesEmptyPreview() {
    SevenStarsTheme {
        ProfileContent(
            uiState = ProfileUiState(isLoading = false, profile = PreviewProfile, section = ProfileSection.FAVORITES),
            onSectionSelect = {},
            onCourseClick = {},
            onNotificationsClick = {},
            onThemeClick = {},
            onCommunityRulesClick = {},
            onSignOutClick = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 400)
@Composable
private fun ProfileErrorPreview() {
    SevenStarsTheme {
        ProfileContent(
            uiState = ProfileUiState(isLoading = false, loadFailed = true),
            onSectionSelect = {},
            onCourseClick = {},
            onNotificationsClick = {},
            onThemeClick = {},
            onCommunityRulesClick = {},
            onSignOutClick = {},
            onRetry = {},
        )
    }
}
