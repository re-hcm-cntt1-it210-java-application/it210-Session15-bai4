package com.example.bai4.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public int applyDiscount(String categoryName, Double discountPercentage) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("categoryName không được rỗng");
        }

        if (discountPercentage == null || discountPercentage < 0 || discountPercentage > 100) {
            throw new InvalidDiscountException("Phần trăm giảm giá phải nằm trong khoảng 0 đến 100");
        }

        int updatedRows = productRepository.applyDiscountToActiveProducts(
                categoryName.trim(),
                discountPercentage,
                ProductStatus.ACTIVE
        );

        if (updatedRows == 0) {
            throw new NoProductsUpdatedException("Không tìm thấy sản phẩm nào để cập nhật");
        }

        return updatedRows;
    }
}
