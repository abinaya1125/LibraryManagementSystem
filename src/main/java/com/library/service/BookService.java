package com.library.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.model.Book;
import com.library.repository.BookRepository;

@Service
@Transactional
public class BookService {
    
    private final BookRepository bookRepository;
    
    @Autowired
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    
    public Optional<Book> addBook(String title, String author, String isbn, String publisher, 
                                 Integer publicationYear, String category, Integer totalCopies) {
        if (bookRepository.existsByIsbn(isbn)) {
            return Optional.empty();
        }
        
        Book newBook = new Book(title, author, isbn);
        newBook.setPublisher(publisher);
        newBook.setPublicationYear(publicationYear);
        newBook.setCategory(category);
        newBook.setTotalCopies(totalCopies);
        newBook.setAvailableCopies(totalCopies);
        
        Book savedBook = bookRepository.save(newBook);
        
        return Optional.of(savedBook);
    }
    
    public Optional<Book> updateBook(Long bookId, String title, String author, String publisher,
                                    Integer publicationYear, String category, Integer totalCopies) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            
            int copyDifference = totalCopies - book.getTotalCopies();
            
            book.setTitle(title);
            book.setAuthor(author);
            book.setPublisher(publisher);
            book.setPublicationYear(publicationYear);
            book.setCategory(category);
            book.setTotalCopies(totalCopies);
            
            int newAvailableCopies = book.getAvailableCopies() + copyDifference;
            newAvailableCopies = Math.max(0, Math.min(newAvailableCopies, totalCopies));
            book.setAvailableCopies(newAvailableCopies);
            
            Book updatedBook = bookRepository.save(book);
            return Optional.of(updatedBook);
        }
        
        return Optional.empty();
    }
    
    public boolean deleteBook(Long bookId) {
        if (bookRepository.existsById(bookId)) {
            bookRepository.deleteById(bookId);
            return true;
        }
        return false;
    }
    
    @Transactional(readOnly = true)
    public Optional<Book> getBookById(Long bookId) {
        return bookRepository.findById(bookId);
    }
    
    @Transactional(readOnly = true)
    public Optional<Book> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }
    
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<Book> getAllBooksSortedByTitle() {
        return bookRepository.findAllByOrderByTitleAsc();
    }
    
    @Transactional(readOnly = true)
    public List<Book> getAllBooksSortedByAuthor() {
        return bookRepository.findAllByOrderByAuthorAsc();
    }
    
    @Transactional(readOnly = true)
    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailableCopiesGreaterThan(0);
    }
    
    @Transactional(readOnly = true)
    public List<Book> getUnavailableBooks() {
        return bookRepository.findByAvailableCopiesEquals(0);
    }
    
    @Transactional(readOnly = true)
    public List<Book> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }
    
    @Transactional(readOnly = true)
    public List<Book> searchBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }
    
    @Transactional(readOnly = true)
    public List<Book> searchBooksByCategory(String category) {
        return bookRepository.findByCategoryContainingIgnoreCase(category);
    }
    
    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthor(String author) {
        return bookRepository.findByAuthor(author);
    }
    
    @Transactional(readOnly = true)
    public List<Book> getBooksByCategory(String category) {
        return bookRepository.findByCategory(category);
    }
    
    @Transactional(readOnly = true)
    public List<Book> getBooksByPublisher(String publisher) {
        return bookRepository.findByPublisher(publisher);
    }
    
    @Transactional(readOnly = true)
    public List<Book> getBooksByPublicationYear(Integer publicationYear) {
        return bookRepository.findByPublicationYear(publicationYear);
    }
    
    @Transactional(readOnly = true)
    public List<Book> getBooksByYearRange(Integer startYear, Integer endYear) {
        return bookRepository.findByPublicationYearBetween(startYear, endYear);
    }
    
    @Transactional(readOnly = true)
    public List<Book> searchBooks(String searchTerm) {
        return bookRepository.searchBooks(searchTerm);
    }
    
    @Transactional(readOnly = true)
    public List<Book> searchBooksWithMultipleCriteria(String title, String author, String category,
                                                     String publisher, Integer minYear, Integer maxYear,
                                                     Boolean onlyAvailable) {
        return bookRepository.findBooksWithMultipleCriteria(title, author, category, publisher, 
                                                           minYear, maxYear, onlyAvailable);
    }
    
    @Transactional(readOnly = true)
    public boolean isBookAvailable(Long bookId) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        return bookOpt.map(Book::isAvailable).orElse(false);
    }
    
    public boolean issueBook(Long bookId) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            if (book.issueBook()) {
                bookRepository.save(book);
                return true;
            }
        }
        
        return false;
    }
    
    public boolean returnBook(Long bookId) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            if (book.returnBook()) {
                bookRepository.save(book);
                return true;
            }
        }
        
        return false;
    }
    
    @Transactional(readOnly = true)
    public long countTotalBooks() {
        return bookRepository.count();
    }
    
    @Transactional(readOnly = true)
    public long countAvailableBooks() {
        return bookRepository.countByAvailableCopiesGreaterThan(0);
    }
    
    @Transactional(readOnly = true)
    public long countUnavailableBooks() {
        return bookRepository.countByAvailableCopiesEquals(0);
    }
    
    @Transactional(readOnly = true)
    public long countBooksByCategory(String category) {
        return bookRepository.countByCategory(category);
    }
    
    @Transactional(readOnly = true)
    public long countBooksByAuthor(String author) {
        return bookRepository.countByAuthor(author);
    }
    
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return bookRepository.findAll().stream()
                .map(Book::getCategory)
                .filter(category -> category != null && !category.trim().isEmpty())
                .distinct()
                .sorted()
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<String> getAllAuthors() {
        return bookRepository.findAll().stream()
                .map(Book::getAuthor)
                .filter(author -> author != null && !author.trim().isEmpty())
                .distinct()
                .sorted()
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<String> getAllPublishers() {
        return bookRepository.findAll().stream()
                .map(Book::getPublisher)
                .filter(publisher -> publisher != null && !publisher.trim().isEmpty())
                .distinct()
                .sorted()
                .toList();
    }
}
