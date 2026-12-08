package com.gavin.dapurwawa.data.remote

import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.model.Ingredient
import com.gavin.dapurwawa.data.model.Recipe
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@Serializable
data class MealsResponse(
    val meals: List<JsonObject>? = null,
)

interface MealDbApi {
    @GET("lookup.php")
    suspend fun lookup(@Query("i") id: String): MealsResponse

    @GET("random.php")
    suspend fun random(): MealsResponse

    companion object {
        private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

        fun create(): MealDbApi {
            val json = Json { ignoreUnknownKeys = true }
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(MealDbApi::class.java)
        }
    }
}

fun JsonObject.toRecipe(): Recipe {
    fun field(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

    val instructions = field("strInstructions").orEmpty()
    return Recipe(
        id = field("idMeal").orEmpty(),
        name = field("strMeal") ?: "Tanpa nama",
        imageUrl = field("strMealThumb"),
        category = field("strCategory").orEmpty(),
        area = field("strArea").orEmpty(),
        ingredients = (1..20).mapNotNull { i ->
            field("strIngredient$i")?.let { Ingredient(it, field("strMeasure$i").orEmpty()) }
        },
        steps = splitSteps(instructions),
        tools = guessTools(instructions),
        videoUrl = field("strYoutube"),
    )
}

private val stepLabel = Regex("""^(step\s*)?\d+[.):]?$""", RegexOption.IGNORE_CASE)
private val leadingNumber = Regex("""^(step\s*)?\d+[.):]\s*""", RegexOption.IGNORE_CASE)

fun splitSteps(instructions: String): List<String> {
    val lines = instructions.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !stepLabel.matches(it) }
        .map { it.replace(leadingNumber, "") }
    if (lines.size >= 3) return lines
    return instructions.replace("\n", " ")
        .split(Regex("""(?<=[.!?])\s+"""))
        .map { it.trim() }
        .filter { it.length > 2 }
}

fun guessTools(instructions: String): List<String> {
    val text = instructions.lowercase()
    val tools = linkedSetOf<String>()
    if (listOf("fry", "pan", "wok", "saute", "sauté", "skillet", "brown").any { it in text }) tools += CookingTools.TEFLON
    if (listOf("boil", "simmer", "saucepan", "pot", "stock").any { it in text }) tools += CookingTools.PANCI
    if (listOf("oven", "bake", "roast", "grill").any { it in text }) tools += CookingTools.OVEN
    if ("microwave" in text) tools += CookingTools.MICROWAVE
    if ("rice cooker" in text) tools += CookingTools.RICE_COOKER
    if (tools.isEmpty() || CookingTools.TEFLON in tools || CookingTools.PANCI in tools) {
        tools.add(CookingTools.KOMPOR)
    }
    return CookingTools.DEFAULTS.filter { it in tools }
}
