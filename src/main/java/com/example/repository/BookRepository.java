package com.example.repository;

import com.example.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitle(String title);

    @Query(value = """
        SELECT * FROM books b
        WHERE b.category = :category 
        AND b.title NOT IN (
            SELECT br.book_title FROM book_records br WHERE br.user_id = :userId
        )
        ORDER BY RANDOM() LIMIT 3
        """, nativeQuery = true)
    List<Book> findTop3ByGenre(@Param("category") String category, @Param("userId") Long userId);

    @Query(value = """
        SELECT DISTINCT b.* FROM books b
        JOIN book_records br ON b.title = br.book_title
        WHERE br.user_id IN (
            -- Шаг 1: Находим пользователей, которые читали те же книги (по названию)
            SELECT DISTINCT br2.user_id FROM book_records br2
            WHERE br2.book_title IN (
                SELECT br3.book_title FROM book_records br3 WHERE br3.user_id = :userId
            )
            AND br2.user_id != :userId
        )
        AND b.title NOT IN (
            -- Шаг 2: Исключаем книги, которые наш юзер УЖЕ прочитал
            SELECT br4.book_title FROM book_records br4 WHERE br4.user_id = :userId
        )
        LIMIT 5
        """, nativeQuery = true)
    List<Book> findRecommendationsForUser(@Param("userId") Long userId);

    @Query("SELECT b.category, COUNT(br) FROM Book b JOIN BookRecord br ON b.title = br.bookTitle GROUP BY b.category")
    List<Object[]> findGenreStats();
}