package com.campus.resource_booking.controller;

import com.campus.resource_booking.model.User;
import com.campus.resource_booking.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    /*
     * NOTE: This controller implements manual session-based authentication.
     * Spring Security is intentionally not used; login state is tracked via
     * HttpSession. Passwords are stored as plain text for lab purposes only —
     * production systems should use BCrypt or similar hashing.
     */

    @Autowired
    private UserRepository userRepository;

    // ── REGISTER ──────────────────────────────────────
    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@ModelAttribute User user, Model model) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already registered.");
            return "register";
        }
        userRepository.save(user);
        return "redirect:/login";
    }

    // ── LOGIN ─────────────────────────────────────────
    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || !user.getPassword().equals(password)) {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }

        session.setAttribute("loggedInUser", user); // Store in session
        return "redirect:/booking/search";
    }

    // ── LOGOUT ────────────────────────────────────────
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}