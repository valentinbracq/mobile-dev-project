package com.example.seriestrack.data

import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.remote.RetrofitInstance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Parsing des réponses de l'API enregistrées dans src/test/resources
class JsonParsingTest {

    private val gson = RetrofitInstance.gson

    private fun read(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource(name)) { "$name introuvable" }.readText()

    @Test
    fun `most-popular - pagination et series`() {
        val response = gson.fromJson(read("popular.json"), ShowListResponse::class.java)
        assertEquals(1, response.page)
        assertTrue((response.pages ?: 0) > 1)
        val first = response.tvShows!!.first()
        assertEquals("the-flash", first.permalink)
        assertNull(first.endDate)
        assertNotNull(first.imageThumbnailPath)
    }

    @Test
    fun `search sans resultat - pages vaut 0`() {
        val response = gson.fromJson(read("empty.json"), ShowListResponse::class.java)
        assertEquals(0, response.pages)
        assertTrue(response.tvShows!!.isEmpty())
    }

    @Test
    fun `show-details - fiche complete`() {
        val show = gson.fromJson(read("details.json"), ShowDetailsResponse::class.java).tvShow!!
        assertEquals("Arrow", show.name)
        assertEquals(60, show.runtime)
        assertEquals("9.1052", show.rating)
        assertTrue(show.genres!!.contains("Action"))
        assertTrue(show.episodes!!.isNotEmpty())
        assertNull(show.countdown)
    }

    @Test
    fun `show-details introuvable - tvShow est un tableau vide`() {
        val response = gson.fromJson(read("notfound.json"), ShowDetailsResponse::class.java)
        assertNull(response.tvShow)
    }

    @Test
    fun `rating peut arriver sous forme de nombre`() {
        val json = """{"tvShow":{"id":1,"name":"X","rating":0,"countdown":
            {"season":2,"episode":13,"name":"Episode 13","air_date":"2026-12-26 09:25:00"}}}"""
        val show = gson.fromJson(json, ShowDetailsResponse::class.java).tvShow!!
        assertEquals("0", show.rating)
        assertEquals(13, show.countdown!!.episode)
    }
}
