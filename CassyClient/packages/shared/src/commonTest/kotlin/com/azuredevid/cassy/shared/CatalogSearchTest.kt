package com.azuredevid.cassy.shared

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CatalogSearchTest {
    @Test fun matchesWordsAcrossNameVariantAndSku() {
        assertTrue(CatalogSearch("  LATTE\tbesar  ").matches(listOf("Kopi latte", "Besar", "LAT-02")))
        assertTrue(CatalogSearch("lat-02 kopi").matches(listOf("Kopi latte", "Besar", "LAT-02")))
    }

    @Test fun requiresEveryWord() {
        assertFalse(CatalogSearch("latte oat").matches(listOf("Kopi latte", "Susu sapi")))
        assertFalse(CatalogSearch("kopi").matches(emptyList()))
    }

    @Test fun blankQueryKeepsAllProducts() {
        assertTrue(CatalogSearch(" \n ").matches(emptyList()))
    }
}
