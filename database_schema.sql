-- Library Management System Database Schema
-- MySQL Database

-- Create Database (if not exists)
CREATE DATABASE IF NOT EXISTS library_management_system;
USE library_management_system;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS users;

-- Create Users Table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    
    CONSTRAINT chk_email CHECK (email LIKE '%@%.%'),
    CONSTRAINT chk_phone CHECK (phone REGEXP '^[0-9+()-]*$')
);

-- Create Books Table
CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    publisher VARCHAR(100),
    publication_year INT,
    category VARCHAR(50),
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_total_copies CHECK (total_copies > 0),
    CONSTRAINT chk_available_copies CHECK (available_copies >= 0 AND available_copies <= total_copies),
    CONSTRAINT chk_publication_year CHECK (publication_year > 0 AND publication_year <= 2024)
);

-- Create Transactions Table
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP NOT NULL,
    return_date TIMESTAMP NULL,
    fine_amount DECIMAL(10, 2) DEFAULT 0.00,
    status ENUM('ISSUED', 'RETURNED', 'OVERDUE') NOT NULL DEFAULT 'ISSUED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    
    CONSTRAINT chk_due_date CHECK (due_date > issue_date),
    CONSTRAINT chk_fine_amount CHECK (fine_amount >= 0),
    CONSTRAINT chk_return_date CHECK (return_date IS NULL OR return_date >= issue_date)
);

-- Create Indexes for better performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_books_isbn ON books(isbn);
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_book_id ON transactions(book_id);
CREATE INDEX idx_transactions_status ON transactions(status);
CREATE INDEX idx_transactions_due_date ON transactions(due_date);

-- Insert Sample Data

-- Insert Admin User (password: admin123)
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('admin', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'System Administrator', 'admin@library.com', '1234567890', 'ADMIN');

-- Insert Regular Users (password: user123)
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('john_doe', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'John Doe', 'john.doe@email.com', '9876543210', 'USER'),
('jane_smith', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'Jane Smith', 'jane.smith@email.com', '9876543211', 'USER'),
('bob_wilson', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'Bob Wilson', 'bob.wilson@email.com', '9876543212', 'USER');

-- Insert Sample Books
INSERT INTO books (title, author, isbn, publisher, publication_year, category, total_copies, available_copies) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '978-0-7432-7356-5', 'Scribner', 1925, 'Fiction', 5, 5),
('To Kill a Mockingbird', 'Harper Lee', '978-0-06-112008-4', 'J.B. Lippincott & Co.', 1960, 'Fiction', 3, 3),
('1984', 'George Orwell', '978-0-452-28423-4', 'Secker & Warburg', 1949, 'Dystopian Fiction', 4, 4),
('Pride and Prejudice', 'Jane Austen', '978-0-14-143951-8', 'T. Egerton', 1813, 'Romance', 2, 2),
('The Catcher in the Rye', 'J.D. Salinger', '978-0-316-76948-0', 'Little, Brown and Company', 1951, 'Fiction', 3, 3),
('Animal Farm', 'George Orwell', '978-0-452-28424-1', 'Secker & Warburg', 1945, 'Political Satire', 2, 2),
('Brave New World', 'Aldous Huxley', '978-0-06-085052-4', 'Chatto & Windus', 1932, 'Dystopian Fiction', 3, 3),
('The Hobbit', 'J.R.R. Tolkien', '978-0-547-92822-7', 'George Allen & Unwin', 1937, 'Fantasy', 4, 4),
('Harry Potter and the Sorcerer\'s Stone', 'J.K. Rowling', '978-0-439-70818-8', 'Bloomsbury', 1997, 'Fantasy', 5, 5),
('The Da Vinci Code', 'Dan Brown', '978-0-385-50420-5', 'Doubleday', 2003, 'Mystery', 3, 3);

-- Insert Sample Transactions
INSERT INTO transactions (user_id, book_id, due_date, status) VALUES
(2, 1, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 14 DAY), 'ISSUED'),
(2, 3, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 14 DAY), 'RETURNED'),
(3, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 5 DAY), 'OVERDUE'),
(4, 5, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 14 DAY), 'ISSUED'),
(4, 7, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 14 DAY), 'ISSUED');

-- Update return dates for returned books
UPDATE transactions SET return_date = DATE_ADD(issue_date, INTERVAL 7 DAY), status = 'RETURNED' WHERE id = 2;

-- Update available copies for issued books
UPDATE books SET available_copies = available_copies - 1 WHERE id IN (1, 5, 7);
UPDATE books SET available_copies = available_copies + 1 WHERE id = 3; -- Book 3 was returned

-- Display Summary
SELECT 'Database setup completed successfully!' as message;
SELECT COUNT(*) as total_users FROM users;
SELECT COUNT(*) as total_books FROM books;
SELECT COUNT(*) as total_transactions FROM transactions;
SELECT COUNT(*) as issued_books FROM transactions WHERE status = 'ISSUED';
