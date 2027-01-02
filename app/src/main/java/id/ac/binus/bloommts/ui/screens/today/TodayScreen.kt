
package id.ac.binus.bloommts.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.components.card.CycleStatusCard
import id.ac.binus.bloommts.ui.components.sheets.PeriodLogBottomSheet
import id.ac.binus.bloommts.ui.components.today.TodayDateHeader
import id.ac.binus.bloommts.ui.components.today.TodayDateRow
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.Surface

@Composable
fun TodayScreen(
    repository: CycleRepository
) {
    val viewModel: TodayViewModel = viewModel(
        factory = TodayViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsState()

    var showPeriodSheet by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 20.dp,
                vertical = 24.dp
            ),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {

        // Today's Date Header & Date Row
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TodayDateHeader(
                date = uiState.today
            )

            TodayDateRow(
                today = uiState.today,
                periods = uiState.periods,
                usualPeriodLength = uiState.usualPeriodLength
            )
        }

        // Cycle Status
        CycleStatusCard(
            dayStatus = uiState.dayStatus,
            cycleInfo = uiState.cycleInfo,
            today = uiState.today
        )

        // Log Period Button
        CustomElevatedButton(
            onClick = {
                showPeriodSheet = true
            },
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Pink,
            shadowColor = PinkDark,
            shadowDepth = 4.dp,
            contentColor = Color.White
        ) {
            Text(
                text = if (uiState.ongoing != null) {
                    "Update Period"
                } else {
                    "Log Period"
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    // Period Log Bottom Sheet
    if (showPeriodSheet) {
        PeriodLogBottomSheet(
            initialStart = uiState.ongoing?.startDate,
            editing = uiState.ongoing != null,
            onDismiss = {
                showPeriodSheet = false
            },
            onSavePeriod = { startDate, endDate ->
                viewModel.savePeriod(
                    start = startDate,
                    end = endDate,
                    id = uiState.ongoing?.id
                )

                showPeriodSheet = false
            }
        )
    }
}
