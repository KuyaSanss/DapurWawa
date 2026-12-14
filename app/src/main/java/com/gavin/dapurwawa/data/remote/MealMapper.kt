package com.gavin.dapurwawa.data.remote

import com.gavin.dapurwawa.data.model.Ingredient
import com.gavin.dapurwawa.data.model.Recipe

/** Ubah MealDto (bentuk JSON) menjadi Recipe (model yang dipakai UI). */
fun MealDto.toRecipe(): Recipe {
    // Pasangkan bahan ke-N dengan takaran ke-N
    val pairs = listOf(
        strIngredient1 to strMeasure1,
        strIngredient2 to strMeasure2,
        strIngredient3 to strMeasure3,
        strIngredient4 to strMeasure4,
        strIngredient5 to strMeasure5,
        strIngredient6 to strMeasure6,
        strIngredient7 to strMeasure7,
        strIngredient8 to strMeasure8,
        strIngredient9 to strMeasure9,
        strIngredient10 to strMeasure10,
        strIngredient11 to strMeasure11,
        strIngredient12 to strMeasure12,
        strIngredient13 to strMeasure13,
        strIngredient14 to strMeasure14,
        strIngredient15 to strMeasure15,
        strIngredient16 to strMeasure16,
        strIngredient17 to strMeasure17,
        strIngredient18 to strMeasure18,
        strIngredient19 to strMeasure19,
        strIngredient20 to strMeasure20,
    )

    val ingredients = mutableListOf<Ingredient>()
    for ((name, measure) in pairs) {
        // Bahan yang kosong dilewati (TheMealDB mengisi sisa slot dengan "" atau null)
        if (!name.isNullOrBlank()) {
            ingredients.add(Ingredient(name = name.trim(), measure = measure?.trim() ?: ""))
        }
    }

    return Recipe(
        id = idMeal,
        name = strMeal ?: "",
        category = strCategory ?: "",
        area = strArea ?: "",
        imageUrl = strMealThumb,
        ingredients = ingredients,
        // Langkah memasak dibiarkan satu paragraf panjang dari API
        steps = if (strInstructions.isNullOrBlank()) emptyList() else listOf(strInstructions.trim()),
        videoUrl = if (strYoutube.isNullOrBlank()) null else strYoutube,
    )
}
