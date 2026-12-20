package com.airtribe.library.search;

public final class BookSearchStrategyFactory {
    public enum SearchField { TITLE, AUTHOR, ISBN }

    private BookSearchStrategyFactory() { }

    public static BookSearchStrategy create(SearchField field) {
        if (field == null) throw new IllegalArgumentException("Search field is required.");
        return switch (field) {
            case TITLE -> new TitleSearchStrategy();
            case AUTHOR -> new AuthorSearchStrategy();
            case ISBN -> new IsbnSearchStrategy();
        };
    }
}
