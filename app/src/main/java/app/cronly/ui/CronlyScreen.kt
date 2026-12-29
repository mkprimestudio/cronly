package app.cronly.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cronly.Cron
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val PRESETS = listOf(
    "*/15 * * * *",
    "0 9 * * 1-5",
    "0 0 1 * *",
    "30 2 * * 0",
    "0 */6 * * *",
    "0 9 * * MON,THU"
)

fun zoneLabel(zone: TimeZone): String = zone.id.replace('_', ' ')

fun dayLabel(millis: Long, zone: TimeZone): String =
    SimpleDateFormat("EEE d MMM", Locale.US).apply { timeZone = zone }.format(Date(millis))

fun timeLabel(millis: Long, zone: TimeZone): String =
    SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = zone }.format(Date(millis))

@Composable
fun CronlyApp(accent: Color) {
    val zone = remember { TimeZone.getDefault() }
    val now = remember { System.currentTimeMillis() }
    var expression by remember { mutableStateOf("0 9 * * 1-5") }
    val parsed = remember(expression) { runCatching { Cron.parse(expression) } }
    val cron = parsed.getOrNull()
    val runs = remember(expression, now) {
        cron?.nextRuns(now, zone, 5).orEmpty()
    }
    CronlyScreen(
        expression = expression,
        onExpressionChange = { expression = it },
        error = parsed.exceptionOrNull()?.message,
        explain = cron?.explain(),
        runs = runs,
        zone = zone,
        accent = accent
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CronlyScreen(
    expression: String,
    onExpressionChange: (String) -> Unit,
    error: String?,
    explain: String?,
    runs: List<Long>,
    zone: TimeZone,
    accent: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(12.dp))
            Text(
                "Cronly",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Paste a cron expression. Get it in English, and the next five times it runs.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))

        FamilyCard(accentBar = accent) {
            SectionLabel("Expression")
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                BasicTextField(
                    value = expression,
                    onValueChange = onExpressionChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "minute · hour · day · month · weekday",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PRESETS.forEach { preset ->
                    FamilyChip(
                        text = preset,
                        selected = preset == expression,
                        onClick = { onExpressionChange(preset) }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        if (error != null) {
            FamilyCard(accentBar = accent) {
                SectionLabel("Not a cron expression")
                Spacer(Modifier.height(6.dp))
                Text(
                    error,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Five fields, each a number, a range (1-5), a step (*/15) or a list (MON,WED).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            FamilyCard(accentBar = accent) {
                SectionLabel("In English")
                Spacer(Modifier.height(8.dp))
                Text(
                    explain.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(14.dp))
            FamilyCard(accentBar = accent) {
                SectionLabel("Next five runs")
                Spacer(Modifier.height(4.dp))
                if (runs.isEmpty()) {
                    Text(
                        "Nothing in the next five years. Check the day and month fields.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    runs.forEachIndexed { index, run ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(22.dp)
                            )
                            Text(
                                dayLabel(run, zone),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(118.dp)
                            )
                            Text(
                                timeLabel(run, zone),
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Times come from your phone's clock and time zone (${zoneLabel(zone)}). No internet, no account, nothing stored.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
    }
}
