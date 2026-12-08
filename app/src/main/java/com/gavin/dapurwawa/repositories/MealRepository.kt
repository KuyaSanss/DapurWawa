package com.gavin.dapurwawa.repositories

import com.gavin.dapurwawa.models.Meal
import com.gavin.dapurwawa.models.MealDto
import com.gavin.dapurwawa.models.toDomain
import com.gavin.dapurwawa.services.MealService
import kotlinx.coroutines.CancellationException

data class MealFetchResult(
    val meal: Meal,
    val isFromFallback: Boolean = false
)

class MealRepository(private val api: MealService) {
    private var fallbackIndex = 0

    suspend fun getRandomMeal(excludeId: String? = null): MealFetchResult {
        return try {
            val dto = api.getRandomMeal().meals?.firstOrNull()
                ?: return MealFetchResult(nextFallbackMeal(excludeId), isFromFallback = true)
            MealFetchResult(dto.toDomain(resolveCookingTools(dto)), isFromFallback = false)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            MealFetchResult(nextFallbackMeal(excludeId), isFromFallback = true)
        }
    }

    fun resolveCookingTools(meal: MealDto): List<String> {
        if (meal.idMeal == "52795" || meal.strMeal.equals("Chicken Handi", ignoreCase = true)) {
            return listOf("Kompor", "Teflon/Wajan")
        }

        val text = "${meal.strCategory.orEmpty()} ${meal.strInstructions.orEmpty()}".lowercase()
        val tools = linkedSetOf<String>()

        when {
            listOf("rice", "risotto", "steamed").any { it in text } -> {
                tools.add("Rice cooker")
                tools.add("Kompor")
            }
            listOf("soup", "boil", "simmer", "broth", "pasta", "noodle", "ramen", "stew").any { it in text } -> {
                tools.add("Kompor")
                tools.add("Panci")
            }
            listOf("microwave", "reheat").any { it in text } -> {
                tools.add("Microwave")
                tools.add("Teflon/Wajan")
            }
            listOf("fry", "pan", "skillet", "wok", "saute", "sear", "omelette").any { it in text } -> {
                tools.add("Kompor")
                tools.add("Teflon/Wajan")
            }
            else -> {
                tools.add("Kompor")
                tools.add(
                    when (meal.strCategory?.lowercase()) {
                        "dessert", "breakfast" -> "Teflon/Wajan"
                        "seafood", "vegetarian", "vegan" -> "Panci"
                        "side", "starter" -> "Microwave"
                        else -> "Teflon/Wajan"
                    }
                )
            }
        }

        return tools.take(2)
    }

    fun getFallbackMeals(): List<Meal> = fallbackMeals

    private fun nextFallbackMeal(excludeId: String?): Meal {
        val candidates = if (excludeId != null && fallbackMeals.size > 1) {
            fallbackMeals.filterNot { it.id == excludeId }
        } else {
            fallbackMeals
        }
        val meal = candidates[fallbackIndex % candidates.size]
        fallbackIndex = (fallbackIndex + 1) % fallbackMeals.size
        return meal
    }

    companion object {
        private val fallbackMeals = listOf(
            Meal(
                id = "52795",
                name = "Chicken Handi",
                category = "Chicken",
                area = "Indian",
                thumbnailUrl = "https://www.themealdb.com/images/media/meals/wyxwsp1486979827.jpg",
                instructions = "Tumis bumbu, masukkan potongan ayam, masak perlahan hingga bumbu meresap.",
                tools = listOf("Kompor", "Teflon/Wajan")
            ),
            Meal(
                id = "52955",
                name = "Egg Drop Soup",
                category = "Vegetarian",
                area = "Chinese",
                thumbnailUrl = "https://www.themealdb.com/images/media/meals/1529446137.jpg",
                instructions = "Didihkan kaldu di panci, tuang kocokan telur perlahan sambil diaduk.",
                tools = listOf("Kompor", "Panci")
            ),
            Meal(
                id = "52772",
                name = "Teriyaki Chicken Casserole",
                category = "Chicken",
                area = "Japanese",
                thumbnailUrl = "https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg",
                instructions = "Masak ayam dengan saus teriyaki, sajikan bersama nasi hangat.",
                tools = listOf("Rice cooker", "Teflon/Wajan")
            ),
            Meal(
                id = "52952",
                name = "Beef Lo Mein",
                category = "Beef",
                area = "Chinese",
                thumbnailUrl = "https://www.themealdb.com/images/media/meals/1529444830.jpg",
                instructions = "Rebus mi lalu tumis bersama irisan daging sapi dan sayuran.",
                tools = listOf("Kompor", "Teflon/Wajan")
            ),
            Meal(
                id = "52867",
                name = "Vegetarian Chilli",
                category = "Vegetarian",
                area = "British",
                thumbnailUrl = "https://www.themealdb.com/images/media/meals/wqurxy1511453156.jpg",
                instructions = "Hangatkan kacang merah dan saus tomat berbumbu hingga mengental.",
                tools = listOf("Panci", "Microwave")
            )
        )
    }
}
