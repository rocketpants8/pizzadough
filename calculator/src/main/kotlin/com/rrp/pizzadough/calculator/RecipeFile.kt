package com.rrp.pizzadough.calculator

import org.json.JSONException
import org.json.JSONObject

sealed class RecipeFileResult {
    data class Success(val recipe: Recipe) : RecipeFileResult()
    data class Failure(val message: String) : RecipeFileResult()
}

object RecipeFile {
    const val FORMAT: Int = 1
    private const val NOT_A_RECIPE = "This file isn't a pizza dough recipe."
    private const val NEWER_APP = "This recipe needs a newer version of the app."

    fun encode(recipe: Recipe): String {
        val json = JSONObject()
        json.put("format", FORMAT)
        json.put("ballCount", recipe.ballCount)
        json.put("ballWeightGrams", recipe.ballWeightGrams)
        json.put("hydrationPercent", recipe.hydrationPercent)
        json.put("saltPercent", recipe.saltPercent)
        json.put("yeastType", recipe.yeastType.name)
        json.put("usePreferment", recipe.usePreferment)
        json.put("prefermentType", recipe.prefermentType.name)
        json.put("prefermentFlourPercent", recipe.prefermentFlourPercent)
        json.put("prefermentHydrationPercent", recipe.prefermentHydrationPercent)
        json.put("prefermentHours", recipe.prefermentHours)
        json.put("prefermentTempC", recipe.prefermentTempC)
        json.put("finalHours", recipe.finalHours)
        json.put("finalTempC", recipe.finalTempC)
        putNullable(json, "yeastOverridePercent", recipe.yeastOverridePercent)
        putNullable(json, "prefermentYeastOverridePercent", recipe.prefermentYeastOverridePercent)
        return json.toString(2)
    }

    fun decode(text: String): RecipeFileResult {
        val json = try {
            JSONObject(text)
        } catch (_: JSONException) {
            return RecipeFileResult.Failure(NOT_A_RECIPE)
        }
        if (!json.has("format")) return RecipeFileResult.Failure(NOT_A_RECIPE)
        val format = try {
            json.getInt("format")
        } catch (_: JSONException) {
            return RecipeFileResult.Failure(NOT_A_RECIPE)
        }
        if (format > FORMAT) return RecipeFileResult.Failure(NEWER_APP)
        if (format != FORMAT) return RecipeFileResult.Failure(NOT_A_RECIPE)

        val recipe = try {
            val yeastType = YeastType.entries.find { it.name == json.getString("yeastType") }
                ?: return RecipeFileResult.Failure(NOT_A_RECIPE)
            val prefermentType = PrefermentType.entries.find { it.name == json.getString("prefermentType") }
                ?: return RecipeFileResult.Failure(NOT_A_RECIPE)
            Recipe(
                ballCount = json.getInt("ballCount"),
                ballWeightGrams = json.getDouble("ballWeightGrams"),
                hydrationPercent = json.getDouble("hydrationPercent"),
                saltPercent = json.getDouble("saltPercent"),
                yeastType = yeastType,
                usePreferment = json.getBoolean("usePreferment"),
                prefermentType = prefermentType,
                prefermentFlourPercent = json.getDouble("prefermentFlourPercent"),
                prefermentHydrationPercent = json.getDouble("prefermentHydrationPercent"),
                prefermentHours = json.getDouble("prefermentHours"),
                prefermentTempC = json.getDouble("prefermentTempC"),
                finalHours = json.getDouble("finalHours"),
                finalTempC = json.getDouble("finalTempC"),
                yeastOverridePercent = optionalDouble(json, "yeastOverridePercent"),
                prefermentYeastOverridePercent = optionalDouble(json, "prefermentYeastOverridePercent"),
                recipeExpanded = false,
            )
        } catch (_: JSONException) {
            return RecipeFileResult.Failure(NOT_A_RECIPE)
        }

        val errors = RecipeValidator.validate(recipe)
        if (errors.isNotEmpty()) return RecipeFileResult.Failure(errors.first().message)
        return RecipeFileResult.Success(recipe)
    }

    private fun putNullable(json: JSONObject, key: String, value: Double?) {
        if (value == null) json.put(key, JSONObject.NULL) else json.put(key, value)
    }

    private fun optionalDouble(json: JSONObject, key: String): Double? {
        if (!json.has(key) || json.isNull(key)) return null
        return json.getDouble(key)
    }
}
