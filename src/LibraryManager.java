import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LibraryManager {
    private ArrayList<Book> books;
    private ArrayList<User> users;

    public LibraryManager() {
        books = new ArrayList<>();
        users = new ArrayList<>();
    }

    //--------------------Book methods--------------------
    public String addBook(String title, String author, String category, String isbn) {
        if (isbn == null || isbn.isBlank() ||
                title == null || title.isBlank() ||
                author == null || author.isBlank() ||
                category == null || category.isBlank()) {
            return "❌ Error: All fields are required";
        }
        if (books.stream().anyMatch(b -> b.getIsbn().equals(isbn))) {
            return "❌ Error: Book with ISBN " + isbn + " already exists";
        }
        Book b = new Book(isbn, title, author, category);
        books.add(b);
        return "✅ Book added: " + title + " (" + isbn + ")";
    }

    public String removeBook(String isbn) {
        Book b = getBookByIsbn(isbn);
        if (b == null) return "❌ Error: No book with ISBN " + isbn;
        books.remove(b);
        return "✅ Book removed: " + b.getTitle();
    }

    //--------------------User methods--------------------
    public String registerUser(String name, String phone, String email) {
        if (name == null || name.isBlank() ||
                phone == null || phone.isBlank() ||
                email == null || email.isBlank()) {
            return "❌ Error: All fields are required";
        }
        if (users.stream().anyMatch(u -> u.getPhoneNumber().equals(phone))) {
            return "❌ Error: User with phone " + phone + " exists";
        }
        User u = new User(name, phone, email);
        users.add(u);
        return "✅ User registered: " + name + " (" + phone + ")";
    }

    public String borrowBook(String phone, String isbn) {
        if (phone == null || phone.isBlank() || isbn == null || isbn.isBlank())
            return "❌ Error: Phone number and ISBN required";

        Book book = getBookByIsbn(isbn);
        if (book == null) return "❌ Error: Book not found";

        User user = getUserByPhoneNumber(phone);
        if (user == null) return "❌ Error: User not found";

        if (!book.isItAvailable()) return "❌ Error: Book not available";

        user.getBorrowedBooks().add(book);
        book.setItAvailable(false);
        book.setBorrowedBy(phone);
        book.setDueDate(LocalDate.now().plusDays(7));
        return "✅ Borrowed: " + book.getTitle() + " | Due: " + book.getDueDate();
    }

    public String returnBook(String isbn, String phone) {
        Book book = getBookByIsbn(isbn);
        if (book == null) return "❌ Error: Book not found";

        User user = getUserByPhoneNumber(phone);
        if (user == null) return "❌ Error: User not found";

        if (!user.getBorrowedBooks().contains(book))
            return "❌ Error: User did not borrow this book";

        user.getBorrowedBooks().remove(book);
        book.setItAvailable(true);
        book.setBorrowedBy(null);
        book.setDueDate(null);
        return "✅ Returned: " + book.getTitle();
    }

    //--------------------Helpers--------------------
    public Book getBookByIsbn(String isbn) {
        return books.stream().filter(b -> b.getIsbn().equals(isbn)).findFirst().orElse(null);
    }

    public User getUserByPhoneNumber(String phone) {
        return users.stream().filter(u -> u.getPhoneNumber().equals(phone)).findFirst().orElse(null);
    }

    public List<Book> getAvailableBooks() {
        return books.stream().filter(Book::isItAvailable).collect(Collectors.toList());
    }

    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.isBlank()) return List.of();
        String lower = keyword.toLowerCase();
        return books.stream()
                .filter(b -> b.getIsbn().toLowerCase().contains(lower) ||
                        b.getTitle().toLowerCase().contains(lower) ||
                        b.getAuthor().toLowerCase().contains(lower) ||
                        b.getCategory().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Book> getUserOverdueBooks(String phone) {
        User u = getUserByPhoneNumber(phone);
        List<Book> overdue = new ArrayList<>();
        if (u != null) {
            LocalDate today = LocalDate.now();
            for (Book b : u.getBorrowedBooks()) {
                if (b.getDueDate() != null && b.getDueDate().isBefore(today)) overdue.add(b);
            }
        }
        return overdue;
    }

    //--------------------File persistence--------------------
    public void saveBooksToFile(String filename) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(filename))) {
            for (Book b : books) {
                w.write(String.join("|",
                        b.getTitle(), b.getAuthor(), b.getCategory(), b.getIsbn(),
                        Boolean.toString(b.isItAvailable()),
                        b.getBorrowedBy() == null ? "" : b.getBorrowedBy(),
                        b.getDueDate() == null ? "" : b.getDueDate().toString()
                ));
                w.newLine();
            }
        }
    }

    public void loadBooksFromFile(String filename) throws IOException {
        books.clear();
        File f = new File(filename);
        if (!f.exists()) return; // safe first launch
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 7) {
                    Book b = new Book(parts[3], parts[0], parts[1], parts[2]);
                    b.setItAvailable(Boolean.parseBoolean(parts[4]));
                    b.setBorrowedBy(parts[5].isBlank() ? null : parts[5]);
                    b.setDueDate(parts[6].isBlank() ? null : LocalDate.parse(parts[6]));
                    books.add(b);
                }
            }
        }
    }

    public void saveUsersToFile(String filename) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(filename))) {
            for (User u : users) {
                String borrowed = u.getBorrowedBooks().stream()
                        .map(Book::getIsbn)
                        .reduce((a, b) -> a + "," + b)
                        .orElse("");
                w.write(String.join("|",
                        u.getName(), u.getPhoneNumber(), u.getEmail(), borrowed));
                w.newLine();
            }
        }
    }

    public void loadUsersFromFile(String filename) throws IOException {
        users.clear();
        File f = new File(filename);
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 3) {
                    User u = new User(parts[0], parts[1], parts[2]);
                    if (parts.length >= 4 && !parts[3].isBlank()) {
                        String[] borrowedIsbns = parts[3].split(",");
                        for (String isbn : borrowedIsbns) {
                            Book b = getBookByIsbn(isbn);
                            if (b != null) u.getBorrowedBooks().add(b);
                        }
                    }
                    users.add(u);
                }
            }
        }
    }

    //--------------------Getters--------------------
    public ArrayList<Book> getBooks() { return books; }
    public ArrayList<User> getUsers() { return users; }
}
