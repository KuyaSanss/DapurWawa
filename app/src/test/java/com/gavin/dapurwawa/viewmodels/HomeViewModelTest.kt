package com.gavin.dapurwawa.viewmodels

import com.gavin.dapurwawa.models.MealDto
import com.gavin.dapurwawa.models.MealResponseDto
import com.gavin.dapurwawa.repositories.MealRepository
import com.gavin.dapurwawa.services.MealService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private lateinit var api: FakeMealService
    private lateinit var repository: MealRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        api = FakeMealService()
        repository = MealRepository(api)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads daily random recipe and starts with empty recently viewed list`() {
        val viewModel = HomeViewModel(repository)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("Chicken Handi", state.dailyRecipe?.name)
        assertEquals(listOf("Kompor", "Teflon/Wajan"), state.dailyRecipe?.tools)
        assertTrue(state.recentlyViewed.isEmpty())
    }

    @Test
    fun `loadRandomRecipe cancels stale pending request and keeps latest recipe`() {
        val firstGate = CompletableDeferred<Unit>()
        val secondGate = CompletableDeferred<Unit>()
        api.gates.addAll(listOf(firstGate, secondGate))
        api.responses.addAll(
            listOf(
                MealDto("1", "First Meal", "Chicken", "Indian", "Fry", "thumb1"),
                MealDto("2", "Second Meal", "Beef", "Chinese", "Boil", "thumb2")
            )
        )

        val viewModel = HomeViewModel(repository, autoLoad = false)
        viewModel.loadRandomRecipe()
        assertTrue(viewModel.uiState.value.isLoading)

        viewModel.loadRandomRecipe()
        assertTrue(api.firstCancelled)
        assertTrue(viewModel.uiState.value.isLoading)

        firstGate.complete(Unit)
        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.dailyRecipe)

        secondGate.complete(Unit)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Second Meal", viewModel.uiState.value.dailyRecipe?.name)
    }

    @Test
    fun `onViewRecipe adds to top without duplicates and caps at 10 items`() {
        val viewModel = HomeViewModel(repository, autoLoad = false)

        for (index in 1..12) {
            api.responses.add(
                MealDto(
                    idMeal = "$index",
                    strMeal = "Meal $index",
                    strCategory = "Chicken",
                    strArea = "Indonesian",
                    strInstructions = "Cook in pan"
                )
            )
            viewModel.loadRandomRecipe()
            viewModel.onViewRecipe()
        }

        val afterTwelve = viewModel.uiState.value.recentlyViewed
        assertEquals(10, afterTwelve.size)
        assertEquals("12", afterTwelve.first().id)
        assertEquals("3", afterTwelve.last().id)

        // Viewing an existing recipe moves it to the top without duplicating
        val existing = afterTwelve.last()
        viewModel.onViewRecipe(existing)
        val reordered = viewModel.uiState.value.recentlyViewed
        assertEquals(10, reordered.size)
        assertEquals(existing.id, reordered.first().id)
        assertEquals(1, reordered.count { it.id == existing.id })
    }

    private class FakeMealService : MealService {
        val responses = ArrayDeque<MealDto>()
        val gates = ArrayDeque<CompletableDeferred<Unit>>()
        var firstCancelled = false

        override suspend fun getRandomMeal(): MealResponseDto {
            val gate = gates.removeFirstOrNull()
            val dto = responses.removeFirstOrNull() ?: MealDto(
                idMeal = "52795",
                strMeal = "Chicken Handi",
                strCategory = "Chicken",
                strArea = "Indian",
                strInstructions = "Cook chicken in pan.",
                strMealThumb = "https://www.themealdb.com/images/media/meals/wyxwsp1486979827.jpg"
            )
            if (gate != null) {
                try {
                    gate.await()
                } catch (e: CancellationException) {
                    firstCancelled = true
                    throw e
                }
            }
            return MealResponseDto(meals = listOf(dto))
        }
    }
}
