package com.collincorp.marketplace.entity;

import jakarta.persistence.*;

import lombok.*;


@Entity
@Table(name = "contact_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String phoneNumber;
    private String whatsappNumber;

    @OneToOne
    @JoinColumn(name = "phone_id")
    private Phone phone;
}