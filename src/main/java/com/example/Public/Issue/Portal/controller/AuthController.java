package com.example.Public.Issue.Portal.controller;

import com.example.Public.Issue.Portal.dto.RegisterDTO;
import com.example.Public.Issue.Portal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String landingPage() {
        return "index";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new RegisterDTO());
        return "register";
    }

    @PostMapping("/register")
    public String registerUserAccount(@Valid @ModelAttribute("user") RegisterDTO registerDTO,
                                      BindingResult result,
                                      Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.registerUser(registerDTO);
            return "redirect:/register?success";
        } catch (RuntimeException e) {
            result.rejectValue("email", null, e.getMessage());
            return "register";
        }
    }

    // Legacy /dashboard redirect → user issue tracker
    @GetMapping("/dashboard")
    public String dashboard() {
        return "redirect:/issues";
    }
}
