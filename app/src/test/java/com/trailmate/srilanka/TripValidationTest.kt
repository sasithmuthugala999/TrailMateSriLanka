package com.trailmate.srilanka

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripValidationTest {
    private fun validBudget(value: String): Boolean = value.toDoubleOrNull()?.let { it >= 0 } ?: false
    private fun validTrip(title: String, destination: String, start: String, end: String, budget: String): Boolean =
        title.isNotBlank() && destination.isNotBlank() && start.isNotBlank() && end.isNotBlank() && end >= start && validBudget(budget)

    @Test fun rejectsBlankTripFields() { assertFalse(validTrip("", "Ella", "2026-11-01", "2026-11-03", "10000")) }
    @Test fun rejectsNegativeBudget() { assertFalse(validTrip("Weekend", "Ella", "2026-11-01", "2026-11-03", "-1")) }
    @Test fun rejectsEndDateBeforeStartDate() { assertFalse(validTrip("Weekend", "Ella", "2026-11-03", "2026-11-01", "10000")) }
    @Test fun acceptsValidTrip() { assertTrue(validTrip("Weekend", "Ella", "2026-11-01", "2026-11-03", "10000")) }
}
