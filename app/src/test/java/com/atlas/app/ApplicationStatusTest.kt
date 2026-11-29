package com.atlas.app

import com.atlas.app.domain.model.ApplicationStatus
import com.atlas.app.domain.model.Governorate
import org.junit.Assert.assertEquals
import org.junit.Test

class ApplicationStatusTest {

    @Test
    fun parsesKnownStatuses() {
        assertEquals(ApplicationStatus.UNDER_REVIEW, ApplicationStatus.fromApi("under_review"))
        assertEquals(ApplicationStatus.UNDER_REVIEW, ApplicationStatus.fromApi("Under Review"))
        assertEquals(ApplicationStatus.APPROVED, ApplicationStatus.fromApi("approved"))
        assertEquals(ApplicationStatus.UNKNOWN, ApplicationStatus.fromApi(null))
        assertEquals(ApplicationStatus.UNKNOWN, ApplicationStatus.fromApi("whatever"))
    }

    @Test
    fun governorateApiValuesAreOneBased() {
        assertEquals(1, Governorate.AMMAN.apiValue)
        assertEquals(12, Governorate.MAFRAQ.apiValue)
    }
}
