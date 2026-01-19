package com.fst.AppVenteEnLigne.controllers;

import com.fst.AppVenteEnLigne.entities.AuthResponse;
import com.fst.AppVenteEnLigne.entities.Login;
import com.fst.AppVenteEnLigne.entities.Register;
import com.fst.AppVenteEnLigne.entities.User;

import com.fst.AppVenteEnLigne.repository.UserRepository;
import com.fst.AppVenteEnLigne.repository.RoleRepository;
import com.fst.AppVenteEnLigne.service.CustomUserDetailsService;
import com.fst.AppVenteEnLigne.service.JwtService;
import com.fst.AppVenteEnLigne.service.EmailService;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private EmailService emailService;

   
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Register request) {
        
     

        // ✅ Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            System.out.println("❌ Email déjà utilisé : " + request.getEmail());
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "❌ Cet email est déjà utilisé"));
        }

        // ✅ Validation des champs
        if (request.getNameU() == null || request.getNameU().trim().isEmpty()) {
            System.out.println("❌ Nom manquant");
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "❌ Le nom est obligatoire"));
        }

        if (request.getPassword() == null || request.getPassword().length() < 6) {
            System.out.println("❌ Mot de passe trop court");
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "❌ Le mot de passe doit contenir au moins 6 caractères"));
        }

        // ✅ Créer l'utilisateur SANS RÔLE (null)
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNameU(request.getNameU());
        user.setApproved(false); // Pas encore approuvé
        user.setRole(null); // ✅ PAS DE RÔLE au départ (au lieu de chercher "Pending")

        User savedUser = userRepository.save(user);
        System.out.println("✅ Utilisateur créé avec ID : " + savedUser.getId());

        // ✅ Envoyer un email au SuperAdmin
        try {
            emailService.sendRegistrationNotification(
                savedUser.getNameU(), 
                savedUser.getEmail(), 
                savedUser.getId()
            );
            System.out.println("✅ Email envoyé au SuperAdmin");
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
            
        }

        return ResponseEntity.ok(Map.of(
            "message", "✅ Inscription réussie ! Votre compte est en attente d'approbation par l'administrateur.",
            "userId", savedUser.getId(),
            "email", savedUser.getEmail()
        ));
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Login request) {

        try {
            
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Email ou mot de passe incorrect"));

            
            if ("Pending".equals(user.getRole().getNameR())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Votre compte est en attente d'approbation par l'administrateur."));
            }

            // Authentification
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Charger les détails pour JWT
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
            String token = jwtService.generateToken(userDetails);

            // ✅ RÉPONSE COMPLÈTE avec toutes les infos utilisateur
            AuthResponse response = new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getNameU(),
                user.getRole().getNameR(),
                user.getPhone(),
                user.getAddress(),
                user.getCity(),
                user.getPostalCode()
            );

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Email ou mot de passe incorrect"));
        }
    }

   
    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken(
            @RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = authHeader.substring(7);
        String email = jwtService.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        // 
        if ("Pending".equals(user.getRole().getNameR())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "⏳ Votre compte est en attente d'approbation."));
        }

        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("email", user.getEmail());
        userInfo.put("nom", user.getNameU());
        userInfo.put("role", user.getRole().getNameR());
        
       
        userInfo.put("phone", user.getPhone());
        userInfo.put("address", user.getAddress());
        userInfo.put("city", user.getCity());
        userInfo.put("postalCode", user.getPostalCode());

        return ResponseEntity.ok(userInfo);
    }
}