package com.fst.AppVenteEnLigne.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fst.AppVenteEnLigne.entities.Role;



public interface RoleRepository extends JpaRepository<Role,Long> {
	Optional<Role> findByNameR(String nameR);

}