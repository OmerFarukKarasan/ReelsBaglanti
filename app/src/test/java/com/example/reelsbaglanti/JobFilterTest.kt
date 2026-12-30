package com.example.reelsbaglanti

import org.junit.Assert.assertEquals
import org.junit.Test

class JobFilterTest {
    private val coffee = Job(1, "Kıyı Kahve", "Fincan", "", 4500, "Yeme içme")
    private val run = Job(2, "Rota", "İlk koşu", "", 6200, "Spor")
    private val jobs = listOf(run, coffee)
    private val bids = mapOf(1 to Bid(1, 4200, "Dikey çekim", "Bekliyor"))

    @Test fun turkishCaseAndSpaces() {
        assertEquals(listOf(coffee), filterJobs(jobs, bids, false, " KIYI "))
        assertEquals(listOf(run), filterJobs(jobs, bids, false, "ilk"))
    }

    @Test fun categoryAndOfferMustBothMatch() {
        assertEquals(emptyList<Job>(), filterJobs(jobs, bids, true, "spor"))
        assertEquals(listOf(coffee), filterJobs(jobs, bids, true, "içme"))
    }

    @Test fun blankSearchKeepsOrder() {
        assertEquals(jobs, filterJobs(jobs, bids, false, " "))
    }
}
