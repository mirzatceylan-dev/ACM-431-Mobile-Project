package edu.yeditepe.sevenstars

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import edu.yeditepe.sevenstars.ui.navigation.SevenStarsApp
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SevenStarsTheme {
                SevenStarsApp()
            }
        }
    }
}
