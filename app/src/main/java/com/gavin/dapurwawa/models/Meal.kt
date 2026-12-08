package com.gavin.dapurwawa.models

data class Meal(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val thumbnailUrl: String,
    val instructions: String,
    val tools: List<String>
)

fun MealDto.toDomain(tools: List<String>): Meal = Meal(
    id = idMeal,
    name = strMeal,
    category = strCategory?.takeIf { it.isNotBlank() } ?: "General",
    area = strArea?.takeIf { it.isNotBlank() } ?: "Global",
    thumbnailUrl = strMealThumb.orEmpty(),
    instructions = strInstructions.orEmpty(),
    tools = tools
)
