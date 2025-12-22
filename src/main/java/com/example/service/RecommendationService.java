package com.example.service;

import com.example.model.Book;
import com.example.model.UserAccount;
import com.example.repository.BookRepository;
import com.example.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class RecommendationService {

    private final BookRepository bookRepository;
    private final UserAccountRepository userRepository;

    public RecommendationService(BookRepository bookRepository, UserAccountRepository userRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public List<Book> getRecommendations(String username) {
        UserAccount user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return Collections.emptyList();

        List<Book> smartRecs = bookRepository.findRecommendationsForUser(user.getId());

        if (!smartRecs.isEmpty()) {
            return smartRecs;
        }

        if (!user.getBookHistory().isEmpty()) {
            String lastReadBookTitle = user.getBookHistory().get(0).getBookTitle();

            List<Book> books = bookRepository.findByTitle(lastReadBookTitle);
            if (!books.isEmpty()) {
                Book lastBook = books.get(0);
                return bookRepository.findTop3ByGenre(lastBook.getCategory(), user.getId());
            }
        }

        return bookRepository.findAll().stream().limit(3).toList();
    }
}