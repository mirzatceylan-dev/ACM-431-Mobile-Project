package edu.yeditepe.sevenstars.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/** Alt menüdeki dört ana sekme. */
enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    DISCOVER(Routes.DISCOVER, R.string.nav_discover, R.drawable.ic_nav_discover),
    SEARCH(Routes.SEARCH, R.string.nav_search, R.drawable.ic_nav_search),
    FAVORITES(Routes.FAVORITES, R.string.nav_favorites, R.drawable.ic_nav_favorites),
    PROFILE(Routes.PROFILE, R.string.nav_profile, R.drawable.ic_nav_profile),
}

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onDestinationClick: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onDestinationClick(destination) },
                icon = { Icon(painterResource(destination.iconRes), contentDescription = null) },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}

@Preview
@Composable
private fun BottomNavBarPreview() {
    SevenStarsTheme {
        BottomNavBar(currentRoute = Routes.DISCOVER, onDestinationClick = {})
    }
}
