package com.example.service;

import com.example.model.BookRecord;
import com.example.model.UserAccount;
import com.example.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserAccountRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserAccount> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<UserAccount> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean addUser(UserAccount u) {
        if (userRepository.findByUsername(u.getUsername()).isPresent()) {
            return false;
        }
        u.setPassword(passwordEncoder.encode(u.getPassword()));
        userRepository.save(u);
        return true;
    }

    public void updateLastLogin(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setLastLoginDate(LocalDateTime.now());
            userRepository.save(u);
        });
    }

    public void addIssuedBookToUser(String username, String bookTitle) {
        userRepository.findByUsername(username).ifPresent(user -> {
            BookRecord record = new BookRecord(user, bookTitle);
            user.getBookHistory().add(record);
            userRepository.save(user);
        });
    }

    public boolean returnBookFromUser(String username, String title) {
        UserAccount user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            for (BookRecord record : user.getBookHistory()) {
                if (record.getBookTitle().equalsIgnoreCase(title) && !record.isReturned()) {
                    record.returnBook();
                    userRepository.save(user);
                    return true;
                }
            }
        }
        return false;
    }

    public void updateGoal(String username, int goal) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setReadingGoal(goal);
            userRepository.save(u);
        });
    }
}