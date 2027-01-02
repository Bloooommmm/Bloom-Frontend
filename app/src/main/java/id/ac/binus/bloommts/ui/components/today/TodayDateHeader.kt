
package id.ac.binus.bloommts.ui.components.today

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.theme.TextPrimary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayDateHeader(
    date: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    val formattedDate = date.format(
        DateTimeFormatter.ofPattern(
            "EEEE, MMMM d",
            Locale.ENGLISH
        )
    )

    Text(
        text = formattedDate,
        modifier = modifier.fillMaxWidth(),
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
}
