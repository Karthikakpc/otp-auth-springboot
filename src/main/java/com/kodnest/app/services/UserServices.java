package com.kodnest.app.services;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.kodnest.app.entities.Token;
import com.kodnest.app.entities.Users;
import com.kodnest.app.repositories.TokenRepo;
import com.kodnest.app.repositories.UserRepo;

@Service
public class UserServices {

    private UserRepo userRepo;
    private TokenRepo tokenRepo;
    private JavaMailSender mailSender;

    public UserServices(UserRepo userRepo, TokenRepo tokenRepo, JavaMailSender mailSender) {
        this.userRepo = userRepo;
        this.tokenRepo = tokenRepo;
        this.mailSender = mailSender;
    }

    // SIGN UP
    public boolean userSignUp(Users user) {
        if (userRepo.findByUsername(user.getUsername()) != null) {
            return false;
        }
        userRepo.save(user);
        return true;
    }

    // LOGIN → GENERATE OTP
    public boolean userSignIn(String username, String password) {

        Users user = userRepo.findByUsername(username);

        if (user != null && user.getPassword().equals(password)) {

            tokenRepo.deleteByUser(user);

            String otp = String.valueOf(new Random().nextInt(900000) + 100000);
            tokenRepo.save(new Token(user, otp));

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("KODNEST OTP");
            message.setText("YOUR LOGIN OTP IS: " + otp + "\nValid for 50 seconds");

            mailSender.send(message);
            return true;
        }
        return false;
    }

    // RESEND OTP
    public void resendOtp(String username) {

        Users user = userRepo.findByUsername(username);
        if (user == null) return;

        tokenRepo.deleteByUser(user);

        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        tokenRepo.save(new Token(user, otp));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("KODNEST OTP - RESENT");
        message.setText("YOUR NEW OTP IS: " + otp + "\nValid for 50 seconds");

        mailSender.send(message);
    }

    // VERIFY OTP
    public boolean verifyOtp(String username, String otp) {

        Users user = userRepo.findByUsername(username);
        if (user == null) return false;

        Token token = tokenRepo.findByUser(user);
        if (token == null) return false;

        long seconds =
                Duration.between(token.getCreatedAt(), LocalDateTime.now()).getSeconds();

        if (seconds > 50) {
            tokenRepo.delete(token);
            return false;
        }

        if (token.getOtp().equals(otp)) {
            tokenRepo.delete(token);
            return true;
        }
        return false;
    }
}
