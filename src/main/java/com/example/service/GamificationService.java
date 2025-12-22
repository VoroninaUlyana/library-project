package com.example.service;

import com.example.model.Book;
import com.example.model.BookRecord;
import com.example.model.UserAccount;
import com.example.repository.BookRepository;
import com.example.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GamificationService {

    private final BookRepository bookRepository;
    private final UserAccountRepository userRepository;

    public GamificationService(BookRepository bookRepository, UserAccountRepository userRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public record Achievement(String icon, String title, String description, boolean unlocked) {}

    public List<Achievement> checkAchievements(UserAccount user) {
        List<Achievement> achievements = new ArrayList<>();
        List<BookRecord> history = user.getBookHistory();

        List<String> readTitles = history.stream().map(BookRecord::getBookTitle).toList();
        List<Book> readBooks = new ArrayList<>();
        for (String t : readTitles) {
            readBooks.addAll(bookRepository.findByTitle(t));
        }

        boolean worm = history.size() >= 10;
        achievements.add(new Achievement("🐛", "Книжный червь", "Прочитано 10 книг", worm));

        boolean traveler = readBooks.stream().anyMatch(b -> b.getYear() < 1900);
        achievements.add(new Achievement("⏳", "Путешественник", "Книга до 1900 года", traveler));

        long genreCount = readBooks.stream().map(Book::getCategory).distinct().count();
        boolean omnivore = genreCount >= 5;
        achievements.add(new Achievement("🎨", "Всеядный", "Прочитано 5 жанров", omnivore));

        return achievements;
    }

    public List<UserAccount> getLeaderboard() {
        return userRepository.findAll().stream()
                .filter(u -> "READER".equalsIgnoreCase(u.getRole()))
                .sorted((u1, u2) -> Integer.compare(u2.getBookHistory().size(), u1.getBookHistory().size()))
                .limit(5)
                .collect(Collectors.toList());
    }
}