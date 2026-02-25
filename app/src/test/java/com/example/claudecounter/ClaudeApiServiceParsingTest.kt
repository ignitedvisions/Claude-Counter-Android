package com.example.claudecounter

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ClaudeApiServiceParsingTest {

    @Test
    fun testParseAllWindowsPresent() {
        val jsonString = """{"five_hour": {"utilization": 25.5, "resets_at": "2026-02-25T12:00:00Z"}, "seven_day": {"utilization": 45.0, "resets_at": "2026-03-04T00:00:00Z"}, "seven_day_sonnet": {"utilization": 10.0, "resets_at": "2026-03-04T00:00:00Z"}}"""
        val json = JSONObject(jsonString)

        val result = ClaudeApiService.parseUsageData(json)

        assertNotNull("five_hour should be parsed", result.fiveHour)
        assertEquals("five_hour utilization", 25.5, result.fiveHour!!.utilization, 0.01)
        assertEquals("five_hour resets_at", "2026-02-25T12:00:00Z", result.fiveHour!!.resetsAt)

        assertNotNull("seven_day should be parsed", result.sevenDay)
        assertEquals("seven_day utilization", 45.0, result.sevenDay!!.utilization, 0.01)
        assertEquals("seven_day resets_at", "2026-03-04T00:00:00Z", result.sevenDay!!.resetsAt)

        assertNotNull("seven_day_sonnet should be parsed", result.sevenDaySonnet)
        assertEquals("seven_day_sonnet utilization", 10.0, result.sevenDaySonnet!!.utilization, 0.01)
        assertEquals("seven_day_sonnet resets_at", "2026-03-04T00:00:00Z", result.sevenDaySonnet!!.resetsAt)
    }

    @Test
    fun testParseMissingSonnetKey() {
        val jsonString = """{"five_hour": {"utilization": 20.0, "resets_at": "2026-02-25T12:00:00Z"}, "seven_day": {"utilization": 55.0, "resets_at": "2026-03-04T00:00:00Z"}}"""
        val json = JSONObject(jsonString)

        val result = ClaudeApiService.parseUsageData(json)

        assertNotNull("five_hour should be parsed", result.fiveHour)
        assertEquals("five_hour utilization", 20.0, result.fiveHour!!.utilization, 0.01)

        assertNotNull("seven_day should be parsed", result.sevenDay)
        assertEquals("seven_day utilization", 55.0, result.sevenDay!!.utilization, 0.01)

        assertNull("seven_day_sonnet should be null when missing", result.sevenDaySonnet)
    }

    @Test
    fun testParseUsedLimitFallback() {
        val jsonString = """{"five_hour": {"used": 25.0, "limit": 100.0, "resets_at": "2026-02-25T12:00:00Z"}}"""
        val json = JSONObject(jsonString)

        val result = ClaudeApiService.parseUsageData(json)

        assertNotNull("five_hour should be parsed with used/limit fallback", result.fiveHour)
        assertEquals("five_hour utilization from used/limit", 25.0, result.fiveHour!!.utilization, 0.01)
        assertEquals("five_hour resets_at", "2026-02-25T12:00:00Z", result.fiveHour!!.resetsAt)
    }

    @Test
    fun testParseMalformedEmptyObject() {
        val jsonString = """{"seven_day_sonnet": {}, "five_hour": {"utilization": 10.0, "resets_at": "2026-02-25T12:00:00Z"}}"""
        val json = JSONObject(jsonString)

        val result = ClaudeApiService.parseUsageData(json)

        assertNull("seven_day_sonnet with empty object should be null", result.sevenDaySonnet)

        assertNotNull("five_hour should still be parsed", result.fiveHour)
        assertEquals("five_hour utilization", 10.0, result.fiveHour!!.utilization, 0.01)
    }
}
