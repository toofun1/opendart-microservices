package com.opendart.product_service.repository;

import com.opendart.product_service.entity.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {
    Optional<Product> findById(Long id);
    @Modifying
    @Transactional
    @Query(value = "UPDATE public.product SET category = :newName WHERE LOWER(TRIM(category)) = LOWER(TRIM(:oldName))", nativeQuery = true)
    int updateCategoryNameForProducts(@Param("oldName") String oldName, @Param("newName") String newName);
}
