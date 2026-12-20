package com.airtribe.library.model;

import java.util.Objects;

public class Book {
    private final String isbn;
    private String title;
    private String author;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;

    public Book(String title, String author, String isbn, int publicationYear, int copies) {
        this.isbn = requireText(isbn, "ISBN");
        updateDetails(title, author, publicationYear);
        if (copies < 1) {
            throw new IllegalArgumentException("A book must have at least one copy.");
        }
        this.totalCopies = copies;
        this.availableCopies = copies;
    }

    public void updateDetails(String title, String author, int publicationYear) {
        String validatedTitle = requireText(title, "Title");
        String validatedAuthor = requireText(author, "Author");
        if (publicationYear < 0) {
            throw new IllegalArgumentException("Publication year cannot be negative.");
        }
        this.title = validatedTitle;
        this.author = validatedAuthor;
        this.publicationYear = publicationYear;
    }

    public void updateTotalCopies(int newTotal) {
        int borrowedCopies = totalCopies - availableCopies;
        if (newTotal < 1 || newTotal < borrowedCopies) {
            throw new IllegalArgumentException("Total copies cannot be less than borrowed copies or one.");
        }
        totalCopies = newTotal;
        availableCopies = newTotal - borrowedCopies;
    }

    public void checkoutCopy() {
        if (availableCopies == 0) {
            throw new IllegalStateException("No available copies for ISBN: " + isbn);
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies are already in the inventory.");
        }
        availableCopies++;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return value.trim();
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getBorrowedCopies() { return totalCopies - availableCopies; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Book book)) return false;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() { return Objects.hash(isbn); }

    @Override
    public String toString() {
        return "Book{title='" + title + "', author='" + author + "', isbn='" + isbn
                + "', publicationYear=" + publicationYear + ", availableCopies=" + availableCopies
                + ", totalCopies=" + totalCopies + "}";
    }
}
