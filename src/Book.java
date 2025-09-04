import java.time.LocalDate;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private String category;
    private boolean isItAvailable;
    private String borrowedBy;
    private LocalDate dueDate;

    public Book(String isbn, String title, String author, String category) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isItAvailable = true;
        this.borrowedBy = null;
        this.dueDate = null;
    }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public boolean isItAvailable() {
        return isItAvailable;
    }

    public String getBorrowedBy() {
        return borrowedBy;
    }

    public String getAuthor() {
        return author;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setItAvailable(boolean itAvailable) {
        isItAvailable = itAvailable;
    }

    public void setBorrowedBy(String phoneNumber) {
        borrowedBy = phoneNumber;
    }
    @Override
    public String toString() {
        return "Book { Title='" + title + "', Author='" + author + "', Category='" + category + "', ISBN='" + isbn + "'" + (dueDate != null ? ", DueDate=" + dueDate : "") + " }";
    }






}
