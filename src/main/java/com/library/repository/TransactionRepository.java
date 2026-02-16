package com.library.repository;

import com.library.model.Transaction;
import com.library.model.User;
import com.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findByUser(User user);
    
    List<Transaction> findByUserId(Long userId);
    
    List<Transaction> findByBook(Book book);
    
    List<Transaction> findByBookId(Long bookId);
    
    List<Transaction> findByStatus(Transaction.TransactionStatus status);
    
    List<Transaction> findByUserIdAndStatus(Long userId, Transaction.TransactionStatus status);
    
    List<Transaction> findByBookIdAndStatus(Long bookId, Transaction.TransactionStatus status);
    
    List<Transaction> findByUserAndStatus(User user, Transaction.TransactionStatus status);
    
    long countByUserAndStatus(User user, Transaction.TransactionStatus status);
    
    List<Transaction> findByIssueDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Transaction> findByDueDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Transaction> findByReturnDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Transaction> findByIssueDateAfter(LocalDateTime date);
    
    List<Transaction> findByDueDateAfter(LocalDateTime date);
    
    List<Transaction> findByReturnDateAfter(LocalDateTime date);
    
    List<Transaction> findByDueDateBefore(LocalDateTime date);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'ISSUED' AND t.dueDate < :currentDate")
    List<Transaction> findOverdueTransactions(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'ISSUED' AND t.dueDate < :currentDate")
    long countOverdueTransactions(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate < :currentDate")
    List<Transaction> findOverdueTransactionsByUser(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate < :currentDate")
    long countOverdueTransactionsByUser(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'ISSUED'")
    List<Transaction> findIssuedTransactions();
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'ISSUED'")
    long countIssuedTransactions();
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'RETURNED'")
    List<Transaction> findReturnedTransactions();
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'RETURNED'")
    long countReturnedTransactions();
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.issueDate = :date")
    long countTransactionsIssuedOnDate(@Param("date") LocalDateTime date);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.returnDate = :date")
    long countTransactionsReturnedOnDate(@Param("date") LocalDateTime date);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.dueDate = :date")
    long countTransactionsDueOnDate(@Param("date") LocalDateTime date);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId ORDER BY t.issueDate DESC")
    List<Transaction> findTransactionsByUserOrderByIssueDateDesc(@Param("userId") Long userId);
    
    @Query("SELECT t FROM Transaction t WHERE t.book.id = :bookId ORDER BY t.issueDate DESC")
    List<Transaction> findTransactionsByBookOrderByIssueDateDesc(@Param("bookId") Long bookId);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = :status ORDER BY t.issueDate DESC")
    List<Transaction> findTransactionsByUserAndStatusOrderByIssueDateDesc(@Param("userId") Long userId, @Param("status") Transaction.TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE t.issueDate >= :startDate AND t.issueDate <= :endDate")
    List<Transaction> findTransactionsByIssueDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.issueDate >= :startDate AND t.issueDate <= :endDate")
    List<Transaction> findTransactionsByUserAndIssueDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'ISSUED' AND t.issueDate >= :startDate AND t.issueDate <= :endDate")
    List<Transaction> findIssuedTransactionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'RETURNED' AND t.returnDate >= :startDate AND t.returnDate <= :endDate")
    List<Transaction> findReturnedTransactionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED'")
    List<Transaction> findActiveTransactionsByUser(@Param("userId") Long userId);
    
    @Query("SELECT t FROM Transaction t WHERE t.book.id = :bookId AND t.status = 'ISSUED'")
    List<Transaction> findActiveTransactionsByBook(@Param("bookId") Long bookId);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.book.id = :bookId AND t.status = 'ISSUED'")
    List<Transaction> findActiveTransactionByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate < :currentDate")
    List<Transaction> findUserOverdueTransactions(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate < :currentDate")
    long countUserOverdueTransactions(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'RETURNED' AND t.returnDate >= :startDate AND t.returnDate <= :endDate")
    List<Transaction> findUserReturnedTransactionsByDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.book.id = :bookId AND t.status = 'RETURNED' AND t.returnDate >= :startDate AND t.returnDate <= :endDate")
    List<Transaction> findBookReturnedTransactionsByDateRange(@Param("bookId") Long bookId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.issueDate >= :startDate AND t.issueDate <= :endDate")
    List<Transaction> findUserIssuedTransactionsByDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.book.id = :bookId AND t.status = 'ISSUED' AND t.issueDate >= :startDate AND t.issueDate <= :endDate")
    List<Transaction> findBookIssuedTransactionsByDateRange(@Param("bookId") Long bookId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.issueDate >= :startDate AND t.issueDate <= :endDate")
    List<Transaction> findTransactionHistoryByUser(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.book.id = :bookId AND t.issueDate >= :startDate AND t.issueDate <= :endDate")
    List<Transaction> findTransactionHistoryByBook(@Param("bookId") Long bookId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.book.id = :bookId")
    List<Transaction> findTransactionsByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.book.id = :bookId AND t.status = :status")
    List<Transaction> findTransactionsByUserAndBookAndStatus(@Param("userId") Long userId, @Param("bookId") Long bookId, @Param("status") Transaction.TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE " +
           "(:userId IS NULL OR t.user.id = :userId) AND " +
           "(:bookId IS NULL OR t.book.id = :bookId) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:startDate IS NULL OR t.issueDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.issueDate <= :endDate)")
    List<Transaction> findTransactionsWithMultipleCriteria(@Param("userId") Long userId, 
                                                           @Param("bookId") Long bookId, 
                                                           @Param("status") Transaction.TransactionStatus status, 
                                                           @Param("startDate") LocalDateTime startDate, 
                                                           @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE " +
           "(:userId IS NULL OR t.user.id = :userId) AND " +
           "(:bookId IS NULL OR t.book.id = :bookId) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:startDate IS NULL OR t.issueDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.issueDate <= :endDate)")
    long countTransactionsWithMultipleCriteria(@Param("userId") Long userId, 
                                               @Param("bookId") Long bookId, 
                                               @Param("status") Transaction.TransactionStatus status, 
                                               @Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate BETWEEN :startDate AND :endDate")
    List<Transaction> findUserDueTransactionsByDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'ISSUED' AND t.dueDate BETWEEN :startDate AND :endDate")
    List<Transaction> findDueTransactionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'ISSUED' AND t.dueDate < :currentDate")
    List<Transaction> findOverdueTransactionsBefore(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate < :currentDate")
    List<Transaction> findUserOverdueTransactionsBefore(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'ISSUED' AND t.dueDate > :currentDate")
    List<Transaction> findDueTransactionsAfter(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate > :currentDate")
    List<Transaction> findUserDueTransactionsAfter(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED'")
    long countActiveTransactionsByUser(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user.id = :userId AND t.status = 'ISSUED' AND t.dueDate < :currentDate")
    long hasUserOverdueBooks(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
}
