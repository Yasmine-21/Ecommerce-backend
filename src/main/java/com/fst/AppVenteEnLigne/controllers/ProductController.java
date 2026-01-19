package com.fst.AppVenteEnLigne.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fst.AppVenteEnLigne.entities.Product;
import com.fst.AppVenteEnLigne.repository.ProductRepository;
@CrossOrigin(origins="http://localhost:4200")
@RestController
@RequestMapping("/products")

public class ProductController {
	
 @Autowired
  private ProductRepository productRepository;

 @GetMapping
	public List<Product> getAllProducts() {
	   return productRepository.findAll();
	    }
 @GetMapping("/category/{id}")
 public List<Product> getProductsByCategory(@PathVariable Long id) {
     return productRepository.findByCategoryId(id);
 }
 @PostMapping
	public Product addProduct(@RequestBody Product p) {
	    return productRepository.save(p);
	   }
 
 @PostMapping("/{id}/upload-image")
 public ResponseEntity<Product> uploadImage(
         @PathVariable Long id,
         @RequestParam("image") MultipartFile file) {

     try {
         Product product = productRepository.findById(id)
                 .orElseThrow(() -> new RuntimeException("Produit introuvable"));

         // 🔥 CHEMIN ABSOLU (OBLIGATOIRE)
         String uploadDir = "C:/uploads/products/";
         Files.createDirectories(Paths.get(uploadDir)); // sécurité

         String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
         Path filePath = Paths.get(uploadDir + filename);

         // 🔥 copie du fichier
         Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

         // 🔥 URL publique (doit matcher WebConfig)
         product.setImageUrl("/uploads/products/" + filename);

         Product saved = productRepository.save(product);

         return ResponseEntity.ok(saved);

     } catch (IOException e) {
         return ResponseEntity.badRequest().build();
     }
 }


 


 @PutMapping("/{id}")
 public Product updateProduct(@PathVariable Long id, @RequestBody Product updated) {
     Product prod = productRepository.findById(id).orElseThrow();

     prod.setNamePr(updated.getNamePr());
     prod.setPrice(updated.getPrice());
     prod.setDescription(updated.getDescription());
     prod.setCategory(updated.getCategory());
     prod.setQuantityStock(updated.getQuantityStock());

     if (updated.getImageUrl() != null) {
         prod.setImageUrl(updated.getImageUrl());
     }

     return productRepository.save(prod);
 }

	   
  @DeleteMapping("/{id}")
	 public void deleteProduct(@PathVariable Long id) {
	        productRepository.deleteById(id);
	    }
	}