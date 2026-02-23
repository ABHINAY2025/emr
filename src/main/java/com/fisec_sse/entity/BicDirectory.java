package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.Setter;
import lombok.Getter;

@Entity
@Getter
@Setter
@Table(name = "banks_bic")
public class BicDirectory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sl_no")
    private Integer slNo;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "address")
    private String address;

    @Column(name = "currency")
    private String currency;

    @Column(name = "bic", unique = true)
    private String bic;

    @Column(name = "country")
    private String country;
}