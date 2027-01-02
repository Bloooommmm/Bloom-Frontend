
package id.ac.binus.bloommts.ui.components.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.data.model.PeriodRecord
import id.ac.binus.bloommts.domain.calculator.CycleCalculator
import id.ac.binus.bloommts.domain.calculator.DayStatus
import id.ac.binus.bloommts.ui.theme.*
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val DateItemWidth = 46.dp
private val DateRibbonHeight = 38.dp
private val DateRibbonCorner = 10.dp

@Composable
fun TodayDateRow(
    today: LocalDate = LocalDate.now(),
    periods: List<PeriodRecord>,
    usualPeriodLength: Int?,
    modifier: Modifier = Modifier
) {
    val dates = (-3L..3L).map { offset ->
        today.plusDays(offset)
    }

    val statuses = dates.map { date ->
        CycleCalculator.statusFor(
            date = date,
            periods = periods,
            today = today,
            usualPeriodLength = usualPeriodLength
        )
    }

    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        items(
            items = dates,
            key = { it.toEpochDay() }
        ) { date ->
            val index = dates.indexOf(date)
            val status = statuses[index]

            val previousStatus = statuses.getOrNull(index - 1)
            val nextStatus = statuses.getOrNull(index + 1)

            val isToday = date == today

            val isRibbonStatus =
                status == DayStatus.PERIOD ||
                        status == DayStatus.PREP

            val samePrevious =
                isRibbonStatus && previousStatus == status

            val sameNext =
                isRibbonStatus && nextStatus == status

            val ribbonShape = RoundedCornerShape(
                topStart = if (!samePrevious) DateRibbonCorner else 0.dp,
                bottomStart = if (!samePrevious) DateRibbonCorner else 0.dp,
                topEnd = if (!sameNext) DateRibbonCorner else 0.dp,
                bottomEnd = if (!sameNext) DateRibbonCorner else 0.dp
            )

            val backgroundColor = when (status) {
                DayStatus.PERIOD -> Pink
                DayStatus.PREP -> MintLight
                DayStatus.EXPECTED,
                DayStatus.NONE -> androidx.compose.ui.graphics.Color.Transparent
            }

            val textColor = when (status) {
                DayStatus.PERIOD -> androidx.compose.ui.graphics.Color.White
                DayStatus.PREP -> MintDark
                DayStatus.EXPECTED -> PinkDark
                DayStatus.NONE -> TextPrimary
            }

            val expectedShape = RoundedCornerShape(DateRibbonCorner)

            Column(
                modifier = Modifier.width(DateItemWidth),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Day name
                Text(
                    text = date.dayOfWeek.getDisplayName(
                        TextStyle.SHORT,
                        Locale.ENGLISH
                    ),
                    fontSize = 11.sp,
                    fontWeight = if (isToday) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    color = if (isToday) TextPrimary else TextSecondary
                )

                // Date ribbon
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .width(DateItemWidth)
                        .height(DateRibbonHeight)
                        .background(
                            color = backgroundColor,
                            shape = ribbonShape
                        )
                        .then(
                            if (status == DayStatus.EXPECTED) {
                                Modifier.drawBehind {
                                    val outline = expectedShape.createOutline(
                                        size,
                                        layoutDirection,
                                        this
                                    )

                                    drawOutline(
                                        outline = outline,
                                        color = PinkDark,
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(
                                                floatArrayOf(
                                                    5.dp.toPx(),
                                                    4.dp.toPx()
                                                )
                                            )
                                        )
                                    )
                                }
                            } else {
                                Modifier
                            }
                        )
                        .then(
                            if (isToday) {
                                Modifier.border(
                                    width = 1.5.dp,
                                    color = TextPrimary,
                                    shape = RoundedCornerShape(
                                        DateRibbonCorner
                                    )
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        fontSize = 15.sp,
                        fontWeight = if (isToday) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Medium
                        },
                        color = textColor
                    )
                }
            }
        }
    }
}
