package com.collincorp.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDateTime createdAt;

    private String phoneNumber;
    private String whatsappNumber;
    private String facebookLink;
    private String instagramLink;
    private String twitterLink;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}