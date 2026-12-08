package com.gavin.dapurwawa.data.model

/**
 * Alat masak. TheMealDB tidak menyediakan data ini, jadi hanya resep yang
 * di-upload user (lewat fitur Account, nanti via backend) yang bisa mengisinya.
 */
enum class CookingTool(val label: String) {
    STOVE("Stove"),
    PAN("Frying pan/Wok"),
    POT("Pot"),
    RICE_COOKER("Rice cooker"),
    MICROWAVE("Microwave"),
    OVEN("Oven"),
}

/** Satu bahan: nama + takaran mentah dari API (strIngredientN + strMeasureN). */
data class Ingredient(
    val name: String,
    val measure: String,
)

/** Model resep, field-nya mengikuti respons TheMealDB `lookup.php?i=<id>`. */
data class Recipe(
    val id: String,              // idMeal
    val name: String,            // strMeal
    val category: String,        // strCategory
    val area: String,            // strArea
    val imageUrl: String,        // strMealThumb
    val ingredients: List<Ingredient>,
    val instructions: String,    // strInstructions (satu paragraf panjang, apa adanya)
    val videoUrl: String?,       // strYoutube (null kalau kosong)
    val tools: Set<CookingTool> = emptySet(), // kosong = resep tidak mencantumkan alat
)
