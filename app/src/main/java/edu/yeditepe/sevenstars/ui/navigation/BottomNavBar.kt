package edu.yeditepe.sevenstars.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

// Figma "Alt Menü": 72 dp, üstte 1 dp ayırıcı; öğeler 14,5 dp aşağıda, 40 dp yüksekliğinde,
// kenarlardan 28 dp içeride ve aralarındaki boşluk eşit.
private val BarHeight = 72.dp
private val ItemTop = 14.5.dp
private val ItemHeight = 40.dp
private val BarHorizontalPadding = 28.dp

/**
 * Alt menü (Figma "Alt Menü"). Seçili sekmenin ikonu ve yazısı lacivert, diğerleri gri;
 * seçim için ayrı bir zemin yok. Görünüm Figma'daki gibi iki uca yaslı dizilir; dokunma
 * alanı ise her sekme için menünün dörtte biri kadardır (küçük yazılı sekmelere de kolay dokunulsun).
 */
@Composable
fun BottomNavBar(
    currentRoute: String?,
    onDestinationClick: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BarHeight - 1.dp),
            ) {
                // Görünüm
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = BarHorizontalPadding, end = BarHorizontalPadding, top = ItemTop - 1.dp)
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TopLevelDestination.entries.forEach { destination ->
                        NavItemContent(destination = destination, selected = currentRoute == destination.route)
                    }
                }
                // Dokunma alanları ve erişilebilirlik
                Row(modifier = Modifier.fillMaxSize().selectableGroup()) {
                    TopLevelDestination.entries.forEach { destination ->
                        val label = stringResource(destination.labelRes)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .selectable(
                                    selected = currentRoute == destination.route,
                                    role = Role.Tab,
                                    onClick = { onDestinationClick(destination) },
                                )
                                .semantics { contentDescription = label },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItemContent(destination: TopLevelDestination, selected: Boolean) {
    val color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier.height(ItemHeight),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(destination.iconRes),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = stringResource(destination.labelRes),
            style = MaterialTheme.typography.titleSmall,
            color = color,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun BottomNavBarPreview() {
    SevenStarsTheme {
        BottomNavBar(currentRoute = Routes.DISCOVER, onDestinationClick = {})
    }
}
