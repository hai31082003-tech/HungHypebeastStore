package fpt.fresher.assignment.service.customer;

import fpt.fresher.assignment.dto.customer.ProductResponseDTO;
import org.springframework.data.domain.Page;

public interface ProductService {

    /**
     * Lấy danh sách sản phẩm hiển thị cho khách hàng (Customer)
     * Hỗ trợ: Phân trang, Lọc theo danh mục, Lọc theo khoảng giá
     * * @param categoryId ID của loại áo (null nếu lấy tất cả)
     * @param minPrice   Giá thấp nhất
     * @param maxPrice   Giá cao nhất
     * @param page       Trang hiện tại (bắt đầu từ 0)
     * @param size       Số lượng sản phẩm mỗi trang
     * @return Trang sản phẩm chứa các thông tin rút gọn và khoảng giá
     */
    Page<ProductResponseDTO> getProductsForCustomer(
            Long categoryId,
            Double minPrice,
            Double maxPrice,
            int page,
            int size
    );

    /**
     * Xem chi tiết 1 sản phẩm kèm theo danh sách các biến thể (Size, Màu, SKU)
     * @param productId ID sản phẩm
     * @return Thông tin chi tiết để khách chọn size trước khi thêm vào giỏ
     */
    ProductResponseDTO getProductDetail(Long productId);

    // Trong ProductRepository.java
    Page<ProductResponseDTO> getProductsByCategory(Long categoryId, int page, int size);}