import java.util.ArrayList;

public class User {
    private String Name;
    private String PhoneNumber;
    private String Email;
    private ArrayList<Book> borrowedBooks;

    public User(String name, String phoneNumber, String email) {
        Name = name;
        PhoneNumber = phoneNumber;
        Email = email;
        this.borrowedBooks = new ArrayList<>();
    }

    public String getName() {
        return Name;
    }

    public String getEmail() {
        return Email;
    }

    public String getPhoneNumber() {
        return PhoneNumber;
    }

    public ArrayList<Book> getBorrowedBooks() {
        return borrowedBooks;
    }

    public void setName(String name) {
        Name = name;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        PhoneNumber = phoneNumber;
    }

    public void setBorrowedBooks(ArrayList<Book> borrowedBooks) {
        this.borrowedBooks = borrowedBooks;
    }
    @Override
    public String toString() {
        return "User{name='" + Name + "', phoneNumber='" + PhoneNumber + "', email='" + Email + "', borrowedBooks=[" +
                borrowedBooks.stream().map(Book::getTitle).collect(java.util.stream.Collectors.joining(", ")) +
                "]}";
    }

}
