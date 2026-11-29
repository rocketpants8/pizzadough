package com.rrp.pizzadough.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeFileTest {
    @Test
    fun roundTripKeepsRecipeNumbersAndDropsPanelState() {
        val recipe = Defaults.recipe.copy(
            ballCount = 2,
            ballWeightGrams = 280.0,
            hydrationPercent = 65.0,
            saltPercent = 3.0,
            yeastType = YeastType.FRESH,
            usePreferment = false,
            prefermentType = PrefermentType.POOLISH,
            prefermentFlourPercent = 30.0,
            prefermentHydrationPercent = 100.0,
            prefermentHours = 12.0,
            prefermentTempC = 20.0,
            finalHours = 6.0,
            finalTempC = 22.0,
            yeastOverridePercent = 0.15,
            prefermentYeastOverridePercent = 0.02,
            recipeExpanded = true,
        )

        val decoded = RecipeFile.decode(RecipeFile.encode(recipe))

        assertEquals(RecipeFileResult.Success(recipe.copy(recipeExpanded = false)), decoded)
    }

    @Test
    fun encodedFileOmitsPanelState() {
        val encoded = RecipeFile.encode(Defaults.recipe.copy(recipeExpanded = true))

        assertFalse(encoded.contains("recipeExpanded"))
    }

    @Test
    fun nullYeastOverridesRoundTrip() {
        val recipe = Defaults.recipe.copy(
            yeastOverridePercent = null,
            prefermentYeastOverridePercent = null,
        )

        assertEquals(
            RecipeFileResult.Success(recipe),
            RecipeFile.decode(RecipeFile.encode(recipe)),
        )
    }

    @Test
    fun garbageIsNotARecipe() {
        val decoded = RecipeFile.decode("not json")

        assertEquals(
            RecipeFileResult.Failure("This file isn't a pizza dough recipe."),
            decoded,
        )
    }

    @Test
    fun newerFormatIsRefused() {
        val encoded = RecipeFile.encode(Defaults.recipe).replace("\"format\": 1", "\"format\": 2")

        assertEquals(
            RecipeFileResult.Failure("This recipe needs a newer version of the app."),
            RecipeFile.decode(encoded),
        )
    }

    @Test
    fun unknownYeastIsNotARecipe() {
        val encoded = RecipeFile.encode(Defaults.recipe).replace("\"IDY\"", "\"SOURDOUGH\"")

        assertEquals(
            RecipeFileResult.Failure("This file isn't a pizza dough recipe."),
            RecipeFile.decode(encoded),
        )
    }

    @Test
    fun invalidAmountsAreRefusedWithTheValidatorMessage() {
        val encoded = RecipeFile.encode(Defaults.recipe).replace("\"ballCount\": 6", "\"ballCount\": 0")
        val decoded = RecipeFile.decode(encoded)

        assertTrue(decoded is RecipeFileResult.Failure)
        assertEquals("Need at least 1 dough ball", (decoded as RecipeFileResult.Failure).message)
    }
}
