package com.collincorp.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "phones")
@SQLDelete(sql = "UPDATE phones SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Phone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String brand;
    private String model;
    private BigDecimal price;
    private String condition;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Integer updateYears;

    @Column(columnDefinition = "TEXT")
    private String displayDetails;

    @Column(columnDefinition = "TEXT")
    private String extraDescription;

    @Builder.Default
    private Double averageRating = 0.0;

    @Builder.Default
    private Integer reviewCount = 0;

    @Builder.Default
    private boolean deleted = false;

    private LocalDateTime createdAt;

    // RELATIONSHIPS

    @OneToOne(mappedBy = "phone", cascade = CascadeType.ALL)
    private Specification specification;

    @OneToMany(mappedBy = "phone", cascade = CascadeType.ALL)
    private List<Image> images;

    @OneToOne(mappedBy = "phone", cascade = CascadeType.ALL)
    private ContactInfo contactInfo;

    @OneToMany(mappedBy = "phone")
    private List<Review> reviews;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

}
