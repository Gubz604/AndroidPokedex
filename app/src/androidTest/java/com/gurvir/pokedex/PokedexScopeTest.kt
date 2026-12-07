package com.gurvir.pokedex

import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

class PokedexScopeTest {

    @Test
    fun includesLastGenFiveIdAndExcludesFirstGenSixId() {
        assertTrue(649 in supportedPokedexIds)
        assertFalse(650 in supportedPokedexIds)
    }

    @Test
    fun includesFirstGenAndExcludesGenZeroId() {
        assertTrue(1 in supportedPokedexIds)
        assertFalse(0 in supportedPokedexIds)
    }
}