package com.example.myloveapp.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SseParserTest {

    @Test
    fun multipleChunks_deliverTokens() {
        val parser = SseParser()
        val first = parser.feed("data: {\"choices\":[{\"delta\":{\"content\":\"Hello\"}}]}\n")
        val second = parser.feed("data: {\"choices\":[{\"delta\":{\"content\":\" there\"}}]}\n")
        assertEquals(listOf("Hello"), first.filterIsInstance<StreamEvent.Token>().map { it.text })
        assertEquals(listOf(" there"), second.filterIsInstance<StreamEvent.Token>().map { it.text })
    }

    @Test
    fun splitJsonEvent_isBufferedUntilComplete() {
        val parser = SseParser()
        val partial = parser.feed("data: {\"choices\":[{\"delta\":{\"content\":\"Hel")
        assertTrue(partial.isEmpty())
        val complete = parser.feed("lo\"}}]}\n")
        assertEquals(listOf("Hello"), complete.filterIsInstance<StreamEvent.Token>().map { it.text })
    }

    @Test
    fun done_marksCompletion() {
        val parser = SseParser()
        parser.feed("data: {\"choices\":[{\"delta\":{\"content\":\"Hi\"}}]}\n")
        val done = parser.feed("data: [DONE]\n")
        assertTrue(done.contains(StreamEvent.Done))
        assertTrue(parser.sawDone)
    }

    @Test
    fun emptyStream_isNotAToken() {
        val parser = SseParser()
        parser.feed("data: [DONE]\n")
        assertFalse(parser.sawToken)
        assertTrue(parser.sawDone)
    }

    @Test
    fun malformedEvent_isAnError() {
        val parser = SseParser()
        val events = parser.feed("data: not-json\n")
        assertTrue(events.any { it is StreamEvent.Error })
    }
}
