package com.library.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.model.Book;
import com.library.model.Transaction;
import com.library.model.User;
import com.library.repository.BookRepository;
import com.library.repository.TransactionRepository;
import com.library.repository.UserRepository;

@Service
@Transactional
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    
    private static final int DEFAULT_ISSUE_PERIOD_DAYS = 14;
    private static final BigDecimal FINE_PER_DAY = BigDecimal.valueOf(1.0);
    private static final int MAX_BOOKS_PER_USER = 5;
    
    @Autowired
    public TransactionService(TransactionRepository transactionRepository, 
                             UserRepository userRepository, 
                             BookRepository bookRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }
    
    @Transactional
    public Optional<Transaction> issueBook(Long userId, Long bookId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty() || !userOpt.get().getIsActive()) {
            return Optional.empty();
        }
        
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isEmpty() || !bookOpt.get().isAvailable()) {
            return Optional.empty();
        }
        
        User user = userOpt.get();
        Book book = bookOpt.get();
        
        long currentIssuedBooks = transactionRepository.countByUserAndStatus(user, Transaction.TransactionStatus.ISSUED);
        if (currentIssuedBooks >= MAX_BOOKS_PER_USER) {
            return Optional.empty();
        }
        
        long overdueBookCount = transactionRepository.countUserOverdueTransactions(userId, LocalDateTime.now());
        if (overdueBookCount > 0) {
            return Optional.empty();
        }
        
        Transaction transaction = new Transaction(user, book);
        transaction.setDueDate(LocalDateTime.now().plusDays(DEFAULT_ISSUE_PERIOD_DAYS));
        
        if (!book.issueBook()) {
            return Optional.empty();
        }
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        bookRepository.save(book);
        
        return Optional.of(savedTransaction);
    }
    
    public Optional<Transaction> returnBook(Long transactionId) {
        Optional<Transaction> transactionOpt = transactionRepository.findById(transactionId);
        
        if (transactionOpt.isPresent()) {
            Transaction transaction = transactionOpt.get();
            
            if (transaction.getStatus() == Transaction.TransactionStatus.RETURNED) {
                return Optional.empty();
            }
            
            transaction.returnBook();
            Book book = transaction.getBook();
            book.returnBook();
            
            Transaction savedTransaction = transactionRepository.save(transaction);
            bookRepository.save(book);
            
            return Optional.of(savedTransaction);
        }
        
        return Optional.empty();
    }
    
    @Transactional(readOnly = true)
    public Optional<Transaction> getTransactionById(Long transactionId) {
        return transactionRepository.findById(transactionId);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByUser(Long userId) {
        return transactionRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByBook(Long bookId) {
        return transactionRepository.findByBookId(bookId);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByStatus(Transaction.TransactionStatus status) {
        return transactionRepository.findByStatus(status);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getIssuedTransactions() {
        return transactionRepository.findByStatus(Transaction.TransactionStatus.ISSUED);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getReturnedTransactions() {
        return transactionRepository.findByStatus(Transaction.TransactionStatus.RETURNED);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getOverdueTransactions() {
        return transactionRepository.findOverdueTransactions(LocalDateTime.now());
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getActiveTransactionsByUser(Long userId) {
        return transactionRepository.findActiveTransactionsByUser(userId);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionHistoryByUser(Long userId) {
        return transactionRepository.findTransactionHistoryByUser(
                userId, 
                LocalDateTime.of(2000, Month.JANUARY, 1, 0, 0), 
                LocalDateTime.now()
        );
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByIssueDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.findByIssueDateBetween(startDate, endDate);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByDueDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.findByDueDateBetween(startDate, endDate);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByReturnDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.findByReturnDateBetween(startDate, endDate);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsDueToday() {
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime startOfDay = today.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = today.toLocalDate().atTime(23, 59, 59);
        return transactionRepository.findByDueDateBetween(startOfDay, endOfDay);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsDueSoon(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endDate = now.plusDays(days);
        return transactionRepository.findDueTransactionsByDateRange(now, endDate);
    }
    
    @Transactional(readOnly = true)
    public List<Transaction> transactionsWithFines() {
        return transactionRepository.findIssuedTransactions().stream()
                .filter(t -> t.getFineAmount().compareTo(BigDecimal.ZERO) > 0)
                .collect(java.util.stream.Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public BigDecimal calculateFine(Long transactionId) {
        Optional<Transaction> transactionOpt = transactionRepository.findById(transactionId);
        
        if (transactionOpt.isPresent()) {
            Transaction transaction = transactionOpt.get();
            if (transaction.isOverdue()) {
                long overdueDays = transaction.getDaysOverdue();
                return FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
            }
        }
        
        return BigDecimal.ZERO;
    }
    
    @Transactional(readOnly = true)
    public boolean hasUserOverdueBooks(Long userId) {
        return transactionRepository.countUserOverdueTransactions(userId, LocalDateTime.now()) > 0;
    }
    
    @Transactional(readOnly = true)
    public boolean hasUserReachedBookLimit(Long userId) {
        return transactionRepository.countActiveTransactionsByUser(userId) >= MAX_BOOKS_PER_USER;
    }
    
    @Transactional(readOnly = true)
    public long countIssuedTransactions() {
        return transactionRepository.countIssuedTransactions();
    }
    
    @Transactional(readOnly = true)
    public long countReturnedTransactions() {
        return transactionRepository.countReturnedTransactions();
    }
    
    @Transactional(readOnly = true)
    public long countOverdueTransactions() {
        return transactionRepository.countOverdueTransactions(LocalDateTime.now());
    }
    
    @Transactional(readOnly = true)
    public long[] getDashboardStatistics() {
        long totalTransactions = transactionRepository.count();
        long issuedBooks = countIssuedTransactions();
        long returnedBooks = countReturnedTransactions();
        long overdueBooks = countOverdueTransactions();
        
        return new long[]{totalTransactions, issuedBooks, returnedBooks, overdueBooks};
    }
    
    @Transactional(readOnly = true)
    public BigDecimal getTotalFineCollected() {
        List<Transaction> returnedTransactions =
                transactionRepository.findByStatus(Transaction.TransactionStatus.RETURNED);
        
        return returnedTransactions.stream()
                .map(Transaction::getFineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal getExpectedFineAmount() {
        List<Transaction> overdueTransactions = getOverdueTransactions();
        
        return overdueTransactions.stream()
                .map(Transaction::getExpectedFine)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
