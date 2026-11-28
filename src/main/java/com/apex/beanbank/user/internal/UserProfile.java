package com.apex.beanbank.user.internal;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "user_mgmt", name = "users")
class UserProfile {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserProfileStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserProfile() {
        // Required by JPA
    }

    private UserProfile(UUID id, String email, String firstName, String lastName) {
        Instant now = Instant.now();
        this.id = id;
        this.email = email.toLowerCase();
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = UserProfileStatus.PENDING_KYC;
        this.createdAt = now;
        this.updatedAt = now;
    }

    static UserProfile create(UUID id, String email, String firstName, String lastName) {
        return new UserProfile(id, email, firstName, lastName);
    }

    void updateName(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.updatedAt = Instant.now();
    }

    void markKycVerified() {
        this.status = UserProfileStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    UUID getId() { return id; }
    String getEmail() { return email; }
    String getFirstName() { return firstName; }
    String getLastName() { return lastName; }
    UserProfileStatus getStatus() { return status; }
    Instant getCreatedAt() { return createdAt; }
}
