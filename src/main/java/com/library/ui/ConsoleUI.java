package com.library.ui;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.library.model.Book;
import com.library.model.Transaction;
import com.library.model.User;
import com.library.service.AuthService;
import com.library.service.BookService;
import com.library.service.TransactionService;
import com.library.service.UserService;


@Component
public class ConsoleUI {
    
    private final AuthService authService;
    private final BookService bookService;
    private final UserService userService;
    private final TransactionService transactionService;
    private final Scanner scanner;
    
    private User currentUser;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    @Autowired
    public ConsoleUI(AuthService authService, BookService bookService, 
                    UserService userService, TransactionService transactionService) {
        this.authService = authService;
        this.bookService = bookService;
        this.userService = userService;
        this.transactionService = transactionService;
        this.scanner = new Scanner(System.in);
    }
    
    public void start() {
        System.out.println("===================================");
        System.out.println("  LIBRARY MANAGEMENT SYSTEM");
        System.out.println("===================================");
        System.out.println();
        
        while (true) {
            if (currentUser == null) {
                showMainMenu();
            } else {
                if (currentUser.isAdmin()) {
                    showAdminMenu();
                } else {
                    showUserMenu();
                }
            }
        }
    }
    
    /**
     * Display main menu (login/exit)
     */
    private void showMainMenu() {
        System.out.println("MAIN MENU");
        System.out.println("1. Login");
        System.out.println("2. Register New User");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    registerUser();
                    break;
                case 3:
                    System.out.println("Thank you for using Library Management System!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        
        System.out.println();
    }
    
    /**
     * Handle user login
     */
    private void login() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        Optional<User> userOpt = authService.authenticate(username, password);
        
        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            System.out.println("Login successful!");
            System.out.println("Welcome, " + currentUser.getFullName() + "!");
            
            if (currentUser.isAdmin()) {
                System.out.println("You have admin privileges.");
            }
        } else {
            System.out.println("Invalid username or password.");
        }
        
        System.out.println();
    }
    
    /**
     * Handle user registration
     */
    private void registerUser() {
        System.out.println("\n--- USER REGISTRATION ---");
        
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            
            System.out.print("Full Name: ");
            String fullName = scanner.nextLine().trim();
            
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            
            System.out.print("Phone (optional): ");
            String phone = scanner.nextLine().trim();
            if (phone.isEmpty()) phone = null;
            
            System.out.print("Role (ADMIN/USER): ");
            String roleStr = scanner.nextLine().trim().toUpperCase();
            User.Role role;
            try {
                role = User.Role.valueOf(roleStr);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid role. Defaulting to USER.");
                role = User.Role.USER;
            }
            
            // Register the user
            Optional<User> userOpt = authService.registerUser(username, password, fullName, email, phone, role);
            
            if (userOpt.isPresent()) {
                System.out.println("✅ Registration successful!");
                System.out.println("You can now login with your credentials.");
            } else {
                System.out.println("❌ Registration failed. Username or email may already exist.");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Registration failed: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * Display admin menu
     */
    private void showAdminMenu() {
        System.out.println("\n--- ADMIN MENU ---");
        System.out.println("Welcome, " + currentUser.getFullName() + " (Admin)");
        System.out.println("1. Manage Books");
        System.out.println("2. Manage Users");
        System.out.println("3. View Transactions");
        System.out.println("4. View Dashboard");
        System.out.println("5. Logout");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    showBookManagementMenu();
                    break;
                case 2:
                    showUserManagementMenu();
                    break;
                case 3:
                    showTransactionMenu();
                    break;
                case 4:
                    showDashboard();
                    break;
                case 5:
                    logout();
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        
        System.out.println();
    }
    
    /**
     * Display user menu
     */
    private void showUserMenu() {
        System.out.println("\n--- USER MENU ---");
        System.out.println("Welcome, " + currentUser.getFullName());
        System.out.println("1. View All Books");
        System.out.println("2. Search Books");
        System.out.println("3. Issue Book");
        System.out.println("4. Return Book");
        System.out.println("5. My Issued Books");
        System.out.println("6. My Transaction History");
        System.out.println("7. Logout");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    viewAllBooks();
                    break;
                case 2:
                    searchBooks();
                    break;
                case 3:
                    issueBook();
                    break;
                case 4:
                    returnBook();
                    break;
                case 5:
                    viewMyIssuedBooks();
                    break;
                case 6:
                    viewMyTransactionHistory();
                    break;
                case 7:
                    logout();
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        
        System.out.println();
    }
    
    /**
     * Display book management menu
     */
    private void showBookManagementMenu() {
        System.out.println("\n--- BOOK MANAGEMENT ---");
        System.out.println("1. Add New Book");
        System.out.println("2. Update Book");
        System.out.println("3. Delete Book");
        System.out.println("4. View All Books");
        System.out.println("5. Search Books");
        System.out.println("6. Back to Admin Menu");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    updateBook();
                    break;
                case 3:
                    deleteBook();
                    break;
                case 4:
                    viewAllBooks();
                    break;
                case 5:
                    searchBooks();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        
        System.out.println();
    }
    
    /**
     * Display user management menu
     */
    private void showUserManagementMenu() {
        System.out.println("\n--- USER MANAGEMENT ---");
        System.out.println("1. Add New User");
        System.out.println("2. Update User");
        System.out.println("3. Delete User");
        System.out.println("4. View All Users");
        System.out.println("5. Search Users");
        System.out.println("6. Back to Admin Menu");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    addUser();
                    break;
                case 2:
                    updateUser();
                    break;
                case 3:
                    deleteUser();
                    break;
                case 4:
                    viewAllUsers();
                    break;
                case 5:
                    searchUsers();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        
        System.out.println();
    }
    
    /**
     * Display transaction menu
     */
    private void showTransactionMenu() {
        System.out.println("\n--- TRANSACTIONS ---");
        System.out.println("1. View All Transactions");
        System.out.println("2. View Issued Books");
        System.out.println("3. View Overdue Books");
        System.out.println("4. View Transactions by User");
        System.out.println("5. Back to Admin Menu");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    viewAllTransactions();
                    break;
                case 2:
                    viewIssuedBooks();
                    break;
                case 3:
                    viewOverdueBooks();
                    break;
                case 4:
                    viewTransactionsByUser();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        
        System.out.println();
    }
    
    /**
     * Add a new book
     */
    private void addBook() {
        System.out.println("\n--- ADD NEW BOOK ---");
        
        try {
            System.out.print("Title: ");
            String title = scanner.nextLine().trim();
            
            System.out.print("Author: ");
            String author = scanner.nextLine().trim();
            
            System.out.print("ISBN: ");
            String isbn = scanner.nextLine().trim();
            
            System.out.print("Publisher (optional): ");
            String publisher = scanner.nextLine().trim();
            if (publisher.isEmpty()) publisher = null;
            
            System.out.print("Publication Year (optional): ");
            String yearStr = scanner.nextLine().trim();
            Integer publicationYear = yearStr.isEmpty() ? null : Integer.parseInt(yearStr);
            
            System.out.print("Category (optional): ");
            String category = scanner.nextLine().trim();
            if (category.isEmpty()) category = null;
            
            System.out.print("Total Copies: ");
            int totalCopies = Integer.parseInt(scanner.nextLine().trim());
            
            Optional<Book> bookOpt = bookService.addBook(title, author, isbn, publisher, 
                                                         publicationYear, category, totalCopies);
            
            if (bookOpt.isPresent()) {
                System.out.println("Book added successfully!");
            } else {
                System.out.println("Failed to add book. Book with this ISBN may already exist.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter valid numbers.");
        }
    }
    
    /**
     * Update an existing book
     */
    private void updateBook() {
        System.out.println("\n--- UPDATE BOOK ---");
        
        try {
            System.out.print("Enter Book ID: ");
            Long bookId = Long.parseLong(scanner.nextLine().trim());
            
            Optional<Book> bookOpt = bookService.getBookById(bookId);
            
            if (bookOpt.isPresent()) {
                Book book = bookOpt.get();
                System.out.println("Current Book Details:");
                displayBook(book);
                
                System.out.print("New Title (press Enter to keep current): ");
                String title = scanner.nextLine().trim();
                if (title.isEmpty()) title = book.getTitle();
                
                System.out.print("New Author (press Enter to keep current): ");
                String author = scanner.nextLine().trim();
                if (author.isEmpty()) author = book.getAuthor();
                
                System.out.print("New Publisher (press Enter to keep current): ");
                String publisher = scanner.nextLine().trim();
                if (publisher.isEmpty()) publisher = book.getPublisher();
                
                System.out.print("New Publication Year (press Enter to keep current): ");
                String yearStr = scanner.nextLine().trim();
                Integer publicationYear = yearStr.isEmpty() ? book.getPublicationYear() : Integer.parseInt(yearStr);
                
                System.out.print("New Category (press Enter to keep current): ");
                String category = scanner.nextLine().trim();
                if (category.isEmpty()) category = book.getCategory();
                
                System.out.print("New Total Copies: ");
                int totalCopies = Integer.parseInt(scanner.nextLine().trim());
                
                Optional<Book> updatedBookOpt = bookService.updateBook(bookId, title, author, publisher, 
                                                                      publicationYear, category, totalCopies);
                
                if (updatedBookOpt.isPresent()) {
                    System.out.println("Book updated successfully!");
                } else {
                    System.out.println("Failed to update book.");
                }
                
            } else {
                System.out.println("Book not found.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter valid numbers.");
        }
    }
    
    /**
     * Delete a book
     */
    private void deleteBook() {
        System.out.println("\n--- DELETE BOOK ---");
        
        try {
            System.out.print("Enter Book ID: ");
            Long bookId = Long.parseLong(scanner.nextLine().trim());
            
            Optional<Book> bookOpt = bookService.getBookById(bookId);
            
            if (bookOpt.isPresent()) {
                Book book = bookOpt.get();
                System.out.println("Book to be deleted:");
                displayBook(book);
                
                System.out.print("Are you sure you want to delete this book? (y/N): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                
                if (confirm.equals("y") || confirm.equals("yes")) {
                    if (bookService.deleteBook(bookId)) {
                        System.out.println("Book deleted successfully!");
                    } else {
                        System.out.println("Failed to delete book.");
                    }
                } else {
                    System.out.println("Deletion cancelled.");
                }
                
            } else {
                System.out.println("Book not found.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid Book ID.");
        }
    }
    
    /**
     * Add a new user
     */
    private void addUser() {
        System.out.println("\n--- ADD NEW USER ---");
        
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            
            System.out.print("Full Name: ");
            String fullName = scanner.nextLine().trim();
            
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            
            System.out.print("Phone (optional): ");
            String phone = scanner.nextLine().trim();
            if (phone.isEmpty()) phone = null;
            
            System.out.print("Role (ADMIN/USER): ");
            String roleStr = scanner.nextLine().trim().toUpperCase();
            User.Role role = User.Role.valueOf(roleStr);
            
            Optional<User> userOpt = authService.registerUser(username, password, fullName, email, phone, role);
            
            if (userOpt.isPresent()) {
                System.out.println("User added successfully!");
            } else {
                System.out.println("Failed to add user. Username or email may already exist.");
            }
            
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid role. Please enter ADMIN or USER.");
        }
    }
    
    /**
     * Update an existing user
     */
    private void updateUser() {
        System.out.println("\n--- UPDATE USER ---");
        
        try {
            System.out.print("Enter User ID: ");
            Long userId = Long.parseLong(scanner.nextLine().trim());
            
            Optional<User> userOpt = userService.getUserById(userId);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                System.out.println("Current User Details:");
                displayUser(user);
                
                System.out.print("New Full Name (press Enter to keep current): ");
                String fullName = scanner.nextLine().trim();
                if (fullName.isEmpty()) fullName = user.getFullName();
                
                System.out.print("New Email (press Enter to keep current): ");
                String email = scanner.nextLine().trim();
                if (email.isEmpty()) email = user.getEmail();
                
                System.out.print("New Phone (press Enter to keep current): ");
                String phone = scanner.nextLine().trim();
                if (phone.isEmpty()) phone = user.getPhone();
                
                Optional<User> updatedUserOpt = userService.updateUser(userId, fullName, email, phone);
                
                if (updatedUserOpt.isPresent()) {
                    System.out.println("User updated successfully!");
                } else {
                    System.out.println("Failed to update user. Email may already exist.");
                }
                
            } else {
                System.out.println("User not found.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid User ID.");
        }
    }
    
    /**
     * Delete a user
     */
    private void deleteUser() {
        System.out.println("\n--- DELETE USER ---");
        
        try {
            System.out.print("Enter User ID: ");
            Long userId = Long.parseLong(scanner.nextLine().trim());
            
            Optional<User> userOpt = userService.getUserById(userId);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                System.out.println("User to be deleted:");
                displayUser(user);
                
                System.out.print("Are you sure you want to delete this user? (y/N): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                
                if (confirm.equals("y") || confirm.equals("yes")) {
                    if (userService.deleteUser(userId)) {
                        System.out.println("User deleted successfully!");
                    } else {
                        System.out.println("Failed to delete user.");
                    }
                } else {
                    System.out.println("Deletion cancelled.");
                }
                
            } else {
                System.out.println("User not found.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid User ID.");
        }
    }
    
    /**
     * View all books
     */
    private void viewAllBooks() {
        System.out.println("\n--- ALL BOOKS ---");
        List<Book> books = bookService.getAllBooksSortedByTitle();
        
        if (books.isEmpty()) {
            System.out.println("No books found in the library.");
        } else {
            System.out.println("Total Books: " + books.size());
            System.out.println("--------------------------------------------------");
            System.out.printf("%-5s %-30s %-20s %-15s %-10s %-10s%n", 
                            "ID", "Title", "Author", "Category", "Total", "Available");
            System.out.println("--------------------------------------------------");
            
            for (Book book : books) {
                System.out.printf("%-5d %-30s %-20s %-15s %-10d %-10d%n",
                                book.getId(), 
                                truncateString(book.getTitle(), 30),
                                truncateString(book.getAuthor(), 20),
                                truncateString(book.getCategory(), 15),
                                book.getTotalCopies(),
                                book.getAvailableCopies());
            }
            System.out.println("--------------------------------------------------");
        }
    }
    
    /**
     * Search books
     */
    private void searchBooks() {
        System.out.println("\n--- SEARCH BOOKS ---");
        System.out.print("Enter search term (title, author, category, or publisher): ");
        String searchTerm = scanner.nextLine().trim();
        
        List<Book> books = bookService.searchBooks(searchTerm);
        
        if (books.isEmpty()) {
            System.out.println("No books found matching your search.");
        } else {
            System.out.println("Found " + books.size() + " book(s):");
            System.out.println("--------------------------------------------------");
            System.out.printf("%-5s %-30s %-20s %-15s %-10s %-10s%n", 
                            "ID", "Title", "Author", "Category", "Total", "Available");
            System.out.println("--------------------------------------------------");
            
            for (Book book : books) {
                System.out.printf("%-5d %-30s %-20s %-15s %-10d %-10d%n",
                                book.getId(), 
                                truncateString(book.getTitle(), 30),
                                truncateString(book.getAuthor(), 20),
                                truncateString(book.getCategory(), 15),
                                book.getTotalCopies(),
                                book.getAvailableCopies());
            }
            System.out.println("--------------------------------------------------");
        }
    }
    
    /**
     * Issue a book
     */
    private void issueBook() {
        System.out.println("\n--- ISSUE BOOK ---");
        
        try {
            System.out.print("Enter Book ID: ");
            Long bookId = Long.parseLong(scanner.nextLine().trim());
            
            Optional<Book> bookOpt = bookService.getBookById(bookId);
            
            if (bookOpt.isPresent()) {
                Book book = bookOpt.get();
                
                if (!book.isAvailable()) {
                    System.out.println("Book is not available for issue.");
                    return;
                }
                
                System.out.println("Book Details:");
                displayBook(book);
                
                System.out.print("Are you sure you want to issue this book? (y/N): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                
                if (confirm.equals("y") || confirm.equals("yes")) {
                    Optional<Transaction> transactionOpt = transactionService.issueBook(currentUser.getId(), bookId);
                    
                    if (transactionOpt.isPresent()) {
                        Transaction transaction = transactionOpt.get();
                        System.out.println("Book issued successfully!");
                        System.out.println("Due Date: " + transaction.getDueDate().format(dateFormatter));
                    } else {
                        System.out.println("Failed to issue book. You may have reached the maximum limit or have overdue books.");
                    }
                } else {
                    System.out.println("Issue cancelled.");
                }
                
            } else {
                System.out.println("Book not found.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid Book ID.");
        }
    }
    
    /**
     * Return a book
     */
    private void returnBook() {
        System.out.println("\n--- RETURN BOOK ---");
        
        List<Transaction> issuedBooks = transactionService.getActiveTransactionsByUser(currentUser.getId());
        
        if (issuedBooks.isEmpty()) {
            System.out.println("You have no issued books to return.");
            return;
        }
        
        System.out.println("Your Issued Books:");
        System.out.println("--------------------------------------------------");
        System.out.printf("%-10s %-30s %-20s %-15s %-10s%n", 
                        "Trans ID", "Book Title", "Author", "Issue Date", "Due Date");
        System.out.println("--------------------------------------------------");
        
        for (Transaction transaction : issuedBooks) {
            System.out.printf("%-10d %-30s %-20s %-15s %-10s%n",
                            transaction.getId(),
                            truncateString(transaction.getBook().getTitle(), 30),
                            truncateString(transaction.getBook().getAuthor(), 20),
                            transaction.getIssueDate().format(dateFormatter),
                            transaction.getDueDate().format(dateFormatter));
        }
        System.out.println("--------------------------------------------------");
        
        try {
            System.out.print("Enter Transaction ID to return: ");
            Long transactionId = Long.parseLong(scanner.nextLine().trim());
            
            Optional<Transaction> transactionOpt = transactionService.getTransactionById(transactionId);
            
            if (transactionOpt.isPresent()) {
                Transaction transaction = transactionOpt.get();
                
                if (!transaction.getUser().getId().equals(currentUser.getId())) {
                    System.out.println("This transaction does not belong to you.");
                    return;
                }
                
                if (transaction.getStatus() == Transaction.TransactionStatus.RETURNED) {
                    System.out.println("This book has already been returned.");
                    return;
                }
                
                Optional<Transaction> returnedTransactionOpt = transactionService.returnBook(transactionId);
                
                if (returnedTransactionOpt.isPresent()) {
                    Transaction returnedTransaction = returnedTransactionOpt.get();
                    System.out.println("Book returned successfully!");
                    
                    if (returnedTransaction.getFineAmount().compareTo(BigDecimal.ZERO) > 0) {
                        System.out.println("Fine Amount: $" + returnedTransaction.getFineAmount());
                    }
                } else {
                    System.out.println("Failed to return book.");
                }
                
            } else {
                System.out.println("Transaction not found.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid Transaction ID.");
        }
    }
    
    /**
     * View user's issued books
     */
    private void viewMyIssuedBooks() {
        System.out.println("\n--- MY ISSUED BOOKS ---");
        List<Transaction> issuedBooks = transactionService.getActiveTransactionsByUser(currentUser.getId());
        
        if (issuedBooks.isEmpty()) {
            System.out.println("You have no issued books.");
        } else {
            System.out.println("Total Issued Books: " + issuedBooks.size());
            System.out.println("--------------------------------------------------");
            System.out.printf("%-10s %-30s %-20s %-15s %-15s %-10s%n", 
                            "Trans ID", "Book Title", "Author", "Issue Date", "Due Date", "Status");
            System.out.println("--------------------------------------------------");
            
            for (Transaction transaction : issuedBooks) {
                String status = transaction.isOverdue() ? "OVERDUE" : "ISSUED";
                System.out.printf("%-10d %-30s %-20s %-15s %-15s %-10s%n",
                                transaction.getId(),
                                truncateString(transaction.getBook().getTitle(), 30),
                                truncateString(transaction.getBook().getAuthor(), 20),
                                transaction.getIssueDate().format(dateFormatter),
                                transaction.getDueDate().format(dateFormatter),
                                status);
            }
            System.out.println("--------------------------------------------------");
        }
    }
    
    /**
     * View user's transaction history
     */
    private void viewMyTransactionHistory() {
        System.out.println("\n--- MY TRANSACTION HISTORY ---");
        List<Transaction> transactions = transactionService.getTransactionHistoryByUser(currentUser.getId());
        
        if (transactions.isEmpty()) {
            System.out.println("You have no transaction history.");
        } else {
            System.out.println("Total Transactions: " + transactions.size());
            System.out.println("---------------------------------------------------------------------------------");
            System.out.printf("%-10s %-30s %-20s %-15s %-15s %-10s %-10s%n", 
                            "Trans ID", "Book Title", "Author", "Issue Date", "Return Date", "Status", "Fine");
            System.out.println("---------------------------------------------------------------------------------");
            
            for (Transaction transaction : transactions) {
                System.out.printf("%-10d %-30s %-20s %-15s %-15s %-10s $%-9.2f%n",
                                transaction.getId(),
                                truncateString(transaction.getBook().getTitle(), 30),
                                truncateString(transaction.getBook().getAuthor(), 20),
                                transaction.getIssueDate().format(dateFormatter),
                                transaction.getReturnDate() != null ? 
                                    transaction.getReturnDate().format(dateFormatter) : "N/A",
                                transaction.getStatus(),
                                transaction.getFineAmount());
            }
            System.out.println("---------------------------------------------------------------------------------");
        }
    }
    
    /**
     * View all users
     */
    private void viewAllUsers() {
        System.out.println("\n--- ALL USERS ---");
        List<User> users = userService.getAllUsersSortedByName();
        
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            System.out.println("Total Users: " + users.size());
            System.out.println("--------------------------------------------------");
            System.out.printf("%-5s %-20s %-20s %-25s %-10s %-10s%n", 
                            "ID", "Username", "Full Name", "Email", "Role", "Active");
            System.out.println("--------------------------------------------------");
            
            for (User user : users) {
                System.out.printf("%-5d %-20s %-20s %-25s %-10s %-10s%n",
                                user.getId(), 
                                truncateString(user.getUsername(), 20),
                                truncateString(user.getFullName(), 20),
                                truncateString(user.getEmail(), 25),
                                user.getRole(),
                                user.getIsActive() ? "Yes" : "No");
            }
            System.out.println("--------------------------------------------------");
        }
    }
    
    /**
     * Search users
     */
    private void searchUsers() {
        System.out.println("\n--- SEARCH USERS ---");
        System.out.print("Enter search term (username, full name, or email): ");
        String searchTerm = scanner.nextLine().trim();
        
        List<User> users = userService.searchUsersWithMultipleCriteria(searchTerm, searchTerm, searchTerm, null, null);
        
        if (users.isEmpty()) {
            System.out.println("No users found matching your search.");
        } else {
            System.out.println("Found " + users.size() + " user(s):");
            System.out.println("--------------------------------------------------");
            System.out.printf("%-5s %-20s %-20s %-25s %-10s %-10s%n", 
                            "ID", "Username", "Full Name", "Email", "Role", "Active");
            System.out.println("--------------------------------------------------");
            
            for (User user : users) {
                System.out.printf("%-5d %-20s %-20s %-25s %-10s %-10s%n",
                                user.getId(), 
                                truncateString(user.getUsername(), 20),
                                truncateString(user.getFullName(), 20),
                                truncateString(user.getEmail(), 25),
                                user.getRole(),
                                user.getIsActive() ? "Yes" : "No");
            }
            System.out.println("--------------------------------------------------");
        }
    }
    
    /**
     * View all transactions
     */
    private void viewAllTransactions() {
        System.out.println("\n--- ALL TRANSACTIONS ---");
        List<Transaction> transactions = transactionService.getAllTransactions();
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            System.out.println("Total Transactions: " + transactions.size());
            displayTransactionTable(transactions);
        }
    }
    
    /**
     * View issued books
     */
    private void viewIssuedBooks() {
        System.out.println("\n--- ISSUED BOOKS ---");
        List<Transaction> transactions = transactionService.getIssuedTransactions();
        
        if (transactions.isEmpty()) {
            System.out.println("No books are currently issued.");
        } else {
            System.out.println("Total Issued Books: " + transactions.size());
            displayTransactionTable(transactions);
        }
    }
    
    /**
     * View overdue books
     */
    private void viewOverdueBooks() {
        System.out.println("\n--- OVERDUE BOOKS ---");
        List<Transaction> transactions = transactionService.getOverdueTransactions();
        
        if (transactions.isEmpty()) {
            System.out.println("No overdue books found.");
        } else {
            System.out.println("Total Overdue Books: " + transactions.size());
            displayTransactionTable(transactions);
        }
    }
    
    /**
     * View transactions by user
     */
    private void viewTransactionsByUser() {
        System.out.println("\n--- TRANSACTIONS BY USER ---");
        
        try {
            System.out.print("Enter User ID: ");
            Long userId = Long.parseLong(scanner.nextLine().trim());
            
            Optional<User> userOpt = userService.getUserById(userId);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                List<Transaction> transactions = transactionService.getTransactionsByUser(userId);
                
                System.out.println("Transactions for: " + user.getFullName());
                
                if (transactions.isEmpty()) {
                    System.out.println("No transactions found for this user.");
                } else {
                    System.out.println("Total Transactions: " + transactions.size());
                    displayTransactionTable(transactions);
                }
                
            } else {
                System.out.println("User not found.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid User ID.");
        }
    }
    
    /**
     * Display dashboard with statistics
     */
    private void showDashboard() {
        System.out.println("\n--- DASHBOARD ---");
        
        // Get statistics
        long[] userStats = userService.getDashboardStatistics();
        long[] bookStats = new long[]{
            bookService.countTotalBooks(),
            bookService.countAvailableBooks(),
            bookService.countUnavailableBooks()
        };
        long[] transactionStats = transactionService.getDashboardStatistics();
        
        System.out.println("=== LIBRARY STATISTICS ===");
        System.out.println();
        
        System.out.println("USER STATISTICS:");
        System.out.println("  Total Users: " + userStats[0]);
        System.out.println("  Admin Users: " + userStats[1]);
        System.out.println("  Regular Users: " + userStats[2]);
        System.out.println("  Active Users: " + userStats[3]);
        System.out.println("  Inactive Users: " + userStats[4]);
        System.out.println();
        
        System.out.println("BOOK STATISTICS:");
        System.out.println("  Total Books: " + bookStats[0]);
        System.out.println("  Available Books: " + bookStats[1]);
        System.out.println("  Unavailable Books: " + bookStats[2]);
        System.out.println();
        
        System.out.println("TRANSACTION STATISTICS:");
        System.out.println("  Total Transactions: " + transactionStats[0]);
        System.out.println("  Currently Issued: " + transactionStats[1]);
        System.out.println("  Returned: " + transactionStats[2]);
        System.out.println("  Overdue: " + transactionStats[3]);
        System.out.println("  Issued Today: " + transactionStats[4]);
        System.out.println("  Returned Today: " + transactionStats[5]);
        System.out.println("  Due Today: " + transactionStats[6]);
        System.out.println();
        
        System.out.println("FINANCIAL STATISTICS:");
        System.out.println("  Total Fine Collected: $" + transactionService.getTotalFineCollected());
        System.out.println("  Expected Fine Amount: $" + transactionService.getExpectedFineAmount());
    }
    
    /**
     * Logout current user
     */
    private void logout() {
        System.out.println("\nLogging out...");
        currentUser = null;
        System.out.println("Logged out successfully!");
    }
    
    /**
     * Display book details
     */
    private void displayBook(Book book) {
        System.out.println("ID: " + book.getId());
        System.out.println("Title: " + book.getTitle());
        System.out.println("Author: " + book.getAuthor());
        System.out.println("ISBN: " + book.getIsbn());
        System.out.println("Publisher: " + (book.getPublisher() != null ? book.getPublisher() : "N/A"));
        System.out.println("Publication Year: " + (book.getPublicationYear() != null ? book.getPublicationYear() : "N/A"));
        System.out.println("Category: " + (book.getCategory() != null ? book.getCategory() : "N/A"));
        System.out.println("Total Copies: " + book.getTotalCopies());
        System.out.println("Available Copies: " + book.getAvailableCopies());
    }
    
    /**
     * Display user details
     */
    private void displayUser(User user) {
        System.out.println("ID: " + user.getId());
        System.out.println("Username: " + user.getUsername());
        System.out.println("Full Name: " + user.getFullName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Phone: " + (user.getPhone() != null ? user.getPhone() : "N/A"));
        System.out.println("Role: " + user.getRole());
        System.out.println("Active: " + (user.getIsActive() ? "Yes" : "No"));
    }
    
    /**
     * Display transaction table
     */
    private void displayTransactionTable(List<Transaction> transactions) {
        System.out.println("---------------------------------------------------------------------------------");
        System.out.printf("%-10s %-20s %-30s %-15s %-15s %-10s %-10s%n", 
                        "Trans ID", "User", "Book Title", "Issue Date", "Due Date", "Status", "Fine");
        System.out.println("---------------------------------------------------------------------------------");
        
        for (Transaction transaction : transactions) {
            System.out.printf("%-10d %-20s %-30s %-15s %-15s %-10s $%-9.2f%n",
                            transaction.getId(),
                            truncateString(transaction.getUser().getFullName(), 20),
                            truncateString(transaction.getBook().getTitle(), 30),
                            transaction.getIssueDate().format(dateFormatter),
                            transaction.getDueDate().format(dateFormatter),
                            transaction.getStatus(),
                            transaction.getFineAmount());
        }
        System.out.println("---------------------------------------------------------------------------------");
    }
    
    /**
     * Truncate string to specified length
     */
    private String truncateString(String str, int maxLength) {
        if (str == null) return "N/A";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}
