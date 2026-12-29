package app.cronly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.cronly.ui.CronlyApp
import app.cronly.ui.FamilyTheme

/** Cronly's accent: a deep indigo, one of the family's accents. */
val CronlyAccent = androidx.compose.ui.graphics.Color(0xFF3B4C9A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            FamilyTheme(accent = CronlyAccent) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    CronlyApp(accent = CronlyAccent)
                }
            }
        }
    }
}
