package ebs.isabella.service;

import ebs.isabella.dto.SaleDetailRequestDTO;
import ebs.isabella.dto.SaleRequestDTO;
import ebs.isabella.exception.ResourceNotFoundException;
import ebs.isabella.model.Product;
import ebs.isabella.model.Sale;
import ebs.isabella.model.SaleDetail;
import ebs.isabella.repository.ProductRepository;
import ebs.isabella.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<Sale> findAll() {
        return saleRepository.findAll();
    }

    public Sale findById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));
    }

    @Transactional
    public Sale create(SaleRequestDTO saleRequest) {
        // Validate that the invoice number is unique
        if (saleRepository.existsByInvoiceNumber(saleRequest.getInvoiceNumber())) {
            throw new IllegalArgumentException("A sale with the invoice number already exists: " + saleRequest.getInvoiceNumber());
        }

        // Validate that there are details
        if (saleRequest.getDetails() == null || saleRequest.getDetails().isEmpty()) {
            throw new IllegalArgumentException("The sale must have at least one detail");
        }

        // Create the sale
        Sale sale = new Sale();
        sale.setInvoiceNumber(saleRequest.getInvoiceNumber());
        sale.setCustomer(saleRequest.getCustomer());
        sale.setStatus(saleRequest.getStatus());
        sale.setNotes(saleRequest.getNotes());

        BigDecimal total = BigDecimal.ZERO;

        // Process each detail
        for (SaleDetailRequestDTO detailRequest : saleRequest.getDetails()) {
            // Get the product
            Product product = productRepository.findById(detailRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + detailRequest.getProductId()));

            // Validate sufficient stock
            if (product.getStock() < detailRequest.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName() + 
                        ". Available stock: " + product.getStock() + ", requested quantity: " + detailRequest.getQuantity());
            }

            // Deduct stock
            product.setStock(product.getStock() - detailRequest.getQuantity());
            productRepository.save(product);

            // Create sale detail
            SaleDetail detail = new SaleDetail();
            detail.setProduct(product);
            detail.setQuantity(detailRequest.getQuantity());
            detail.setUnitPrice(product.getPrice());
            
            // Calculate subtotal
            BigDecimal subtotal = product.getPrice().multiply(new BigDecimal(detailRequest.getQuantity()));
            detail.setSubtotal(subtotal);
            
            // Add detail to sale
            sale.addDetail(detail);
            
            // Add to total
            total = total.add(subtotal);
        }

        // Set the sale total
        sale.setTotal(total);

        // Save the sale (cascade will save details)
        return saleRepository.save(sale);
    }
}
