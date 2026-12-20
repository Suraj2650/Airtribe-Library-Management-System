package com.airtribe.library.search;

import com.airtribe.library.model.Book;
import java.util.List;
import java.util.Locale;

public class AuthorSearchStrategy implements BookSearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        String value = query.toLowerCase(Locale.ROOT);
        return books.stream().filter(book -> book.getAuthor().toLowerCase(Locale.ROOT).contains(value)).toList();
    }
}
