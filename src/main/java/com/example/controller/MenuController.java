package com.example.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MenuController {

    @GetMapping("/librarian/menu")
    public String librarianMenu() { return "librarian"; }

    @GetMapping("/reader/menu")
    public String readerMenu() { return "reader"; }
}
