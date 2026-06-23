package com.hospital.hms.controller;

import com.hospital.hms.model.User;
import com.hospital.hms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(User user) {
        user.setRole(User.Role.PATIENT); // Default registration is for patients
        userService.registerUser(user);
        return "redirect:/login?registered";
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }
}
