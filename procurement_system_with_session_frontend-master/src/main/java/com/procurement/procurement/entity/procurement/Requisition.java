// Requisition entity
package com.procurement.procurement.entity.procurement;

import com.procurement.procurement.entity.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "requisitions")
public class Requisition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String requisitionNumber;

    @ManyToOne
    @JoinColumn(name = "requested_by")
    private User requestedBy;

    // Form-bound fields (summary item info)
    private String itemName;
    private Integer quantity;
    private String priority; // LOW, MEDIUM, HIGH, URGENT
    private Double estimatedAmount;
    private String requiredDate; // YYYY-MM-DD
    private String department;
    private String description;

    private String status; // DRAFT, PENDING_APPROVAL, APPROVED, REJECTED

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "requisition", cascade = CascadeType.ALL)
    private List<RequisitionItem> items;

    @OneToMany(mappedBy = "requisition", cascade = CascadeType.ALL)
    private List<Approval> approvals;

    public Requisition() {
    }

    public Requisition(String requisitionNumber, User requestedBy, String itemName, Integer quantity, String priority, 
                       Double estimatedAmount, String requiredDate, String department, String description, 
                       String status, LocalDateTime createdAt, LocalDateTime updatedAt, List<RequisitionItem> items, List<Approval> approvals) {
        this.requisitionNumber = requisitionNumber;
        this.requestedBy = requestedBy;
        this.itemName = itemName;
        this.quantity = quantity;
        this.priority = priority;
        this.estimatedAmount = estimatedAmount;
        this.requiredDate = requiredDate;
        this.department = department;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.items = items;
        this.approvals = approvals;
    }

    // ===================== Getters & Setters =====================
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRequisitionNumber() {
        return requisitionNumber;
    }

    public void setRequisitionNumber(String requisitionNumber) {
        this.requisitionNumber = requisitionNumber;
    }

    public User getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<RequisitionItem> getItems() {
        return items;
    }

    public void setItems(List<RequisitionItem> items) {
        this.items = items;
    }

    public List<Approval> getApprovals() {
        return approvals;
    }

    public void setApprovals(List<Approval> approvals) {
        this.approvals = approvals;
    }

    // Additional getters and setters
    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Double getEstimatedAmount() {
        return estimatedAmount;
    }

    public void setEstimatedAmount(Double estimatedAmount) {
        this.estimatedAmount = estimatedAmount;
    }

    public String getRequiredDate() {
        return requiredDate;
    }

    public void setRequiredDate(String requiredDate) {
        this.requiredDate = requiredDate;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
