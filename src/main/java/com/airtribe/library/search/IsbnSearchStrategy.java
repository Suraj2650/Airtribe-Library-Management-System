package com.airtribe.library.search;

import com.airtribe.library.model.Book;
import java.util.List;

public class IsbnSearchStrategy implements BookSearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        return books.stream().filter(book -> book.getIsbn().equalsIgnoreCase(query.trim())).toList();
    }
}
