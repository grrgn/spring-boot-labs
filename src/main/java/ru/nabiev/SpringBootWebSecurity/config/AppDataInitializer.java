package ru.nabiev.SpringBootWebSecurity.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.nabiev.SpringBootWebSecurity.entity.Role;
import ru.nabiev.SpringBootWebSecurity.entity.User;
import ru.nabiev.SpringBootWebSecurity.repository.RoleRepository;
import ru.nabiev.SpringBootWebSecurity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

@Component
public class AppDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.first-name}")
    private String adminFirstName;

    @Value("${app.admin.last-name}")
    private String adminLastName;

    public AppDataInitializer(RoleRepository roleRepository,
                              UserRepository userRepository,
                              PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role readOnly = getOrCreateRole("ROLE_READ_ONLY");
        Role user = getOrCreateRole("ROLE_USER");
        Role admin = getOrCreateRole("ROLE_ADMIN");

        User existingAdmin = userRepository.findByEmail(adminEmail);
        if (existingAdmin == null) {
            User adminUser = new User();
            adminUser.setFirstName(adminFirstName);
            adminUser.setLastName(adminLastName);
            adminUser.setEmail(adminEmail);
            adminUser.setPassword(passwordEncoder.encode(adminPassword));
            adminUser.setRoles(List.of(admin, user, readOnly));
            userRepository.save(adminUser);
        }
    }

    private Role getOrCreateRole(String roleName) {
        Role existingRole = roleRepository.findByName(roleName);
        if (existingRole != null) {
            return existingRole;
        }
        Role role = new Role();
        role.setName(roleName);
        return roleRepository.save(role);
    }
}
