import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class LibraryApp extends JFrame {
    private LibraryManager manager;
    private JTable bookTable, userTable;
    private DefaultTableModel bookModel, userModel;

    private final String BOOKS_FILE = "books.txt";
    private final String USERS_FILE = "users.txt";

    public LibraryApp() {
        manager = new LibraryManager();

        // Load data safely
        try { manager.loadBooksFromFile(BOOKS_FILE); } catch (IOException ignored) {}
        try { manager.loadUsersFromFile(USERS_FILE); } catch (IOException ignored) {}

        setTitle("Library Manager");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Book table
        String[] bookCols = {"ISBN", "Title", "Author", "Category", "Available", "Borrowed By", "Due Date"};
        bookModel = new DefaultTableModel(bookCols, 0);
        bookTable = new JTable(bookModel);
        add(new JScrollPane(bookTable), BorderLayout.CENTER);

        // User table
        String[] userCols = {"Name", "Phone", "Email", "Borrowed Count"};
        userModel = new DefaultTableModel(userCols, 0);
        userTable = new JTable(userModel);
        add(new JScrollPane(userTable), BorderLayout.EAST);

        // Buttons
        JPanel buttons = new JPanel(new GridLayout(6, 1, 5, 5));
        JButton addBookBtn = new JButton("Add Book");
        JButton removeBookBtn = new JButton("Remove Book");
        JButton addUserBtn = new JButton("Add User");
        JButton borrowBookBtn = new JButton("Borrow Book");
        JButton returnBookBtn = new JButton("Return Book");
        JButton searchBookBtn = new JButton("Search Book");

        buttons.add(addBookBtn); buttons.add(removeBookBtn);
        buttons.add(addUserBtn); buttons.add(borrowBookBtn);
        buttons.add(returnBookBtn); buttons.add(searchBookBtn);
        add(buttons, BorderLayout.SOUTH);

        // Button actions
        addBookBtn.addActionListener(e -> {
            String isbn = JOptionPane.showInputDialog("ISBN:"); if (isbn==null) return;
            String title = JOptionPane.showInputDialog("Title:"); if (title==null) return;
            String author = JOptionPane.showInputDialog("Author:"); if (author==null) return;
            String category = JOptionPane.showInputDialog("Category:"); if (category==null) return;

            JOptionPane.showMessageDialog(this, manager.addBook(title, author, category, isbn));
            refreshBookTable();
            saveData();
        });

        removeBookBtn.addActionListener(e -> {
            List<Book> available = manager.getAvailableBooks();
            if (available.isEmpty()) { JOptionPane.showMessageDialog(this,"No books to remove"); return; }
            Book b = (Book) JOptionPane.showInputDialog(this,"Select book to remove","Remove Book",
                    JOptionPane.PLAIN_MESSAGE,null,available.toArray(),null);
            if (b==null) return;
            JOptionPane.showMessageDialog(this, manager.removeBook(b.getIsbn()));
            refreshBookTable();
            saveData();
        });

        addUserBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Name:"); if (name==null) return;
            String phone = JOptionPane.showInputDialog("Phone:"); if (phone==null) return;
            String email = JOptionPane.showInputDialog("Email:"); if (email==null) return;

            JOptionPane.showMessageDialog(this, manager.registerUser(name, phone, email));
            refreshUserTable();
            saveData();
        });

        borrowBookBtn.addActionListener(e -> {
            if (manager.getUsers().isEmpty()) { JOptionPane.showMessageDialog(this,"Add users first"); return; }
            User user = (User) JOptionPane.showInputDialog(this,"Select User","Borrow Book",
                    JOptionPane.PLAIN_MESSAGE,null,manager.getUsers().toArray(),null);
            if (user==null) return;

            List<Book> available = manager.getAvailableBooks();
            if (available.isEmpty()) { JOptionPane.showMessageDialog(this,"No books available"); return; }
            Book b = (Book) JOptionPane.showInputDialog(this,"Select Book","Borrow Book",
                    JOptionPane.PLAIN_MESSAGE,null,available.toArray(),null);
            if (b==null) return;

            JOptionPane.showMessageDialog(this, manager.borrowBook(user.getPhoneNumber(), b.getIsbn()));
            refreshBookTable(); refreshUserTable();
            saveData();
        });

        returnBookBtn.addActionListener(e -> {
            if (manager.getUsers().isEmpty()) { JOptionPane.showMessageDialog(this,"No users exist yet"); return; }
            User user = (User) JOptionPane.showInputDialog(this,"Select User","Return Book",
                    JOptionPane.PLAIN_MESSAGE,null,manager.getUsers().toArray(),null);
            if (user==null) return;
            if (user.getBorrowedBooks().isEmpty()) { JOptionPane.showMessageDialog(this,"User has no borrowed books"); return; }

            Book b = (Book) JOptionPane.showInputDialog(this,"Select Book to Return","Return Book",
                    JOptionPane.PLAIN_MESSAGE,null,user.getBorrowedBooks().toArray(),null);
            if (b==null) return;

            JOptionPane.showMessageDialog(this, manager.returnBook(b.getIsbn(), user.getPhoneNumber()));
            refreshBookTable(); refreshUserTable();
            saveData();
        });

        searchBookBtn.addActionListener(e -> {
            String keyword = JOptionPane.showInputDialog("Enter keyword:");
            if (keyword==null || keyword.isBlank()) return;
            List<Book> matches = manager.searchBooks(keyword);
            if (matches.isEmpty()) JOptionPane.showMessageDialog(this,"❌ No books found");
            else {
                StringBuilder sb = new StringBuilder("Search results:\n\n");
                for (Book b : matches)
                    sb.append("✅ Title: ").append(b.getTitle())
                            .append(" | Author: ").append(b.getAuthor())
                            .append(" | ISBN: ").append(b.getIsbn())
                            .append(" | Available: ").append(b.isItAvailable())
                            .append(" | Category: ").append(b.getCategory())
                            .append("\n");
                JOptionPane.showMessageDialog(this, sb.toString());
            }
        });

        refreshBookTable(); refreshUserTable();
    }

    private void refreshBookTable() {
        bookModel.setRowCount(0);
        for (Book b : manager.getBooks()) {
            bookModel.addRow(new Object[]{b.getIsbn(),b.getTitle(),b.getAuthor(),
                    b.getCategory(),b.isItAvailable(),b.getBorrowedBy(),b.getDueDate()});
        }
    }

    private void refreshUserTable() {
        userModel.setRowCount(0);
        for (User u : manager.getUsers()) {
            userModel.addRow(new Object[]{u.getName(),u.getPhoneNumber(),
                    u.getEmail(), u.getBorrowedBooks().size()});
        }
    }

    private void saveData() {
        try {
            manager.saveBooksToFile(BOOKS_FILE);
            manager.saveUsersToFile(USERS_FILE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,"Error saving data: "+ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryApp().setVisible(true));
    }
}
