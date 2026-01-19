package com.fst.AppVenteEnLigne.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.fst.AppVenteEnLigne.entities.Order;
import com.fst.AppVenteEnLigne.entities.OrderItem;
import com.fst.AppVenteEnLigne.entities.Product;
import com.fst.AppVenteEnLigne.entities.User;
import com.fst.AppVenteEnLigne.repository.OrderRepository;
import com.fst.AppVenteEnLigne.repository.PanierRepository;
import com.fst.AppVenteEnLigne.repository.ProductRepository;
import com.fst.AppVenteEnLigne.repository.UserRepository;



@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PanierRepository panierRepository;

    // ===========================
    // GET ALL ORDERS
    // ===========================
   
    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAllWithItems();
    }

    // ===========================
    // GET ORDER BY ID
    // ===========================
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return ResponseEntity.ok(order);
    }

    // ===========================
    // CREATE ORDER
    // ===========================
    @PostMapping
    @Transactional
    public ResponseEntity<?> addOrder(
            @RequestBody Map<String, Object> orderData,
            Authentication authentication) {

        if (authentication == null) return ResponseEntity.status(401).body("Non authentifié");

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        // Mise à jour infos utilisateur
        if (orderData.get("phone") != null) user.setPhone((String) orderData.get("phone"));
        if (orderData.get("address") != null) user.setAddress((String) orderData.get("address"));
        if (orderData.get("city") != null) user.setCity((String) orderData.get("city"));
        if (orderData.get("postalCode") != null) user.setPostalCode((String) orderData.get("postalCode"));
        userRepository.save(user);

        // Création commande
        Order order = new Order();
        order.setUser(user);
        order.setDateOr(LocalDate.now());

        List<Map<String, Object>> items = (List<Map<String, Object>>) orderData.get("items");
        if (items == null || items.isEmpty()) return ResponseEntity.badRequest().body("Panier vide");

        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(((Map<String, Object>) item.get("product")).get("id").toString());
            int quantity = Integer.parseInt(item.get("quantity").toString());

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Produit introuvable"));

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);

            order.addOrderItem(orderItem);  // 🔥 NE PAS OUBLIER
        }

        order.calculateTotal();
        Order saved = orderRepository.save(order);  // 🔥 Persiste order + orderItems

        // Vider panier
        panierRepository.deleteByUserId(user.getId());

        return ResponseEntity.ok(Map.of(
                "orderId", saved.getId(),
                "total", saved.getTotale(),
                "date", saved.getDateOr()
        ));
    }


    // ===========================
    // UPDATE ORDER
    // ===========================
    @PutMapping("/{id}")
    public Order updateOrder(@PathVariable Long id, @RequestBody Order updated) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setDateOr(updated.getDateOr());
        order.setTotale(updated.getTotale());
        order.setUser(updated.getUser());

        return orderRepository.save(order);
    }

    
}
