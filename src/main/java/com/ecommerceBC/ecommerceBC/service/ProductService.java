package com.ecommerceBC.ecommerceBC.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerceBC.ecommerceBC.dto.MessageResponseDTO;
import com.ecommerceBC.ecommerceBC.dto.ProductRequestDTO;
import com.ecommerceBC.ecommerceBC.dto.ProductResponseDTO;
import com.ecommerceBC.ecommerceBC.entity.Products;
import com.ecommerceBC.ecommerceBC.repository.ProductRepository;

@Service
public class ProductService {

    /** Repositorio para operaciones de persistencia de productos. */
    private ProductRepository productRepository;

       public MessageResponseDTO createProduct(ProductRequestDTO productRequestDTO) {
        Optional<Products> productOptional =
                productRepository.findByName(productRequestDTO.getName());
        if (productOptional.isPresent()) {
            throw new RuntimeException(
                    "El producto con este nombre ya existe: " + productRequestDTO.getName());
        }
        Products newProduct = new Products();
        newProduct.setName(productRequestDTO.getName());
        newProduct.setDescription(productRequestDTO.getDescription());
        newProduct.setPrice(productRequestDTO.getPrice());
        newProduct.setStock(productRequestDTO.getStock());
        productRepository.save(newProduct);
        return new MessageResponseDTO(
                "Producto creado con exito con el nombre: " + newProduct.getName());
    }

       public List<ProductResponseDTO> getAllProducts() {
        List<Products> products = productRepository.findAll();
        return products.stream().map(p -> {
            ProductResponseDTO dto = new ProductResponseDTO();
            dto.setId_p(p.getId());
            dto.setName(p.getName());
            dto.setDescription(p.getDescription());
            dto.setPrice(p.getPrice());
            dto.setStock(p.getStock());
            return dto;
        }).collect(Collectors.toList());
    }
}
