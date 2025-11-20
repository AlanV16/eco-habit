package com.ecohabit.service.impl;

import com.ecohabit.dto.UserRegistrationDto;
import com.ecohabit.entity.Role;
import com.ecohabit.entity.User;
import com.ecohabit.repository.UserRepository;
import com.ecohabit.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User registerUser(UserRegistrationDto dto) throws Exception {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new Exception("El nombre de usuario ya está en uso.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new Exception("El correo electrónico ya está registrado.");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        String[] nameParts = dto.getFullName().split(" ", 2);
        user.setFirstName(nameParts[0]);
        if (nameParts.length > 1) {
            user.setLastName(nameParts[1]);
        }
        if (dto.getDateOfBirth() != null && !dto.getDateOfBirth().isEmpty()) {
             user.setDateOfBirth(LocalDate.parse(dto.getDateOfBirth()));
        }
        user.setRole(Role.USER);
        user.setActive(true);
        user.setEmailVerified(false);
        return userRepository.save(user);
    }
    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void toggleUserStatus(Long userId) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("Usuario no encontrado"));
        
        // Invierte el estado (Si es true pasa a false, y viceversa)
        user.setActive(!user.isActive());
        userRepository.save(user);
    }
}