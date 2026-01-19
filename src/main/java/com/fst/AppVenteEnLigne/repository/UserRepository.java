package com.fst.AppVenteEnLigne.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fst.AppVenteEnLigne.entities.Role;
import com.fst.AppVenteEnLigne.entities.User;



public interface UserRepository extends JpaRepository <User,Long> { 
	List<User> findByApprovedFalse();
	boolean existsByEmail(String email); 
	Optional<User> findByEmail(String email);
	List<User> findByRole(Role role);
}