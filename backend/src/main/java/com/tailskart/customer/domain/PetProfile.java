package com.tailskart.customer.domain;

import com.tailskart.catalog.domain.Breed;
import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "PetProfile", indexes = {
    @Index(name = "idx_pet_profile_customer", columnList = "customerId")
})
public class PetProfile {
    @Id
    private String id;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type;

    private String breed;
    private Instant birthday;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = IdUtil.newId();
        if (createdAt == null) createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public Instant getBirthday() { return birthday; }
    public void setBirthday(Instant birthday) { this.birthday = birthday; }
    public Instant getCreatedAt() { return createdAt; }
}
