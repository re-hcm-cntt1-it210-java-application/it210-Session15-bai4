package com.example.bai4.product;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryAndStatus(String category, ProductStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Product p
               SET p.price = p.price - (p.price * :discountPercentage / 100)
             WHERE p.category = :categoryName
               AND p.status = :status
            """)
    int applyDiscountToActiveProducts(
            @Param("categoryName") String categoryName,
            @Param("discountPercentage") Double discountPercentage,
            @Param("status") ProductStatus status
    );
}
