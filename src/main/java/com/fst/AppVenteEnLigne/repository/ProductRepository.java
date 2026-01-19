package com.fst.AppVenteEnLigne.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fst.AppVenteEnLigne.entities.Product;



public interface ProductRepository extends JpaRepository <Product,Long>{
	 List<Product> findByCategoryId(Long id) ;

}