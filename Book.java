public class Book implements Comparable<Book> {
    private String title;
    private String author;
    private String isbn;
    private int copies;

    // Constructor to initialize book details
    public Book(String title, String author, String isbn, int copies) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.copies = copies;
    }

    // Getters for searching and printing logic
    public String getTitle() {
        return title;
    }

    public String getIsbn() {
        return isbn;
    }

    // Convert book data to a formatted string for file storage
    @Override
    public String toString() {
        return title + ":" + author + ":" + isbn + ":" + copies;
    }

    // Compare books by title for alphabetical sorting
    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }
}