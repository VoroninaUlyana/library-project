package com.example.controller;

import com.example.model.Book;
import com.example.model.UserAccount;
import com.example.service.BookService;
import com.example.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;
import com.example.service.RecommendationService;
import com.example.service.GamificationService;
import java.util.concurrent.ExecutorService;

@Controller
@RequestMapping("/reader")
public class ReaderController {

    private final BookService bookService;
    private final UserService userService;
    private final RecommendationService recommendationService;
    private final GamificationService gamificationService;
    private final ExecutorService executorService;

    public ReaderController(BookService bookService, UserService userService, RecommendationService recommendationService, GamificationService gamificationService, ExecutorService readerExecutorService) {
        this.bookService = bookService;
        this.userService = userService;
        this.recommendationService = recommendationService;
        this.gamificationService = gamificationService;
        this.executorService = readerExecutorService;
    }

    @GetMapping("/books")
    public String allBooks(Model model) {
        List<Book> books = bookService.getAllBooks();
        model.addAttribute("books", books);
        return "reader_books";
    }

    @GetMapping("/search")
    public String searchBooks(@RequestParam(required = false) String author,
                              @RequestParam(required = false) String category,
                              @RequestParam(required = false) Integer year,
                              Model model) {
        List<Book> books = bookService.getAllBooks();
        if (author != null && !author.isEmpty())
            books = books.stream()
                    // Переводим и автора из базы, и запрос в маленький регистр и проверяем вхождение
                    .filter(b -> b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                    .collect(Collectors.toList());
        if (category != null && !category.isEmpty()) {
            books = books.stream()
                    .filter(b -> b.getCategory().toLowerCase().contains(category.toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (year != null)
            books = books.stream().filter(b -> b.getYear() == year).collect(Collectors.toList());
        model.addAttribute("books", books);
        return "reader_books";
    }

    @GetMapping("/account")
    public String account(Principal p, Model model) {
        if (p == null) return "redirect:/login";
        UserAccount u = userService.findByUsername(p.getName()).orElse(null);
        if (u == null) return "redirect:/logout";

        model.addAttribute("user", u);
        model.addAttribute("isLibrarian", false);
        List<Book> recommendations = recommendationService.getRecommendations(p.getName());
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("achievements", gamificationService.checkAchievements(u));

        model.addAttribute("leaderboard", gamificationService.getLeaderboard());
        return "reader_account";
    }
    @PostMapping("/updateGoal")
    public String updateGoal(@RequestParam int goal, Principal p) {
        userService.updateGoal(p.getName(), goal);
        return "redirect:/reader/account";
    }
    @PostMapping("/orderBook")
    public String orderBook(@RequestParam String bookTitle, Principal principal) {
        if (principal != null) {
            bookService.orderBookAsync(bookTitle, principal.getName(), userService);
        }
        return "redirect:/reader/account";
    }

    @GetMapping("/menu")
    public String readerMenu(Principal principal) {
        executorService.submit(() -> {
            System.out.println("Сессия пользователя " + principal.getName() + " обслуживается потоком: " + Thread.currentThread().getName());
        });
        return "reader";
    }
}