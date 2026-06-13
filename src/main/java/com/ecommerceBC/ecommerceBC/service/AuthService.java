package com.ecommerceBC.ecommerceBC.service;


import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerceBC.ecommerceBC.dto.JwtResponseDTO;
import com.ecommerceBC.ecommerceBC.dto.LoginRequestDTO;
import com.ecommerceBC.ecommerceBC.dto.MessageResponseDTO;
import com.ecommerceBC.ecommerceBC.dto.RegisterRequestDTO;
import com.ecommerceBC.ecommerceBC.entity.Users;
import com.ecommerceBC.ecommerceBC.enums.Role;
import com.ecommerceBC.ecommerceBC.repository.UserRepository;


@Service
@Transactional
public class AuthService {

    /** Repositorio para operaciones de persistencia de usuarios. */
    private final UserRepository userRepository;

    /** Codificador de contrasenas BCrypt para hash y verificacion. */

    private PasswordEncoder passwordEncoder;

    /** Servicio JWT para generacion y manejo de tokens de autenticacion. */
    
    private JwtService jwtService;

    AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public MessageResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.findByUsername(request.getUsername().toLowerCase().trim()).isPresent()) {
            throw new RuntimeException(
                    "El nombre de USUSRIO ya esta registrado: " + request.getUsername());
        }
        if (request.getRol() == null || request.getRol().isBlank()) {
            throw new RuntimeException("El rol es requerido");
        }
        Role role;
        try {
            role = Role.valueOf(request.getRol().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(
                    "Rol invalido. Debe ser: administrator o cliente");
        }
        Users users = new Users();
        users.setUsername(request.getUsername());
        users.setPassword(passwordEncoder.encode(request.getPassword()));
        users.setRole(role);
        users.setCreatedAt(LocalDateTime.now());
        userRepository.save(users);
        return new MessageResponseDTO("Empleado registrado exitosamente");
    }

 
    public JwtResponseDTO login(LoginRequestDTO request) {
        Optional<Users> usersOpt = userRepository.findByUsername(request.getUsername());
        if (usersOpt.isEmpty()) {
            throw new RuntimeException(
                    "Numero de documento no registrado: " + request.getUsername());
        }
        Users users = usersOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), users.getPassword())) {
            throw new RuntimeException("Contrasena incorrecta");
        }
        String jwt = jwtService.generateToken(
                users.getId(), users.getRole().name(), users.getUsername());
        return new JwtResponseDTO(jwt, users.getRole().name(), users.getUsername());
    }

   
    public JwtResponseDTO refreshToken(String token) throws Exception {
        String newToken = jwtService.refreshToken(token);
        String role = jwtService.extractRole(token);
        String email = jwtService.extractEmail(token);
        Optional<Users> userOpt = userRepository.findByUsername(email);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }
        return new JwtResponseDTO(newToken, role, userOpt.get().getUsername());
    }
}
