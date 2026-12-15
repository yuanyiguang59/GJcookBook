package com.example.gjcookbook.data.seed

import org.junit.Assert.assertTrue
import org.junit.Test

class SampleRecipesMultiImageTest {
    @Test
    fun atLeastThreeSamplesHaveMultipleImages() {
        val multi = SampleRecipes.ALL.filter { it.imageRefs.size >= 2 }
        assertTrue(multi.size >= 3)
        assertTrue(SampleRecipes.ALL.first { it.id == "tomato-egg" }.imageRefs.size >= 3)
        assertTrue(SampleRecipes.ALL.first { it.id == "braised-pork" }.imageRefs.size >= 3)
        assertTrue(SampleRecipes.ALL.first { it.id == "mapo-tofu" }.imageRefs.size >= 3)
    }
}
