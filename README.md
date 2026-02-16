# Library Management System

A console-based Library Management System built with Java 17, Spring Framework, JPA (Hibernate), and MySQL.

## Features

### Authentication
- Admin and User login with role-based access
- BCrypt password encryption
- User account management

### Book Management (Admin only)
- Add new books
- Update book information
- Delete books
- View all books
- Search books by title, author, category, or publisher

### User Management (Admin only)
- Add new users
- Update user information
- Delete users
- View all users
- Search users by username, name, or email

### Transactions
- Issue books to users
- Return books
- Track due dates
- Calculate fines for overdue books ($1 per day)
- Prevent issuing if stock is unavailable
- Maximum 5 books per user

### Dashboard
- View library statistics
- Total books, users, and transactions
- Available and issued books
- Overdue books tracking

## Technology Stack

- **Java 17** - Programming language
- **Spring Framework 5.3.31** - Dependency injection and transaction management
- **Spring Data JPA** - Data access layer
- **Hibernate 5.6.15** - JPA implementation
- **MySQL 8.0.33** - Database
- **Maven** - Build and dependency management
- **BCrypt** - Password encryption
- **HikariCP** - Connection pooling

## Project Structure

```
LibraryManagementSystem/
│
├── src/main/java/com/library/
│   ├── config/
│   │   └── JpaConfig.java              # JPA and database configuration
│   ├── model/
│   │   ├── User.java                   # User entity
│   │   ├── Book.java                   # Book entity
│   │   └── Transaction.java            # Transaction entity
│   ├── repository/
│   │   ├── UserRepository.java         # User data access
│   │   ├── BookRepository.java         # Book data access
│   │   └── TransactionRepository.java  # Transaction data access
│   ├── service/
│   │   ├── AuthService.java            # Authentication and user management
│   │   ├── BookService.java            # Book management logic
│   │   ├── UserService.java            # User management logic
│   │   └── TransactionService.java     # Transaction management logic
│   ├── ui/
│   │   └── ConsoleUI.java              # Console user interface
│   └── main/
│       └── LibraryApplication.java     # Main application class
│
├── src/main/resources/
│   └── application.properties          # Application configuration
│
├── database_schema.sql                 # Database schema and sample data
├── pom.xml                            # Maven configuration
└── README.md                          # This file
```

## Prerequisites

1. **Java 17** or higher
2. **MySQL 8.0** or higher
3. **Maven 3.6** or higher

## Database Setup

1. **Create MySQL Database**
   ```sql
   CREATE DATABASE library_management_system;
   ```

2. **Import Database Schema**
   - Run the `database_schema.sql` file to create tables and insert sample data
   - You can use MySQL Workbench, phpMyAdmin, or command line:
   ```bash
   mysql -u root -p library_management_system < database_schema.sql
   ```

3. **Default Users**
   - **Admin**: username `admin`, password `admin123`
   - **Users**: username `john_doe`, `jane_smith`, `bob_wilson`, password `user123`

## Configuration

### Database Connection

Update the database credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_management_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## How to Run

### Method 1: Using Maven

1. **Navigate to project directory**
   ```bash
   cd LibraryManagementSystem
   ```

2. **Compile the project**
   ```bash
   mvn clean compile
   ```

3. **Run the application**
   ```bash
   mvn exec:java -Dexec.mainClass="com.library.main.LibraryApplication"
   ```

### Method 2: Using Maven Exec Plugin (Recommended)

1. **Build and run in one command**
   ```bash
   mvn clean compile exec:java
   ```

### Method 3: Using IDE

1. **Import the project** as a Maven project in your IDE (IntelliJ, Eclipse, etc.)
2. **Locate the main class**: `com.library.main.LibraryApplication`
3. **Run the main class** from your IDE

## Usage

### Starting the Application

1. Run the application using one of the methods above
2. You will see the welcome screen:
   ```
   ===================================
     LIBRARY MANAGEMENT SYSTEM
   ===================================

   MAIN MENU
   1. Login
   2. Exit
   Enter your choice:
   ```

### Login Credentials

- **Admin Login**: username `admin`, password `admin123`
- **User Login**: username `john_doe`, password `user123`

### Admin Features

After admin login, you can access:
- **Manage Books**: Add, update, delete, view, and search books
- **Manage Users**: Add, update, delete, view, and search users
- **View Transactions**: View all transactions, issued books, overdue books
- **View Dashboard**: Library statistics and reports

### User Features

After user login, you can access:
- **View All Books**: Browse the complete book catalog
- **Search Books**: Find books by title, author, category, or publisher
- **Issue Book**: Borrow available books (maximum 5 at a time)
- **Return Book**: Return borrowed books with fine calculation
- **My Issued Books**: View currently borrowed books
- **My Transaction History**: View complete borrowing history

## Business Rules

### Book Issuing Rules
- Maximum 5 books per user
- Cannot issue books if user has overdue books
- Book must be available (available_copies > 0)
- Default issue period: 14 days

### Fine Calculation
- Fine rate: $1 per day after due date
- Fine is calculated automatically when book is returned

### User Roles
- **Admin**: Full access to all features
- **User**: Can view books, issue/return books, view personal transactions

## API Documentation

### Service Layer

#### AuthService
- `authenticate(username, password)` - User authentication
- `registerUser(...)` - Register new user
- `changePassword(userId, currentPassword, newPassword)` - Change password

#### BookService
- `addBook(...)` - Add new book
- `updateBook(...)` - Update book details
- `deleteBook(bookId)` - Delete book
- `searchBooks(searchTerm)` - Search books

#### TransactionService
- `issueBook(userId, bookId)` - Issue book to user
- `returnBook(transactionId)` - Return book
- `getOverdueTransactions()` - Get overdue books

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Check MySQL service is running
   - Verify database credentials in `application.properties`
   - Ensure database `library_management_system` exists

2. **Class Not Found Error**
   - Run `mvn clean compile` to compile all classes
   - Check Java version (requires Java 17+)

3. **Port Already in Use**
   - This is a console application, no web server is used
   - If you see port errors, check for other MySQL connections

4. **SQL Syntax Error**
   - Ensure you're using MySQL 8.0+
   - Run the `database_schema.sql` file to create proper tables

### Logging

The application logs SQL queries and application events. Check the console output for detailed error messages.

## Development

### Adding New Features

1. **Add new entities** in the `model` package
2. **Create repositories** extending `JpaRepository`
3. **Implement services** with business logic
4. **Update ConsoleUI** for user interaction

### Database Changes

1. **Update entity classes** with new fields
2. **Create SQL migration scripts**
3. **Update JpaConfig** if needed

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is for educational purposes. Feel free to use and modify as needed.

## Support

For issues and questions:
1. Check the troubleshooting section
2. Review the logs for error messages
3. Verify database setup and configuration

---

**Happy Coding! 📚**
