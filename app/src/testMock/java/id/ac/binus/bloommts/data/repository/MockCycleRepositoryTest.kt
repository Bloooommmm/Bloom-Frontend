package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationViewModel
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MockCycleRepositoryTest {
    private val repo = MockCycleRepository()
    private val date = LocalDate.of(2024, 1, 1)

    @Test
    fun onboardingAndProfileEditShareOneAccount() {
        assertFalse(requireNotNull(repo.profile.value).onboardingCompleted)
        val setup = PersonalizationViewModel(repo)
        setup.updateNickname("Sky")
        setup.updateHasStartedPeriod(true)
        setup.updateLastPeriodStartDate(date)
        setup.updateUsualPeriodLength(5)
        setup.completeOnboarding()

        val user = requireNotNull(repo.profile.value)
        assertTrue(user.onboardingCompleted)
        assertEquals("Sky", user.nickname)
        assertEquals(date.plusDays(4), repo.periods.value.single().endDate)
        repo.saveProfile(user.copy(nickname = "River"))
        assertEquals("River", repo.profile.value?.nickname)
        assertEquals(1, repo.periods.value.size)
    }

    @Test
    fun periodAndLogCanBeEditedAndDeleted() {
        repo.savePeriod(date, null)
        val id = repo.periods.value.single().id
        repo.savePeriod(date, date.plusDays(2), id)
        assertEquals(date.plusDays(2), repo.periods.value.single().endDate)
        repo.saveLog(DailyLog(date, note = "First"))
        repo.saveLog(DailyLog(date, note = "Updated"))
        assertEquals("Updated", repo.logs.value[date]?.note)
        repo.deleteLog(date)
        repo.deletePeriod(id)
        assertTrue(repo.logs.value.isEmpty())
        assertTrue(repo.periods.value.isEmpty())
        assertNull(repo.profile.value?.lastPeriodStart)
    }
}
