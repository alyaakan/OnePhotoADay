package com.ctis487.onephoto

import com.ctis487.onephoto.retrofit.*
import org.junit.Assert.*
import org.junit.Test

// Checks the real JSON on jsonkeeper (set Constants.JSON_PATH first, needs internet)
class LiveServiceTest {
    private val service = ApiClient.getClient().create(PhotoService::class.java)

    @Test fun parentFromUrl() {
        val parent = requireNotNull(service.getParent().execute().body())
        assertEquals(6, parent.badges.size)
        assertEquals("First Snap", parent.badges.first().title)
        assertTrue(parent.prompts.isNotEmpty())
        for (post in parent.community) {
            assertTrue(post.imageUrl.startsWith("https://"))
        }
    }
}
