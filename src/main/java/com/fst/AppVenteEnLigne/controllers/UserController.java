package com.fst.AppVenteEnLigne.controllers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fst.AppVenteEnLigne.entities.Role;
import com.fst.AppVenteEnLigne.entities.User;
import com.fst.AppVenteEnLigne.repository.RoleRepository;
import com.fst.AppVenteEnLigne.repository.UserRepository;

@Controller
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

   
    @GetMapping("/approve/{id}")
    @ResponseBody
    public String approveUser(@PathVariable Long id, @RequestParam Long roleId) {

        try {
            
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'ID : " + id));

            
            Role newRole = roleRepository.findById(roleId)
                    .orElseThrow(() -> new RuntimeException("Rôle introuvable avec l'ID : " + roleId));

            
            user.setRole(newRole);
            user.setApproved(true);

            
            userRepository.save(user);

            return "✅ L'utilisateur " + user.getNameU() + " a été approuvé avec succès avec le rôle " + newRole.getNameR();

        } catch (Exception e) {
            return " Erreur : " + e.getMessage();
        }
    }
}
