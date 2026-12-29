package app.cronly

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.cronly.ui.CronlyScreen
import app.cronly.ui.FamilyTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.FileOutputStream
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotTest {

    private val zone: TimeZone = TimeZone.getTimeZone("Africa/Cairo")
    private val fixed = 1_767_225_600_000L

    @Test
    fun weekdayScreenRenders() {
        render("/tmp/cronly.png", "0 9 * * 1-5")
    }

    @Test
    fun everyFifteenRenders() {
        render("/tmp/cronly-15.png", "*/15 * * * *")
    }

    private fun render(path: String, expression: String) {
        val cron = Cron.parse(expression)
        val runs = cron.nextRuns(fixed, zone, 5)
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        activity.setTheme(android.R.style.Theme_Material_Light_NoActionBar)
        activity.actionBar?.hide()
        activity.setContent {
            FamilyTheme(accent = CronlyAccent) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    CronlyScreen(
                        expression = expression,
                        onExpressionChange = {},
                        error = null,
                        explain = cron.explain(),
                        runs = runs,
                        zone = zone,
                        accent = CronlyAccent
                    )
                }
            }
        }
        ShadowLooper.idleMainLooper()
        val root: View = activity.window.decorView
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2950, View.MeasureSpec.EXACTLY)
        )
        root.layout(0, 0, 1080, 2950)
        val bitmap = Bitmap.createBitmap(1080, 2950, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        FileOutputStream(path).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertEquals(1080, bitmap.width)
    }
}
