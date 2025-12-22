package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "book_records")
public class BookRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bookTitle;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserAccount user;

    private LocalDate issueDate;
    private LocalDate returnDate;

    public BookRecord() {}

    public BookRecord(UserAccount user, String bookTitle) {
        this.user = user;
        this.bookTitle = bookTitle;
        this.issueDate = LocalDate.now();
    }

    public void returnBook() {
        this.returnDate = LocalDate.now();
    }
    public boolean isReturned() {
        return returnDate != null;
    }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }

    public String getFormattedIssueDate() {
        return issueDate != null ? issueDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) : "";
    }
    public String getFormattedReturnDate() {
        return returnDate != null ? returnDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) : "-";
    }
}