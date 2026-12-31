package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.model.Flow
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.data.model.Mood
import id.ac.binus.bloommts.data.model.PeriodRecord
import id.ac.binus.bloommts.data.model.Symptom
import id.ac.binus.bloommts.data.model.UserProfile
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ApiModelsTest {
    private val date = LocalDate.of(2026, 2, 1)

    @Test
    fun datesAreCalendarDaysRegardlessOfDeviceTimeZone() {
        val json = JSONObject().put("id", "p").put("startDate", "2026-02-01T00:00:00.000Z")
            .put("endDate", JSONObject.NULL)
        assertEquals(PeriodRecord("p", date), json.period())
    }

    @Test
    fun profilePayloadDoesNotIncludeIdentityOrCompletion() {
        val user = UserProfile("id", "Sky", "a@example.invalid", date, true, 5, true)
        val data = user.payload()
        assertEquals(
            setOf("nickname", "hasStartedPeriod", "lastPeriodStart", "usualPeriodLength"),
            data.keys().asSequence().toSet()
        )
        assertEquals(
            user,
            data.put("id", user.id).put("email", user.email).put("onboardingCompleted", true)
                .profile()
        )
    }

    @Test
    fun lessonMetadataOverridesSlugAndPreservesTheFirstParagraph() {
        val data = JSONObject().put("slug", "cramps").put("title", "Title").put("id", "1")
            .put("content", "## Heading\nBody").put("category", "MY_CYCLE")
            .put("description", "Summary").put("sourceUrl", "https://example.org/")
        assertEquals(
            LearnArticle(
                id = "1",
                title = "Title",
                category = LearnCategory.MY_CYCLE,
                content = "Heading\nBody",
                sourceUrl = "https://example.org/"
            ),
            data.lesson()
        )
        assertEquals(
            "https://example.org/image.png",
            data.put("imageUrl", "https://example.org/image.png").lesson().imageUrl
        )
        assertNull(data.put("imageUrl", "file:///private").lesson().imageUrl)
        val old = data.put("description", JSONObject.NULL).put("category", "UNKNOWN")
            .put("sourceUrl", "javascript:alert(1)").lesson()
        assertEquals("Heading\nBody", old.content)
        assertEquals("", old.sourceUrl)
        assertEquals(LearnCategory.BODY_FEELINGS, old.category)
    }

    @Test
    fun emptyAndFullLogsRoundTrip() {
        for (log in listOf(
            DailyLog(date), DailyLog(date, Flow.LIGHT),
            DailyLog(date, Flow.MEDIUM, Mood.entries.toSet(), Symptom.entries.toSet(), "test")
        )) {
            assertEquals(log, log.payload().log())
        }
        assertTrue(DailyLog(date, Flow.LIGHT).hasDailyLog)
    }
}
