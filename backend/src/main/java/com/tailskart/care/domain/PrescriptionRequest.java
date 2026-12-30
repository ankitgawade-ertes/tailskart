package com.tailskart.care.domain;

import com.tailskart.customer.domain.Customer;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "PrescriptionRequest", indexes = {
    @Index(name = "idx_rx_status_created", columnList = "status, createdAt"),
    @Index(name = "idx_rx_customer", columnList = "customerId")
})
public class PrescriptionRequest {
    @Id
    private String id;

    @Column(unique = true, insertable = false, updatable = false, columnDefinition = "serial")
    private Integer seq;

    @Column(nullable = false)
    private String customerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customerId", insertable = false, updatable = false)
    private Customer customer;

    @Column(nullable = false)
    private String petName;

    @Column(nullable = false)
    private String branch;

    private String note;

    @Column(nullable = false)
    private String fileKey;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileMime;

    @Column(nullable = false)
    private Integer fileSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.PrescriptionStatus status = Enums.PrescriptionStatus.RECEIVED;

    private String staffNote;
    private Instant readyAt;
    private Instant collectedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = IdUtil.newId();
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Integer getSeq() { return seq; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public Customer getCustomer() { return customer; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getFileKey() { return fileKey; }
    public void setFileKey(String fileKey) { this.fileKey = fileKey; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileMime() { return fileMime; }
    public void setFileMime(String fileMime) { this.fileMime = fileMime; }
    public Integer getFileSize() { return fileSize; }
    public void setFileSize(Integer fileSize) { this.fileSize = fileSize; }
    public Enums.PrescriptionStatus getStatus() { return status; }
    public void setStatus(Enums.PrescriptionStatus status) { this.status = status; }
    public String getStaffNote() { return staffNote; }
    public void setStaffNote(String staffNote) { this.staffNote = staffNote; }
    public Instant getReadyAt() { return readyAt; }
    public void setReadyAt(Instant readyAt) { this.readyAt = readyAt; }
    public Instant getCollectedAt() { return collectedAt; }
    public void setCollectedAt(Instant collectedAt) { this.collectedAt = collectedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
