package ebs.isabella.service;

import ebs.isabella.exception.ResourceNotFoundException;
import ebs.isabella.model.Product;
import ebs.isabella.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> getSalesSummary(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM sales_summary WHERE sale_date >= ? AND sale_date <= ?";
        return jdbcTemplate.queryForList(sql, Timestamp.valueOf(startDate.atStartOfDay()), Timestamp.valueOf(endDate.atTime(23, 59, 59)));
    }

    public String recordSaleViaSP(String invoiceNumber, String customer, String status, String notes, Long productId, Integer quantity) {
        String sql = "{ ? = CALL RECORD_SALE(?, ?, ?, ?, ?, ?) }";
        // Simple call using execute or queryForObject
        return jdbcTemplate.queryForObject("CALL RECORD_SALE(?, ?, ?, ?, ?, ?)", String.class, 
                invoiceNumber, customer, status, notes, productId, quantity);
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Page<Product> findAll(Pageable pageable, String search) {
        if (search != null && !search.trim().isEmpty()) {
            return productRepository.findByNameContainingIgnoreCase(search, pageable);
        }
        return productRepository.findAll(pageable);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public Product update(Long id, Product productDetails) {
        Product product = findById(id);
        
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setStock(productDetails.getStock());
        product.setImage(productDetails.getImage());
        
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = findById(id);
        
        // Validate that the product is not associated with any sale
        if (productRepository.existsInSaleDetail(id)) {
            throw new IllegalArgumentException("Cannot delete product because it is associated with one or more sales");
        }
        
        productRepository.delete(product);
    }
}
