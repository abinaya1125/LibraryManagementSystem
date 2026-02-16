package com.library.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.library.model.Book;


@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    Optional<Book> findByTitle(String title);
    
    Optional<Book> findByIsbn(String isbn);
    
    boolean existsByIsbn(String isbn);
    
    List<Book> findByAuthor(String author);
    
    List<Book> findByCategory(String category);
    
    List<Book> findByPublisher(String publisher);
    
    List<Book> findByPublicationYear(Integer publicationYear);
    
    List<Book> findByAvailableCopiesGreaterThan(Integer availableCopies);
    
    List<Book> findByAvailableCopiesEquals(Integer availableCopies);
    
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Book> findByTitleContainingIgnoreCase(@Param("title") String title);
    
    @Query("SELECT b FROM Book b WHERE LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))")
    List<Book> findByAuthorContainingIgnoreCase(@Param("author") String author);
    
    @Query("SELECT b FROM Book b WHERE LOWER(b.category) LIKE LOWER(CONCAT('%', :category, '%'))")
    List<Book> findByCategoryContainingIgnoreCase(@Param("category") String category);
    
    @Query("SELECT b FROM Book b WHERE b.publicationYear BETWEEN :startYear AND :endYear ORDER BY b.publicationYear")
    List<Book> findByPublicationYearBetween(@Param("startYear") Integer startYear, 
                                           @Param("endYear") Integer endYear);
    
    List<Book> findByTotalCopiesBetween(Integer minCopies, Integer maxCopies);
    
    long count();
    
    long countByCategory(String category);
    
    long countByAuthor(String author);
    
    long countByAvailableCopiesGreaterThan(Integer availableCopies);
    
    long countByAvailableCopiesEquals(Integer availableCopies);
    
    @Query("SELECT b FROM Book b ORDER BY LOWER(b.title)")
    List<Book> findAllByOrderByTitleAsc();
    
    @Query("SELECT b FROM Book b ORDER BY LOWER(b.author)")
    List<Book> findAllByOrderByAuthorAsc();
    
    List<Book> findAllByOrderByPublicationYearDesc();
    
    List<Book> findAllByOrderByTotalCopiesDesc();
    
    List<Book> findAllByOrderByAvailableCopiesDesc();
    
    List<Book> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT b FROM Book b WHERE " +
           "(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
           "(:category IS NULL OR LOWER(b.category) LIKE LOWER(CONCAT('%', :category, '%'))) AND " +
           "(:publisher IS NULL OR LOWER(b.publisher) LIKE LOWER(CONCAT('%', :publisher, '%'))) AND " +
           "(:minYear IS NULL OR b.publicationYear >= :minYear) AND " +
           "(:maxYear IS NULL OR b.publicationYear <= :maxYear) AND " +
           "(:onlyAvailable IS NULL OR :onlyAvailable = false OR b.availableCopies > 0)")
    List<Book> findBooksWithMultipleCriteria(@Param("title") String title,
                                            @Param("author") String author,
                                            @Param("category") String category,
                                            @Param("publisher") String publisher,
                                            @Param("minYear") Integer minYear,
                                            @Param("maxYear") Integer maxYear,
                                            @Param("onlyAvailable") Boolean onlyAvailable);
    
    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.category) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Book> searchBooks(@Param("searchTerm") String searchTerm);
}
