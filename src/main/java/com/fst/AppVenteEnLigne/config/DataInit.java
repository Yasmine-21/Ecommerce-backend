package com.fst.AppVenteEnLigne.config;

import java.util.Optional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.fst.AppVenteEnLigne.entities.Role;
import com.fst.AppVenteEnLigne.entities.User;
import com.fst.AppVenteEnLigne.repository.RoleRepository;
import com.fst.AppVenteEnLigne.repository.UserRepository;

@Component
public class DataInit implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInit(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        
        
        Optional<Role> pendingRoleOpt = roleRepository.findByNameR("Pending");
        if (!pendingRoleOpt.isPresent()) {
            Role pendingRole = new Role();
            pendingRole.setNameR("Pending");
            roleRepository.save(pendingRole);
            System.out.println("✅ Rôle 'Pending' créé");
        }

        
        Optional<Role> adminRoleOpt = roleRepository.findByNameR("Admin");
        if (adminRoleOpt.isPresent()) {
            if (!userRepository.existsByEmail("admin@admin.com")) {
                User admin = new User();
                admin.setNameU("Administrateur");
                admin.setEmail("admin@admin.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(adminRoleOpt.get());
                userRepository.save(admin);
                System.out.println("✅ Admin créé : admin@admin.com / admin123");
            }
        } else {
            System.err.println("❌ ERREUR: Le rôle 'Admin' n'existe pas!");
        }
    }
}