package com.kodnest.app.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kodnest.app.entities.Users;

@Repository
public interface UserRepo extends JpaRepository<Users, Integer> {
	public Users findByUsername(String username);
   
}
