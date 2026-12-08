package com.gavin.dapurwawa.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Ingredient(
    val name: String,
    val measure: String = "",
)

@Serializable
data class Recipe(
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val category: String = "",
    val area: String = "",
    val cookTimeMinutes: Int? = null,
    val servings: Int? = null,
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<String> = emptyList(),
    val tools: List<String> = emptyList(),
    val videoUrl: String? = null,
    val isUserRecipe: Boolean = false,
    val isPublic: Boolean = true,
) {
    val needsOven: Boolean get() = CookingTools.OVEN in tools
}

@Serializable
data class UserProfile(
    val name: String = "Wawa Putri",
    val bio: String = "Mahasiswa kos, baru belajar masak",
) {
    val initials: String
        get() = name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "?" }
}

object CookingTools {
    const val KOMPOR = "Kompor"
    const val RICE_COOKER = "Rice cooker"
    const val MICROWAVE = "Microwave"
    const val OVEN = "Oven"
    const val TEFLON = "Teflon/Wajan"
    const val PANCI = "Panci"

    val DEFAULTS = listOf(KOMPOR, RICE_COOKER, MICROWAVE, OVEN, TEFLON, PANCI)
}

object RecipeCategories {
    val ALL = listOf(
        "Breakfast", "Chicken", "Beef", "Seafood", "Vegetarian", "Vegan",
        "Pasta", "Side", "Starter", "Dessert", "Miscellaneous",
    )
}
