# Bài 4 - Tối ưu hóa cập nhật giá hàng loạt

## Phần A - Phân tích I/O

Input từ Controller xuống Service:

| Input | Kiểu | Ý nghĩa |
| --- | --- | --- |
| `categoryName` | `String` | Danh mục cần giảm giá, ví dụ `Laptop` |
| `discountPercentage` | `Double` | Phần trăm giảm giá |

Output mong đợi:

| Trường hợp | Kết quả |
| --- | --- |
| Thành công | Trả về số sản phẩm đã cập nhật |
| `discountPercentage < 0` hoặc `> 100` | Ném `InvalidDiscountException`, không cập nhật DB |
| Không có sản phẩm ACTIVE trong danh mục | Ném `NoProductsUpdatedException` |

## Hai giải pháp Spring Data JPA

### Giải pháp 1 - Load entity rồi cập nhật

Repository:

```java
List<Product> findByCategoryAndStatus(String category, ProductStatus status);
```

Service lấy toàn bộ sản phẩm ACTIVE lên RAM, lặp qua từng entity để set giá mới, sau đó dùng Dirty Checking hoặc `saveAll()`.

### Giải pháp 2 - Bulk update bằng JPQL

Repository:

```java
@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("""
        UPDATE Product p
           SET p.price = p.price - (p.price * :discountPercentage / 100)
         WHERE p.category = :categoryName
           AND p.status = :status
        """)
int applyDiscountToActiveProducts(...);
```

Database tự cập nhật trực tiếp các dòng phù hợp, không cần load 50.000 entity vào Persistence Context.

## Phần B - So sánh

| Tiêu chí | Load entity + saveAll/Dirty Checking | JPQL bulk update |
| --- | --- | --- |
| RAM | Cao vì phải giữ khoảng 50.000 entity trong bộ nhớ | Thấp, chỉ gửi một câu UPDATE |
| Performance/SQL | Có thể phát sinh nhiều UPDATE, tốn thời gian flush | Một câu UPDATE trực tiếp |
| Persistence Context | Ít rủi ro stale data vì entity đang được quản lý, nhưng rất nặng | Có rủi ro dữ liệu trong 1st level cache bị cũ, nên dùng `clearAutomatically = true` |
| Phù hợp 50.000 dòng | Không tối ưu | Phù hợp nhất |

Lựa chọn: dùng JPQL bulk update vì bài toán cần cập nhật hàng loạt 50.000 sản phẩm và không cần xử lý từng entity riêng lẻ.

## Phần C - Luồng xử lý Service

1. Nhận `categoryName`, `discountPercentage`.
2. Nếu `categoryName` rỗng, trả lỗi input.
3. Nếu `discountPercentage == null`, `< 0`, hoặc `> 100`, ném `InvalidDiscountException` và dừng trước khi gọi Repository.
4. Gọi `ProductRepository.applyDiscountToActiveProducts(categoryName, discountPercentage, ACTIVE)`.
5. Nếu repository trả `0`, ném `NoProductsUpdatedException`.
6. Nếu thành công, trả về số dòng đã cập nhật.
