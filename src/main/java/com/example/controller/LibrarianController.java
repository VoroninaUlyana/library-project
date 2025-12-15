package com.example.controller;

import com.example.model.Book;
import com.example.model.UserAccount;
import com.example.service.BookService;
import com.example.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.example.service.AnalyticsService;

import java.util.List;

@Controller
@RequestMapping("/librarian")
public class LibrarianController {

    private final BookService bookService;
    private final UserService userService;
    private final AnalyticsService analyticsService;

    public LibrarianController(BookService bookService, UserService userService, AnalyticsService analyticsService) {
        this.bookService = bookService;
        this.userService = userService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/books")
    public String booksList(Model model) {
        List<Book> books = bookService.getAllBooks();
        model.addAttribute("books", books);
        return "librarian_books";
    }

    @GetMapping("/addBook")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        return "add_book";
    }

    @PostMapping("/addBook")
    public String addBook(@Valid @ModelAttribute Book book,
                          BindingResult bindingResult,
                          Model model) {

        if (bindingResult.hasErrors()) {
            return "add_book";
        }

        bookService.addBook(book);
        return "redirect:/librarian/books";
    }

    @GetMapping("/updatePrice")
    public String showUpdatePriceForm(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "update_price";
    }

    @PostMapping("/updatePrice")
    public String updatePrice(@RequestParam String title, @RequestParam double price, Model model) {
        boolean updated = bookService.updateBookPrice(title, price);
        if (updated) {
            model.addAttribute("msg", "Цена книги обновлена");
        } else {
            model.addAttribute("error", "Книга не найдена");
        }
        model.addAttribute("books", bookService.getAllBooks());
        return "update_price";
    }

    @GetMapping("/issueBook")
    public String issueBookForm(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        List<UserAccount> readers = userService.getAllUsers().stream()
                .filter(u -> "READER".equalsIgnoreCase(u.getRole())).toList();
        model.addAttribute("users", readers);
        return "issue_book";
    }

    @PostMapping("/issueBook")
    public String issueBook(@RequestParam String title, @RequestParam String username, Model model) {
        boolean issued = bookService.issueBook(title);
        if (issued) {
            userService.addIssuedBookToUser(username, title);
            model.addAttribute("msg", "Книга успешно выдана читателю");
        } else {
            model.addAttribute("error", "Книга не найдена или закончились экземпляры");
        }
        model.addAttribute("books", bookService.getAllBooks());
        List<UserAccount> readers = userService.getAllUsers().stream()
                .filter(u -> "READER".equalsIgnoreCase(u.getRole())).toList();
        model.addAttribute("users", readers);
        return "issue_book";
    }

    @PostMapping("/returnBookFromProfile")
    public String returnBookFromProfile(@RequestParam String username,
                                        @RequestParam String title,
                                        Model model) {
        boolean success = userService.returnBookFromUser(username, title);

        if (success) {
            bookService.returnBook(title);
        }
        return "redirect:/librarian/reader/" + username;
    }

    @GetMapping("/readers")
    public String readerList(Model model) {
        List<UserAccount> readers = userService.getAllUsers().stream()
                .filter(u -> "READER".equalsIgnoreCase(u.getRole())).toList();
        model.addAttribute("readers", readers);
        return "reader_list";
    }

    @GetMapping("/reader/{username}")
    public String viewReaderAccount(@PathVariable String username, Model model) {
        UserAccount reader = userService.findByUsername(username).orElse(null);
        if (reader == null) return "redirect:/librarian/readers";

        model.addAttribute("user", reader);
        model.addAttribute("isLibrarian", true);
        return "reader_account";
    }

    @GetMapping("/analytics")
    public String analytics(Model model) {
        var genreData = analyticsService.getGenreStats();
        model.addAttribute("genreLabels", genreData.labels());
        model.addAttribute("genreValues", genreData.data());

        var dailyData = analyticsService.getDailyStats();
        model.addAttribute("dailyLabels", dailyData.labels());
        model.addAttribute("dailyValues", dailyData.data());

        return "analytics";
    }
}