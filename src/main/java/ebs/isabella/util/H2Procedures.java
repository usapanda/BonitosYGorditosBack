package ebs.isabella.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.math.BigDecimal;

public class H2Procedures {

    /**
     * Stored Procedure alias for H2 to record a sale.
     * returns a string message.
     */
    public static String record_sale(
            Connection conn, 
            String invoiceNumber, 
            String customer, 
            String status, 
            String notes,
            Long productId,
            Integer quantity
    ) throws SQLException {
        
        // 1. Validate product exists and check stock
        String checkStockSql = "SELECT name, stock, price FROM product WHERE id = ?";
        String productName = "";
        int currentStock = 0;
        BigDecimal price = BigDecimal.ZERO;
        
        try (PreparedStatement ps = conn.prepareStatement(checkStockSql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    productName = rs.getString("name");
                    currentStock = rs.getInt("stock");
                    price = rs.getBigDecimal("price");
                } else {
                    return "Error: Product not found with ID" + productId;
                }
            }
        }
        
        if (currentStock < quantity) {
            return "Error: Insufficient stock for " + productName + ". Available: " + currentStock + ", requested: " + quantity;
        }
        
        // 2. Insert Sale Header
        String insertSaleSql = "INSERT INTO sale (invoice_number, customer, status, notes, sale_date, total) VALUES (?, ?, ?, ?, ?, ?)";
        BigDecimal subtotal = price.multiply(new BigDecimal(quantity));
        long saleId = -1;
        
        try (PreparedStatement ps = conn.prepareStatement(insertSaleSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, invoiceNumber);
            ps.setString(2, customer);
            ps.setString(3, status);
            ps.setString(4, notes);
            ps.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            ps.setBigDecimal(6, subtotal);
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    saleId = rs.getLong(1);
                }
            }
        }
        
        // 3. Insert Sale Detail
        String insertDetailSql = "INSERT INTO sale_detail (sale_id, product_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertDetailSql)) {
            ps.setLong(1, saleId);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, price);
            ps.setBigDecimal(5, subtotal);
            ps.executeUpdate();
        }
        
        // 4. Update Product Stock
        String updateStockSql = "UPDATE product SET stock = stock - ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            ps.executeUpdate();
        }
        
        return "Success: Sale recorded and stock updated for " + productName;
    }
}
