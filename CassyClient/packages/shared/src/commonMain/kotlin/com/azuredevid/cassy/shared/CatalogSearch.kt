package com.azuredevid.cassy.shared

/** Matches every query word across catalog fields without changing server order or availability. */
class CatalogSearch(query: String) {
    private val terms = query.trim().lowercase().split(Regex("\\s+")).filter(String::isNotEmpty)

    fun matches(fields: List<String>): Boolean {
        if (terms.isEmpty()) return true
        val normalized = fields.map(String::lowercase)
        return terms.all { term -> normalized.any { field -> term in field } }
    }
}
