package com.tailskart.engagement.domain;

import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ContactMessage")
public class ContactMessage {
    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    private String phone;
    private String email;

    @Column(nullable = false)
    private String topic;

    @Column(columnDefinition = "text", nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.MessageStatus status = Enums.MessageStatus.NEW;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = IdUtil.newId();
        if (createdAt == null) createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Enums.MessageStatus getStatus() { return status; }
    public void setStatus(Enums.MessageStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
