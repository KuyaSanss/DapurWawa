package com.gavin.dapurwawa.repositories

import com.gavin.dapurwawa.models.MealDto
import com.gavin.dapurwawa.services.ApiClient
import com.gavin.dapurwawa.services.MealService
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MealRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: MealRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val service = ApiClient.createRetrofit(server.url("/").toString()).create(MealService::class.java)
        repository = MealRepository(service)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `getRandomMeal parses TheMealDB response and maps cooking tools`() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "meals": [
                    {
                      "idMeal": "52795",
                      "strMeal": "Chicken Handi",
                      "strCategory": "Chicken",
                      "strArea": "Indian",
                      "strInstructions": "Cook chicken in a pan.",
                      "strMealThumb": "https://www.themealdb.com/images/media/meals/wyxwsp1486979827.jpg"
                    }
                  ]
                }
                """.trimIndent()
            )
        )

        val result = repository.getRandomMeal()
        val request = server.takeRequest()

        assertEquals("GET", request.method)
        assertEquals("/random.php", request.path)
        assertFalse(result.isFromFallback)
        assertEquals("52795", result.meal.id)
        assertEquals("Chicken Handi", result.meal.name)
        assertEquals("Chicken", result.meal.category)
        assertEquals("Indian", result.meal.area)
        assertEquals(listOf("Kompor", "Teflon/Wajan"), result.meal.tools)
    }

    @Test
    fun `getRandomMeal falls back to local recipes when API fails`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500))

        val first = repository.getRandomMeal()
        assertTrue(first.isFromFallback)
        assertEquals("Chicken Handi", first.meal.name)
        assertEquals(listOf("Kompor", "Teflon/Wajan"), first.meal.tools)

        server.enqueue(MockResponse().setResponseCode(500))
        val second = repository.getRandomMeal(excludeId = first.meal.id)
        assertTrue(second.isFromFallback)
        assertNotEquals(first.meal.id, second.meal.id)
    }

    @Test
    fun `resolveCookingTools maps soup and rice recipes to kos-friendly tools`() {
        val soupMeal = MealDto(
            idMeal = "1",
            strMeal = "Simple Soup",
            strCategory = "Starter",
            strInstructions = "Boil broth and simmer noodles in a pot."
        )
        val riceMeal = MealDto(
            idMeal = "2",
            strMeal = "Garlic Rice",
            strCategory = "Side",
            strInstructions = "Steam rice until fluffy."
        )

        assertEquals(listOf("Kompor", "Panci"), repository.resolveCookingTools(soupMeal))
        assertEquals(listOf("Rice cooker", "Kompor"), repository.resolveCookingTools(riceMeal))
    }
}
