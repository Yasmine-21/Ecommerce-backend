package com.fst.AppVenteEnLigne.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.fst.AppVenteEnLigne.entities.Panier;
import com.fst.AppVenteEnLigne.entities.Product;
import com.fst.AppVenteEnLigne.entities.User;
import com.fst.AppVenteEnLigne.repository.PanierRepository;
import com.fst.AppVenteEnLigne.repository.ProductRepository;
import com.fst.AppVenteEnLigne.repository.UserRepository;

import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/panier")
public class PanierController {

    @Autowired
    private PanierRepository panierRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    
    @GetMapping
    public ResponseEntity<List<Panier>> getAllPaniers() {
        try {
            List<Panier> paniers = panierRepository.findAll();
            return ResponseEntity.ok(paniers);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

   
    @GetMapping("/current")
    public ResponseEntity<?> getCurrentUserPanier(Authentication authentication) {
        try {
            if (authentication == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Non authentifié"));
            }

            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            List<Panier> panierItems = panierRepository.findByUserId(user.getId());
            System.out.println("📦 Panier de l'utilisateur " + user.getEmail() + " : " + panierItems.size() + " items");
            
            return ResponseEntity.ok(panierItems);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    
    @PostMapping("/sync")
    @Transactional
    public ResponseEntity<?> syncPanier(@RequestBody Map<String, Object> cartData,
                                        Authentication authentication) {
        try {
            System.out.println("🔄 Début de synchronisation du panier");
            System.out.println("📥 Données reçues : " + cartData);
            
            if (authentication == null) {
                System.out.println("❌ Utilisateur non authentifié");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Non authentifié"));
            }

            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
            
            System.out.println("👤 Utilisateur trouvé : " + user.getEmail() + " (ID: " + user.getId() + ")");

           
            System.out.println("🗑️ Suppression de l'ancien panier...");
            panierRepository.deleteByUserId(user.getId());
            panierRepository.flush();
            System.out.println("✅ Ancien panier supprimé");

           
            Object itemsObj = cartData.get("items");
            System.out.println("📋 Type de 'items' : " + (itemsObj != null ? itemsObj.getClass().getName() : "null"));
            System.out.println("📋 Contenu de 'items' : " + itemsObj);

            if (itemsObj == null) {
                System.out.println("⚠️ Aucun item trouvé dans cartData");
                return ResponseEntity.ok(Map.of(
                    "message", "Panier synchronisé (vide)",
                    "count", 0
                ));
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) itemsObj;
            
            System.out.println("📦 Nombre d'items à ajouter : " + items.size());

            int savedCount = 0;
            List<Panier> newPaniers = new ArrayList<>();
            
            if (!items.isEmpty()) {
                for (int i = 0; i < items.size(); i++) {
                    Map<String, Object> item = items.get(i);
                    System.out.println("➡️ Item " + (i+1) + " : " + item);
                    
                    
                    Object productIdObj = item.get("productId");
                    Object quantityObj = item.get("quantity");
                    
                    if (productIdObj == null || quantityObj == null) {
                        System.out.println("⚠️ Item " + (i+1) + " incomplet (productId ou quantity manquant)");
                        continue;
                    }
                    
                    Long productId = ((Number) productIdObj).longValue();
                    int quantity = ((Number) quantityObj).intValue();
                    
                    System.out.println("   🔍 Recherche du produit ID: " + productId);

                    Product product = productRepository.findById(productId)
                            .orElseThrow(() -> new RuntimeException("Produit introuvable avec ID: " + productId));
                    
                    System.out.println("   ✅ Produit trouvé : " + product.getNamePr());

                    Panier panier = new Panier();
                    panier.setUser(user);
                    panier.setProduct(product);
                    panier.setQuantity(quantity);

                    Panier saved = panierRepository.save(panier);
                    newPaniers.add(saved);
                    savedCount++;
                    
                    System.out.println("   💾 Panier sauvegardé avec ID: " + saved.getId());
                }
                
                panierRepository.flush();
                System.out.println("✅ Tous les items ont été enregistrés (flush effectué)");
            }

            System.out.println("🎉 Synchronisation terminée : " + savedCount + " items ajoutés");

            return ResponseEntity.ok(Map.of(
                "message", "Panier synchronisé avec succès",
                "count", savedCount,
                "items", newPaniers
            ));
            
        } catch (Exception e) {
            System.out.println("❌ ERREUR lors de la synchronisation : " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la synchronisation: " + e.getMessage()));
        }
    }

    
    @DeleteMapping("/clear")
    @Transactional
    public ResponseEntity<?> clearPanier(Authentication authentication) {
        try {
            if (authentication == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Non authentifié"));
            }

            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            panierRepository.deleteByUserId(user.getId());
            panierRepository.flush();
            
            return ResponseEntity.ok(Map.of("message", "Panier vidé avec succès"));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    
    @PostMapping
    @Transactional
    public ResponseEntity<?> addPanier(@Valid @RequestBody Panier p,
                                       Authentication authentication) {
        try {
            System.out.println("➕ Ajout d'un produit au panier");
            
            if (authentication == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Non authentifié"));
            }

            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            Product product = productRepository.findById(p.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Produit introuvable"));

            
            Optional<Panier> existingPanier = panierRepository
                    .findByUserIdAndProductId(user.getId(), product.getId());

            Panier panier;
            if (existingPanier.isPresent()) {
                System.out.println("♻️ Mise à jour de la quantité");
                panier = existingPanier.get();
                panier.setQuantity(panier.getQuantity() + p.getQuantity());
            } else {
                System.out.println("🆕 Création d'une nouvelle ligne");
                panier = new Panier(user, product, p.getQuantity());
            }

            Panier savedPanier = panierRepository.save(panier);
            panierRepository.flush();
            
            System.out.println("✅ Produit ajouté au panier avec ID: " + savedPanier.getId());
            
            return ResponseEntity.ok(savedPanier);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'ajout au panier: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updatePanier(@PathVariable Long id,
                                          @RequestBody Panier updated,
                                          Authentication authentication) {
        try {
            if (authentication == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Non authentifié"));
            }

            Panier panier = panierRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Panier introuvable avec ID: " + id));

            panier.setQuantity(updated.getQuantity());

            Panier savedPanier = panierRepository.save(panier);
            panierRepository.flush();
            
            return ResponseEntity.ok(savedPanier);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

   
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deletePanier(@PathVariable Long id,
                                          Authentication authentication) {
        try {
            if (authentication == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Non authentifié"));
            }

            if (!panierRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Panier introuvable"));
            }

            panierRepository.deleteById(id);
            panierRepository.flush();
            
            return ResponseEntity.ok(Map.of("message", "Produit supprimé du panier avec succès"));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}