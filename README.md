# Library Management System — Low-Level Design

A Java implementation of the Airtribe Library Management System assignment. It covers the required book management, patron management, lending process, and inventory tracking features. The assignment note says not to add persistence, databases, or external APIs at this stage, so all data is held in memory using Java collections.

## Requirements covered

| Assignment requirement | Implementation |
|---|---|
| Book class with title, author, ISBN, publication year | `model/Book.java` |
| Add, remove, update books | `LibraryService.addBook`, `removeBook`, `updateBook` |
| Search by title, author, or ISBN | Strategy implementations in `search/` and `BookSearchStrategyFactory` |
| Patron class for library members | `model/Patron.java`, extending the abstract `model/LibraryMember.java` |
| Add patrons and update their information | `LibraryService.addPatron`, `updatePatron` |
| Track patron borrowing history | `Patron.borrowingHistory` and `LibraryService.getBorrowingHistory` |
| Book checkout and return | `LibraryService.checkoutBook`, `returnBook` |
| Track available and borrowed books | Copy counts in `Book`; inventory queries in `LibraryService` |
| OOP, SOLID, and design patterns | Encapsulated domain models, service boundary, interfaces, Strategy, Factory, Observer |
| Java collections | `Map`, `List`, and immutable list views |
| Logging framework | SLF4J API with Logback implementation |

## Design patterns

1. **Strategy** — `BookSearchStrategy` defines the search contract. Title, author, and ISBN searches are separate strategies.
2. **Factory** — `BookSearchStrategyFactory` selects and creates the required search strategy from the requested search field.
3. **Observer** — `LibraryEventListener` receives library events. `LoggingLibraryEventListener` is a listener that logs book, patron, checkout, and return events.

## Class diagram

```mermaid
classDiagram
    class Book {
      -String isbn
      -String title
      -String author
      -int publicationYear
      -int totalCopies
      -int availableCopies
      +updateDetails(title, author, publicationYear)
      +updateTotalCopies(newTotal)
      +checkoutCopy()
      +returnCopy()
    }
    class LibraryMember {
      <<abstract>>
      -String id
      -String name
      +getMemberType()* String
    }
    class Patron {
      -String email
      -List~Loan~ borrowingHistory
      +updateInformation(name, email)
      +addLoanToHistory(loan)
      +getMemberType() String
    }
    LibraryMember <|-- Patron
    class Loan {
      -String id
      -String bookIsbn
      -String patronId
      -LocalDateTime checkoutDate
      -LocalDateTime returnDate
      +markReturned()
      +isReturned() boolean
    }
    class LibraryService {
      -Map~String,Book~ booksByIsbn
      -Map~String,Patron~ patronsById
      -Map~String,Loan~ loansById
      -List~LibraryEventListener~ listeners
      +addBook(book)
      +updateBook(isbn, title, author, year, copies)
      +removeBook(isbn)
      +searchBooks(field, query)
      +addPatron(patron)
      +updatePatron(id, name, email)
      +checkoutBook(isbn, patronId) Loan
      +returnBook(loanId)
      +getBorrowingHistory(patronId) List~Loan~
      +getAvailableBooks() List~Book~
      +getBorrowedBooks() List~Book~
    }
    class BookSearchStrategy {
      <<interface>>
      +search(books, query) List~Book~
    }
    class TitleSearchStrategy
    class AuthorSearchStrategy
    class IsbnSearchStrategy
    class BookSearchStrategyFactory
    class LibraryEventListener {
      <<interface>>
      +onLibraryEvent(event)
    }
    class LoggingLibraryEventListener

    Patron "1" --> "many" Loan : borrowing history
    LibraryService "1" o-- "many" Book
    LibraryService "1" o-- "many" Patron
    LibraryService "1" o-- "many" Loan
    BookSearchStrategy <|.. TitleSearchStrategy
    BookSearchStrategy <|.. AuthorSearchStrategy
    BookSearchStrategy <|.. IsbnSearchStrategy
    BookSearchStrategyFactory ..> BookSearchStrategy : creates
    LibraryEventListener <|.. LoggingLibraryEventListener
    LibraryService ..> LibraryEventListener : notifies
```

## Business rules

- ISBN uniquely identifies a book in the inventory and cannot be changed after creation.
- A book starts with at least one physical copy.
- Checkout is rejected when no copy is available.
- A successful checkout creates a loan and adds it to that patron's borrowing history.
- Returning a loan restores one available copy and records its return date.
- A loan cannot be returned twice.
- A book cannot be removed while any of its copies are borrowed.
- Total copies cannot be reduced below the number of borrowed copies.
- Patron IDs must be unique. Patron name and email are required.

## Project structure

```text
library-management-system/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/com/airtribe/library/
        │   ├── Main.java
        │   ├── model/
        │   │   ├── LibraryMember.java
        │   │   ├── Book.java
        │   │   ├── Loan.java
        │   │   └── Patron.java
        │   ├── observer/
        │   │   ├── LibraryEvent.java
        │   │   ├── LibraryEventListener.java
        │   │   └── LoggingLibraryEventListener.java
        │   ├── search/
        │   │   ├── AuthorSearchStrategy.java
        │   │   ├── BookSearchStrategy.java
        │   │   ├── BookSearchStrategyFactory.java
        │   │   ├── IsbnSearchStrategy.java
        │   │   └── TitleSearchStrategy.java
        │   └── service/
        │       └── LibraryService.java
        ├── resources/logback.xml
        └── test/java/com/airtribe/library/LibraryServiceTest.java
```

## Run

Requirements: JDK 26 and Maven 3.8+. `mvn clean verify` compiles the application and runs the automated unit tests.

```bash
mvn clean verify
mvn exec:java
```

`Main` runs a small demonstration: it adds books and a patron, searches by title, checks out a copy, displays borrowing history, returns the loan, and displays available inventory.

## Example usage

```java
LibraryService library = new LibraryService();
library.addListener(new LoggingLibraryEventListener());

library.addBook(new Book("Clean Code", "Robert C. Martin", "9780132350884", 2008, 3));
library.addPatron(new Patron("P001", "Aarav Sharma", "aarav@example.com"));

Loan loan = library.checkoutBook("9780132350884", "P001");
library.returnBook(loan.getId());
```

## Verification

JUnit tests cover search by all three supported fields, checkout and return, inventory updates, duplicate prevention, outstanding-loan removal protection, and read-only borrowing history.

## Scope

This is the required in-memory LLD implementation. Database persistence, external APIs, multi-branch support, reservations, notifications, and recommendations are not included because they are not part of the mandatory core requirements for this stage.
