package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.model.PeriodRecord
import id.ac.binus.bloommts.data.model.UserProfile
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MockCycleRepository : CycleRepository {
    private val current = MutableStateFlow<UserProfile?>(
        UserProfile(
            id = UUID.randomUUID().toString(),
            nickname = "",
            email = "demo@example.com"
        )
    )
    private val records = MutableStateFlow<List<PeriodRecord>>(emptyList())
    private val daily = MutableStateFlow<Map<LocalDate, DailyLog>>(emptyMap())

    override val profile = current.asStateFlow()
    override val periods = records.asStateFlow()
    override val logs = daily.asStateFlow()

    override fun saveProfile(profile: UserProfile) {
        if (current.value?.onboardingCompleted == false && profile.hasStartedPeriod == true) {
            profile.lastPeriodStart?.let { start ->
                val end = profile.usualPeriodLength?.let { length ->
                    start.plusDays(length.toLong() - 1).takeIf { !it.isAfter(LocalDate.now()) }
                }
                savePeriod(start, end)
            }
        }
        current.value = profile.copy(onboardingCompleted = true)
    }

    override fun savePeriod(start: LocalDate, end: LocalDate?, id: String?) {
        val record = PeriodRecord(id ?: UUID.randomUUID().toString(), start, end)
        records.update { list -> list.filterNot { it.id == record.id } + record }
        updateLastStart()
    }

    override fun deletePeriod(id: String) {
        records.update { list -> list.filterNot { it.id == id } }
        updateLastStart()
    }

    private fun updateLastStart() {
        val latest = records.value.maxOfOrNull { it.startDate }
        current.update { it?.copy(lastPeriodStart = latest) }
    }

    override fun saveLog(log: DailyLog) {
        daily.update { it + (log.date to log) }
    }

    override fun deleteLog(date: LocalDate) {
        daily.update { it - date }
    }
}
