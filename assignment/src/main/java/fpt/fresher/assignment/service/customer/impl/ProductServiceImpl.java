package fpt.fresher.assignment.service.customer.impl;

import fpt.fresher.assignment.dto.customer.ProductResponseDTO;
import fpt.fresher.assignment.entity.Product;
import fpt.fresher.assignment.mapper.customer.ProductMapper;
import fpt.fresher.assignment.repositories.customer.ProductRepository;
import fpt.fresher.assignment.service.customer.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Page<ProductResponseDTO> getProductsForCustomer(Long categoryId, Double minPrice, Double maxPrice, int page, int size) {
        // 1. Tạo Pageable
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        // 2. Lấy dữ liệu từ Repo (Đã có lọc theo Category và Giá)
        Page<Product> productPage = productRepository.findByFilters(categoryId, minPrice, maxPrice, pageable);

        // 3. Sử dụng Mapper để chuyển sang DTO có chứa danh sách variants chi tiết
        return productPage.map(productMapper::toResponseDTO);
    }
    @Override
    public ProductResponseDTO getProductDetail(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại với ID: " + productId));

        // Tái sử dụng Mapper đã viết ở bước trước
        return productMapper.toResponseDTO(product);
    }

    @Override
    public Page<ProductResponseDTO> getProductsByCategory(Long categoryId, int page, int size) {
        // 1. Tạo đối tượng phân trang (ví dụ: sắp xếp theo ID giảm dần)
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        // 2. Lấy trang Product từ DB theo CategoryId
        Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);

        // 3. Map sang Page DTO (Sử dụng Mapper để có đầy đủ danh sách variants/stock)
        return productPage.map(productMapper::toResponseDTO);
    }
}