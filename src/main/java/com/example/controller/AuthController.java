package com.example.controller;

import com.example.model.UserAccount;
import com.example.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterForm() { return "register"; }

    @PostMapping("/doRegister")//обрабатываем форму регистрации
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String fullName,
                             @RequestParam String role,
                             Model model) {
        try {
            UserAccount u = new UserAccount();
            u.setUsername(username);
            u.setFullName(fullName);
            u.setPassword(password); // UserService зашифрует
            u.setRole(role);

            boolean added = userService.addUser(u);
            if (!added) {
                model.addAttribute("error", "Пользователь с таким именем уже существует");
                return "register";
            }
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при регистрации: " + e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginForm() { return "login"; }

    @GetMapping("/postLogin")
    public String postLogin(Principal principal) {
        if (principal == null) return "redirect:/login";

        // Обновляем дату последнего входа
        userService.updateLastLogin(principal.getName());

        UserAccount user = userService.findByUsername(principal.getName()).orElse(null);
        if (user == null) return "redirect:/login";

        if ("LIBRARIAN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/librarian/menu";
        } else {
            return "redirect:/reader/menu";
        }
    }
}