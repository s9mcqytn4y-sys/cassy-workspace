import CassyShared

/// Uses the same word matching as Android; never calculates prices or changes availability.
public enum SharedCatalogSearch {
    public static func matches(query: String, fields: [String]) -> Bool {
        CatalogSearch(query: query).matches(fields: fields)
    }
}
