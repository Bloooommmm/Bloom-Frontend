package id.ac.binus.bloommts.ui.components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.domain.calculator.CycleInfo
import id.ac.binus.bloommts.domain.calculator.DayStatus
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val DmSansRegular = FontFamily(
    Font(R.font.dm_sans_regular)
)

private val DmSansMedium = FontFamily(
    Font(R.font.dm_sans_medium)
)

private val DmSansBold = FontFamily(
    Font(R.font.dm_sans_bold)
)

private data class CycleStatusContent(
    val mainText: String,
    val secondaryText: String = "",
    val statusText: String,
    val outlineColor: Color
)

@Composable
fun CycleStatusCard(
    dayStatus: DayStatus,
    cycleInfo: CycleInfo?,
    today: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    val prediction = cycleInfo?.prediction

    val content = when (dayStatus) {

        DayStatus.PERIOD -> {
            val lastStart = cycleInfo?.lastPeriodStart

            val periodDay = lastStart?.let {
                ChronoUnit.DAYS.between(it, today).toInt() + 1
            }

            CycleStatusContent(
                mainText = periodDay?.let { "Day $it" } ?: "Period",
                statusText = "Period",
                outlineColor = Pink
            )
        }

        DayStatus.PREP -> {
            val daysToPeriod = prediction?.let {
                ChronoUnit.DAYS.between(
                    today,
                    it.earliestStartDate
                ).toInt()
            }

            CycleStatusContent(
                mainText = daysToPeriod?.let { "$it days" } ?: "Coming soon",
                secondaryText = "to period",
                statusText = "Preparation days",
                outlineColor = Mint
            )
        }

        DayStatus.EXPECTED -> {
            CycleStatusContent(
                mainText = "Period may start",
                statusText = "Expected period",
                outlineColor = Pink
            )
        }

        DayStatus.NONE -> {
            val daysToPeriod = prediction
                ?.takeIf { today.isBefore(it.prepStartDate) }
                ?.let {
                    ChronoUnit.DAYS.between(
                        today,
                        it.earliestStartDate
                    ).toInt()
                }

            if (daysToPeriod != null) {
                CycleStatusContent(
                    mainText = "$daysToPeriod days",
                    secondaryText = "to period",
                    statusText = "Between periods",
                    outlineColor = TextTertiary.copy(alpha = 0.35f)
                )
            } else {
                CycleStatusContent(
                    mainText = "Keep tracking",
                    secondaryText = "your cycle",
                    statusText = "Between periods",
                    outlineColor = TextTertiary.copy(alpha = 0.35f)
                )
            }
        }
    }

    val dateFormatter = DateTimeFormatter.ofPattern(
        "'Today,' d MMMM",
        Locale.ENGLISH
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .size(300.dp)
                .border(
                    width = 2.dp,
                    color = content.outlineColor,
                    shape = CircleShape
                )
                .background(
                    color = Color.White,
                    shape = CircleShape
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = today.format(dateFormatter),
                fontFamily = DmSansMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Text(
                text = content.mainText,
                modifier = Modifier.padding(top = 22.dp),
                fontFamily = DmSansBold,
                fontWeight = FontWeight.Bold,
                fontSize = if (content.mainText.length > 13) 27.sp else 38.sp,
                lineHeight = 44.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            if (content.secondaryText.isNotEmpty()) {
                Text(
                    text = content.secondaryText,
                    fontFamily = DmSansRegular,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Text(
                text = content.statusText,
                modifier = Modifier.padding(top = 18.dp),
                fontFamily = DmSansMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = content.outlineColor,
                textAlign = TextAlign.Center
            )
        }
    }
}