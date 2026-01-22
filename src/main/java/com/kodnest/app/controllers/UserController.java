package com.kodnest.app.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.kodnest.app.entities.Users;
import com.kodnest.app.services.UserServices;

@Controller
public class UserController {

    private final UserServices userService;

    public UserController(UserServices userService) {
        this.userService = userService;
    }

    // =========================
    // SIGNUP PAGE
    // =========================
    @GetMapping("/user/api/")
    public String signupPage() {
        return "signup";
    }

    // =========================
    // SIGNUP
    // =========================
    @PostMapping("/user/api/signup")
    public String signup(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email,
            @RequestParam String role) {

        Users user = new Users(username, password, email, role);
        return userService.userSignUp(user) ? "login" : "invalidsignup";
    }

    // =========================
    // LOGIN → GENERATE OTP
    // =========================
    @PostMapping("/user/api/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session) {

        if (userService.userSignIn(username, password)) {
            session.setAttribute("tempUser", username);
            return "verify";
        }
        return "loginfail";
    }

    // =========================
    // VERIFY OTP
    // =========================
    @PostMapping("/user/api/verify")
    public String verifyOtp(
            @RequestParam String otp,
            HttpSession session) {

        String username = (String) session.getAttribute("tempUser");

        if (username == null) {
            return "login";
        }

        if (userService.verifyOtp(username, otp)) {
            session.removeAttribute("tempUser");
            session.setAttribute("loggedInUser", username);
            return "home";
        }

        return "verify";
    }

    // =========================
    // 🔁 RESEND OTP
    // =========================
    @PostMapping("/user/api/resend")
    public String resendOtp(HttpSession session) {

        String username = (String) session.getAttribute("tempUser");

        if (username == null) {
            return "login";
        }

        userService.resendOtp(username);
        return "verify";
    }

    // =========================
    // ✅ LOGOUT (API PATH)
    // =========================
    @GetMapping("/user/api/logout")
    public String apiLogout(HttpSession session) {
        session.invalidate();
        return "login";
    }

    // =========================
    // ✅ LOGOUT 
    // =========================
    @GetMapping("/logout")
    public String globalLogout(HttpSession session) {
        session.invalidate();
        return "login";
    }
}
