package com.example.service;

import com.example.model.Book;
import com.example.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public void addBook(Book book) {
        if (book.getAvailableQuantity() == 0) {
            book.setAvailableQuantity(book.getTotalQuantity());
        }
        bookRepository.save(book);
    }

    public boolean updateBookPrice(String title, double price) {
        List<Book> books = bookRepository.findByTitle(title); // Теперь тут список
        if (books.isEmpty()) return false;

        for (Book book : books) {
            book.setPrice(price);
            bookRepository.save(book);
        }
        return true;
    }

    public boolean issueBook(String title) {
        List<Book> books = bookRepository.findByTitle(title);
        for (Book book : books) {
            if (book.getAvailableQuantity() > 0) {
                book.setAvailableQuantity(book.getAvailableQuantity() - 1);
                bookRepository.save(book);
                return true;
            }
        }
        return false;
    }

    public void returnBook(String title) {
        List<Book> books = bookRepository.findByTitle(title);
        for (Book book : books) {
            if (book.getAvailableQuantity() < book.getTotalQuantity()) {
                book.setAvailableQuantity(book.getAvailableQuantity() + 1);
                bookRepository.save(book);
                return;
            }
        }
    }
}

