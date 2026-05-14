package com.example.bai4.product;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTests {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void invalidDiscountDoesNotTouchRepository() {
        assertThatThrownBy(() -> productService.applyDiscount("Laptop", 150.0))
                .isInstanceOf(InvalidDiscountException.class);

        verifyNoInteractions(productRepository);
    }

    @Test
    void zeroUpdatedRowsReturnsDomainError() {
        when(productRepository.applyDiscountToActiveProducts("Laptop_Linh_Tinh", 15.0, ProductStatus.ACTIVE))
                .thenReturn(0);

        assertThatThrownBy(() -> productService.applyDiscount("Laptop_Linh_Tinh", 15.0))
                .isInstanceOf(NoProductsUpdatedException.class)
                .hasMessageContaining("Không tìm thấy sản phẩm");
    }
}
