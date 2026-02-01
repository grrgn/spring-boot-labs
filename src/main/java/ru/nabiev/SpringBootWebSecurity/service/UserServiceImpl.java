package ru.nabiev.SpringBootWebSecurity.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.nabiev.SpringBootWebSecurity.dto.UserDto;
import ru.nabiev.SpringBootWebSecurity.entity.Role;
import ru.nabiev.SpringBootWebSecurity.entity.User;
import ru.nabiev.SpringBootWebSecurity.repository.RoleRepository;
import ru.nabiev.SpringBootWebSecurity.repository.UserRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void saveUser(UserDto userDto) {
        User user = new User();
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));

        Role role = getOrCreateRole("ROLE_READ_ONLY");
        user.setRoles(Arrays.asList(role));
        userRepository.save(user);
    }

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<UserDto> findAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map((user) -> mapToUserDto(user))
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findAllEntities() {
        return userRepository.findAll();
    }

    @Override
    public void updateUserRoles(Long userId, List<String> roleNames) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return;
        }
        if (roleNames == null || roleNames.isEmpty()) {
            user.setRoles(Collections.emptyList());
            userRepository.save(user);
            return;
        }
        List<Role> roles = roleNames.stream()
                .map(this::getOrCreateRole)
                .collect(Collectors.toList());
        user.setRoles(roles);
        userRepository.save(user);
    }

    private UserDto mapToUserDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEmail(user.getEmail());
        return userDto;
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
