package librarysystem;

import java.sql.*;
import java.util.Scanner;

public class LibraryManagementSystem {
    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root";   // your MySQL user name
    private static final String PASSWORD = "root"; // your MySQL password

    private Connection conn;

    public LibraryManagementSystem() {
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add new book
    public void addBook(String title, String author) {
        try {
            String sql = "INSERT INTO books(title, author, available) VALUES(?, ?, TRUE)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, author);
            ps.executeUpdate();
            System.out.println("✅ Book added successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // View all books
    public void viewBooks() {
        try {
            String sql = "SELECT * FROM books";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n📖 Books in Library:");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " + rs.getString("title") +
                        " | " + rs.getString("author") +
                        " | Available: " + rs.getBoolean("available"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Search book
    public void searchBook(String title) {
        try {
            String sql = "SELECT * FROM books WHERE title LIKE ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + title + "%");
            ResultSet rs = ps.executeQuery();

            System.out.println("\n🔍 Search Results:");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " + rs.getString("title") +
                        " | " + rs.getString("author") +
                        " | Available: " + rs.getBoolean("available"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Issue book
    public void issueBook(int bookId, String studentName) {
        try {
            String checkSql = "SELECT available FROM books WHERE id=?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, bookId);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next() && rs.getBoolean("available")) {
                String sql = "INSERT INTO issued_books(book_id, student_name, issue_date) VALUES(?, ?, CURDATE())";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, bookId);
                ps.setString(2, studentName);
                ps.executeUpdate();

                String updateSql = "UPDATE books SET available=FALSE WHERE id=?";
                PreparedStatement updatePs = conn.prepareStatement(updateSql);
                updatePs.setInt(1, bookId);
                updatePs.executeUpdate();

                System.out.println("✅ Book issued successfully!");
            } else {
                System.out.println("❌ Book is not available!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Return book
    public void returnBook(int bookId) {
        try {
            String sql = "UPDATE issued_books SET return_date=CURDATE() WHERE book_id=? AND return_date IS NULL";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bookId);
            int updated = ps.executeUpdate();

            if (updated > 0) {
                String updateSql = "UPDATE books SET available=TRUE WHERE id=?";
                PreparedStatement updatePs = conn.prepareStatement(updateSql);
                updatePs.setInt(1, bookId);
                updatePs.executeUpdate();

                System.out.println("✅ Book returned successfully!");
            } else {
                System.out.println("❌ No such issued book found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Delete book
    public void deleteBook(int bookId) {
        try {
            String sql = "DELETE FROM books WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bookId);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ Book deleted successfully!");
            } else {
                System.out.println("❌ Book not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Main Menu
    public static void main(String[] args) {
        LibraryManagementSystem lms = new LibraryManagementSystem();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== 📚 Library Management System ===");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Search Book");
            System.out.println("4. Issue Book");
            System.out.println("5. Return Book");
            System.out.println("6. Delete Book");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter Title: ");
                    String title = sc.nextLine();
                    System.out.print("Enter Author: ");
                    String author = sc.nextLine();
                    lms.addBook(title, author);
                    break;
                case 2:
                    lms.viewBooks();
                    break;
                case 3:
                    System.out.print("Enter Title to search: ");
                    String searchTitle = sc.nextLine();
                    lms.searchBook(searchTitle);
                    break;
                case 4:
                    System.out.print("Enter Book ID: ");
                    int bookId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Student Name: ");
                    String studentName = sc.nextLine();
                    lms.issueBook(bookId, studentName);
                    break;
                case 5:
                    System.out.print("Enter Book ID to return: ");
                    int returnId = sc.nextInt();
                    lms.returnBook(returnId);
                    break;
                case 6:
                    System.out.print("Enter Book ID to delete: ");
                    int deleteId = sc.nextInt();
                    lms.deleteBook(deleteId);
                    break;
                case 7:
                    System.out.println("👋 Exiting...");
                    return;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        }
    }
}