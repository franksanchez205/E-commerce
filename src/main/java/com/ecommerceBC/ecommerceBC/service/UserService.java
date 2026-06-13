package com.ecommerceBC.ecommerceBC.service;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerceBC.ecommerceBC.config.SecurityContext;
import com.ecommerceBC.ecommerceBC.dto.MessageResponseDTO;
import com.ecommerceBC.ecommerceBC.dto.UserRequestDTO;
import com.ecommerceBC.ecommerceBC.entity.Users;
import com.ecommerceBC.ecommerceBC.enums.Role;
import com.ecommerceBC.ecommerceBC.exception.SecurityAuthorizationException;
import com.ecommerceBC.ecommerceBC.repository.UserRepository;

@Service
public class UserService {

    /** Repositorio para operaciones de persistencia de usuarios. */
    private UserRepository userRepository;

    /** Codificador de contrasenas BCrypt para hash seguro. */
    private PasswordEncoder passwordEncoder;

    /** Contexto de seguridad para obtener el rol del usuario autenticado. */
    private SecurityContext security;

    /**
     * Valida que el usuario autenticado en la peticion actual tenga el rol de
     * administrador. Obtiene el rol mediante SecurityContext.getCurrentRole() y lo
     * compara con el nombre del enum Role.administrator. Si el rol no coincide, lanza
     * una SecurityAuthorizationException con un mensaje descriptivo que incluye el rol
     * actual del usuario, permitiendo al cliente entender por que su solicitud fue
     * rechazada. Este metodo es privado y se llama al inicio de los metodos publicos
     * que requieren permisos de administrador, siguiendo el patron de guard clause
     * (clausula de guardia) para fallar rapido y evitar ejecucion innecesaria.
     *
     * @throws SecurityAuthorizationException Si el usuario autenticado no tiene rol
     *         de administrador.
     */
    private void validateAdminRole() {
        if (!Role.administrator.name().equals(security.getCurrentRole())) {
            throw new SecurityAuthorizationException(
                    "EL rol: '" + security.getCurrentRole() + "' no esta permitido");
        }
    }

    @Transactional
    public MessageResponseDTO createUser(UserRequestDTO request) {
        validateAdminRole();
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException(
                    "El nombre de usuario ya existe: " + request.getUsername());
        }
        Role role = Role.cliente;
        Users user = new Users();
        user.setUsername(request.getUsername());
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
        return new MessageResponseDTO("Usuario creado exitosamente");
    }
}
