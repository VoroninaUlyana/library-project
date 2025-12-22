package com.example.service;

import com.example.model.Book;
import com.example.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.concurrent.ExecutorService;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final ExecutorService executorService;

    public BookService(BookRepository bookRepository, ExecutorService executorService) {
        this.bookRepository = bookRepository;
        this.executorService = executorService;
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

    public void orderBookAsync(String title, String username, UserService userService) {
        executorService.submit(() -> {
            try {
                System.out.println("Поток " + Thread.currentThread().getName() + " начал обработку заказа для: " + username);
                Thread.sleep(7000);

                boolean success = issueBook(title);
                if (success) {
                    userService.addIssuedBookToUser(username, title);
                    System.out.println("Книга '" + title + "' выдана пользователю " + username + " потоком " + Thread.currentThread().getName());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}

