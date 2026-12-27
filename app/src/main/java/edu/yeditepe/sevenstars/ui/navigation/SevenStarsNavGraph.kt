package edu.yeditepe.sevenstars.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import edu.yeditepe.sevenstars.ui.auth.AuthScreen
import edu.yeditepe.sevenstars.ui.auth.ForgotPasswordScreen
import edu.yeditepe.sevenstars.ui.auth.SplashScreen
import edu.yeditepe.sevenstars.ui.auth.VerifyEmailScreen
import edu.yeditepe.sevenstars.ui.components.PlaceholderAction
import edu.yeditepe.sevenstars.ui.components.PlaceholderScreen
import edu.yeditepe.sevenstars.ui.profile.ProfileScreen

/** Şifre sıfırlama bağlantısı gönderilip giriş ekranına dönüldüğünü bildiren anahtar. */
private const val RESET_EMAIL_SENT_KEY = "reset_email_sent"

/**
 * Tüm ekran bağlantıları burada kurulur. Ekranlar NavController'ı tanımaz,
 * yalnızca lambda alır. Sahibi gerçek ekranı yazınca PlaceholderScreen kullanımı kaldırılır.
 */
@Composable
fun SevenStarsNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    // Placeholder ekranlarda gezinmeyi denemek için örnek kimlikler (gerçek veri değil)
    val sampleCourseId = "CSE344"
    val sampleInstructorId = "sample-instructor"

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier,
    ) {
        // Kişi 3 – ui/auth: açılışta oturum kontrolü; açılış ekranı yığında kalmaz
        composable(Routes.SPLASH) {
            SplashScreen(
                onSignedIn = {
                    navController.navigate(Routes.DISCOVER) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onSignedOut = {
                    navController.navigate(Routes.AUTH) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
            )
        }

        // Kişi 3 – ui/auth
        composable(Routes.AUTH) { backStackEntry ->
            val savedState = backStackEntry.savedStateHandle
            val resetEmailSent by savedState.getStateFlow(RESET_EMAIL_SENT_KEY, false).collectAsState()
            AuthScreen(
                onSignedIn = { navController.navigateToHome() },
                onNeedsVerification = { navController.navigate(Routes.VERIFY_EMAIL) },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                resetEmailSent = resetEmailSent,
                onResetMessageShown = { savedState[RESET_EMAIL_SENT_KEY] = false },
            )
        }

        // Kişi 3 – ui/auth
        composable(Routes.VERIFY_EMAIL) {
            VerifyEmailScreen(
                onVerified = { navController.navigateToHome() },
                onSignedOut = { navController.popBackStack(Routes.AUTH, inclusive = false) },
            )
        }

        // Kişi 3 – ui/auth: bağlantı gidince giriş ekranına dönülür, mesajı giriş ekranı gösterir
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onEmailSent = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(RESET_EMAIL_SENT_KEY, true)
                    navController.popBackStack()
                },
            )
        }

        // Kişi 2 – ui/discover
        composable(Routes.DISCOVER) {
            PlaceholderScreen(
                title = "Keşfet",
                actions = listOf(
                    PlaceholderAction("Örnek ders detayı") {
                        navController.navigate(Routes.courseDetail(sampleCourseId))
                    },
                    PlaceholderAction("Örnek hoca detayı") {
                        navController.navigate(Routes.instructorDetail(sampleInstructorId))
                    },
                ),
            )
        }

        // Kişi 2 – ui/search
        composable(Routes.SEARCH) {
            PlaceholderScreen(title = "Ara")
        }

        // Kişi 2 – ui/favorites
        composable(Routes.FAVORITES) {
            PlaceholderScreen(title = "Favorilerim")
        }

        // Kişi 3 – ui/profile
        composable(Routes.PROFILE) {
            ProfileScreen(
                onCourseClick = { courseId -> navController.navigate(Routes.courseDetail(courseId)) },
                // Topluluk kuralları sayfası görev 29'da eklenecek
                onCommunityRulesClick = {},
                onSignedOut = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // Kişi 2 – ui/course
        composable(
            route = Routes.COURSE_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_COURSE_ID) { type = NavType.StringType }),
        ) { entry ->
            val courseId = entry.arguments?.getString(Routes.ARG_COURSE_ID).orEmpty()
            PlaceholderScreen(
                title = "Ders detay: $courseId",
                onBack = { navController.popBackStack() },
                actions = listOf(
                    PlaceholderAction("Bu dersi değerlendir") {
                        navController.navigate(Routes.rate(courseId))
                    },
                    PlaceholderAction("Örnek hoca detayı") {
                        navController.navigate(Routes.instructorDetail(sampleInstructorId))
                    },
                ),
            )
        }

        // Kişi 2 – ui/instructor
        composable(
            route = Routes.INSTRUCTOR_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_INSTRUCTOR_ID) { type = NavType.StringType }),
        ) { entry ->
            val instructorId = entry.arguments?.getString(Routes.ARG_INSTRUCTOR_ID).orEmpty()
            PlaceholderScreen(
                title = "Hoca detay: $instructorId",
                onBack = { navController.popBackStack() },
                actions = listOf(
                    PlaceholderAction("Örnek ders detayı") {
                        navController.navigate(Routes.courseDetail(sampleCourseId))
                    },
                ),
            )
        }

        // Kişi 3 – ui/rate
        composable(
            route = Routes.RATE,
            arguments = listOf(navArgument(Routes.ARG_COURSE_ID) { type = NavType.StringType }),
        ) { entry ->
            val courseId = entry.arguments?.getString(Routes.ARG_COURSE_ID).orEmpty()
            PlaceholderScreen(
                title = "Değerlendir: $courseId",
                onBack = { navController.popBackStack() },
            )
        }
    }
}

/** Giriş akışını yığından silip Keşfet'e geçer; geri tuşu giriş ekranına dönmez. */
private fun NavHostController.navigateToHome() {
    navigate(Routes.DISCOVER) {
        popUpTo(Routes.AUTH) { inclusive = true }
    }
}
