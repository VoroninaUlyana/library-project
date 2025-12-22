package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    private String password;
    private String role;
    private String fullName;
    private LocalDate registrationDate;
    private LocalDateTime lastLoginDate;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<BookRecord> bookHistory = new ArrayList<>();

    public UserAccount() {
        this.registrationDate = LocalDate.now();
    }

    public List<BookRecord> getActiveBooks() {
        return bookHistory.stream().filter(r -> !r.isReturned()).collect(Collectors.toList());
    }
    public List<String> getIssuedBookIds() {
        return getActiveBooks().stream().map(BookRecord::getBookTitle).collect(Collectors.toList());
    }
    public String getLastLoginFormatted() {
        return lastLoginDate != null ? lastLoginDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) : "Никогда";
    }
    public String getRegistrationDateFormatted() {
        return registrationDate != null ? registrationDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) : "";
    }
    private int readingGoal = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    public LocalDateTime getLastLoginDate() { return lastLoginDate; }
    public void setLastLoginDate(LocalDateTime lastLoginDate) { this.lastLoginDate = lastLoginDate; }
    public List<BookRecord> getBookHistory() { return bookHistory; }
    public void setBookHistory(List<BookRecord> bookHistory) { this.bookHistory = bookHistory; }
    public int getReadingGoal() { return readingGoal; }
    public void setReadingGoal(int readingGoal) { this.readingGoal = readingGoal; }

    public int getProgressPercent() {
        if (readingGoal <= 0) return 0;
        int readCount = bookHistory.size();
        int percent = (readCount * 100) / readingGoal;
        return Math.min(percent, 100);
    }
}