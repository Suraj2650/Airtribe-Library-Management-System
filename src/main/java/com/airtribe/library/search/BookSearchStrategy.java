package com.airtribe.library.search;

import com.airtribe.library.model.Book;
import java.util.List;

public interface BookSearchStrategy {
    List<Book> search(List<Book> books, String query);
}
