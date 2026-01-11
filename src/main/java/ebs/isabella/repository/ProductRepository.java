package ebs.isabella.repository;

import ebs.isabella.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT CASE WHEN COUNT(sd) > 0 THEN true ELSE false END FROM SaleDetail sd WHERE sd.product.id = :productId")
    boolean existsInSaleDetail(@Param("productId") Long productId);

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
