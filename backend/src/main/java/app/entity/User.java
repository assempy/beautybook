package app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 60)
    private String fullName;

    // Stored in one format: +7XXXXXXXXXX
    @Column(name = "phone", nullable = false, unique = true, length = 12)
    private String phone;

    // Only the BCrypt hash is stored
    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 10)
    private Role role;

    // true when the user has created a master profile (one account, two roles)
    @Column(name = "master_mode", nullable = false)
    private boolean masterMode;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
