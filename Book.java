public class Book implements Comparable<Book> {
    private String title;
    private String author;
    private String isbn;
    private int copies;

    public Book(String title, String author, String isbn, int copies) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.copies = copies;
    }

    // getters مهمة للبحث والطباعة
    public String getTitle() { return title; }
    public String getIsbn() { return isbn; }

    // هذه الميثود لتحويل بيانات الكتاب إلى سطر نصي ليتم حفظه في الملف
    @Override
    public String toString() {
        return title + ":" + author + ":" + isbn + ":" + copies;
    }

    // هذه الميثود تجعل الكتب قابلة للترتيب أبجدياً حسب العنوان
    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }
}