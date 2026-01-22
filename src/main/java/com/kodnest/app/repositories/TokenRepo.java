package com.kodnest.app.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kodnest.app.entities.Token;
import com.kodnest.app.entities.Users;

@Repository
public interface TokenRepo extends JpaRepository<Token, Integer> {

    Token findByUser(Users user);

    void deleteByUser(Users user);
}
