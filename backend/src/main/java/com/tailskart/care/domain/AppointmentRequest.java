package com.tailskart.care.domain;

import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "AppointmentRequest", indexes = {
    @Index(name = "idx_appt_status_created", columnList = "status, createdAt"),
    @Index(name = "idx_appt_customer", columnList = "customerId")
})
public class AppointmentRequest {
    @Id
    private String id;

    @Column(unique = true, insertable = false, updatable = false, columnDefinition = "serial")
    private Integer seq;

    private String customerId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    private String email;

    @Column(nullable = false)
    private String petName;

    @Column(nullable = false)
    private String species;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private Instant preferredDate;

    @Column(nullable = false)
    private String preferredSlot;

    @Column(nullable = false)
    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.AppointmentStatus status = Enums.AppointmentStatus.REQUESTED;

    private String staffNote;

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
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Instant getPreferredDate() { return preferredDate; }
    public void setPreferredDate(Instant preferredDate) { this.preferredDate = preferredDate; }
    public String getPreferredSlot() { return preferredSlot; }
    public void setPreferredSlot(String preferredSlot) { this.preferredSlot = preferredSlot; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public Enums.AppointmentStatus getStatus() { return status; }
    public void setStatus(Enums.AppointmentStatus status) { this.status = status; }
    public String getStaffNote() { return staffNote; }
    public void setStaffNote(String staffNote) { this.staffNote = staffNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
