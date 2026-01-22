package com.kodnest.app.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "tokens")
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users user;

    private String otp;
    private LocalDateTime createdAt;

    public Token() {}

    public Token(Users user, String otp) {
        this.user = user;
        this.otp = otp;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public Users getUser() {
        return user;
    }

    public String getOtp() {
        return otp;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
