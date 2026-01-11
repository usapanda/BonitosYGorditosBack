package ebs.isabella.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ebs.isabella.model.SaleStatus;
import java.util.List;

public class SaleRequestDTO {

    @NotBlank(message = "Invoice number is required")
    private String invoiceNumber;

    @NotBlank(message = "Customer name is required")
    private String customer;

    @NotNull(message = "Status is required")
    private SaleStatus status;

    private String notes;

    @NotNull(message = "Details are required")
    private List<SaleDetailRequestDTO> details;

    // Constructors
    public SaleRequestDTO() {
    }

    // Getters and Setters
    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public SaleStatus getStatus() {
        return status;
    }

    public void setStatus(SaleStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<SaleDetailRequestDTO> getDetails() {
        return details;
    }

    public void setDetails(List<SaleDetailRequestDTO> details) {
        this.details = details;
    }
}
