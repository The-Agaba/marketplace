package com.collincorp.marketplace.entity;

import jakarta.persistence.*;

import lombok.*;
;


@Entity
@Table(name = "specifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Specification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ram;
    private String storage;
    private String battery;
    private String camera;

    @OneToOne
    @JoinColumn(name = "phone_id")
    private Phone phone;
}