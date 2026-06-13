package com.ecommerceBC.ecommerceBC.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerceBC.ecommerceBC.entity.Users;


/**
 * Repositorio JPA para la entidad Users que proporciona operaciones CRUD estandar
 * heredadas de JpaRepository<Users, Long>, ademas de un metodo personalizado para
 * buscar usuarios por nombre de usuario. Spring Data JPA implementa automaticamente
 * los metodos basicos (findAll, findById, save, delete) y tambien el metodo derivado
 * findByUsername() gracias a la convencion de nomenclatura: Spring Data analiza el
 * nombre del metodo y genera automaticamente la consulta "SELECT u FROM Users u WHERE
 * u.username = :username" sin necesidad de la anotacion @Query. Este repositorio es
 * utilizado por AuthService (para registro y login), UserService (para creacion de
 * usuarios) y JwtService (en refreshToken para verificar que el usuario aun existe).
 * El retorno Optional<Users> obliga a los servicios a manejar explicitamente el caso
 * de usuario no encontrado, ya sea lanzando una RuntimeException o manejandolo de
 * otra forma.
 */
public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByUsername(String username);
}
