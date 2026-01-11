package org.local.edi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "products"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    // use sequence id for high-performance batch inserts (IDENTITY disables batching)
    @Id
    @SequenceGenerator(name = "product_seq", sequenceName = "product_seq", allocationSize = 2000)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_seq")
    private Long id;

    // identifier parts kept as regular columns
    @Column(length = 100)
    private String codePrd;

    @Column(length = 50)
    private String po1;

    @Column(length = 50)
    private String poli02;

    @Column(length = 50)
    private String cin;

    // sequential number per import (kept as regular column)
    private Long numero;

    @Column(length = 100)
    private String cat;

    @Column(length = 10)
    private String civ;

    @Column(length = 200)
    private String nomAffilie;

    @Column(length = 200)
    private String prenomAffilie;

    private LocalDate dateNais;

    @Column(length = 50)
    private String nAffilie;



    @Column(length = 10)
    private String s;

    @Column(length = 10)
    private String st;

    @Column(length = 100)
    private String codeProfession;

    @Column(length = 500)
    private String adress1;

    @Column(length = 500)
    private String adress2;

    @Column(length = 200)
    private String ville;

    @Column(length = 100)
    private String pays;

    @Column(length = 100)
    private String compteBancaire;

    @Column(length = 100)
    private String nDossierCredit;

    @Column(precision = 18, scale = 2)
    private BigDecimal capitalEmprunt;

    @Column(precision = 10, scale = 5)
    private BigDecimal tauxInteret;

    private LocalDate dateEffet;

    private Integer dureeRemb;

    private Integer differe;

    private LocalDate dateEch1;

    private LocalDate dateDernEch;

    private Integer nTerme;

    @Column(precision = 18, scale = 2)
    private BigDecimal mntEcheance;

    @Column(precision = 18, scale = 2)
    private BigDecimal crdResteDu;

    @Column(precision = 18, scale = 2)
    private BigDecimal mtPrime;

    @Column(precision = 18, scale = 2)
    private BigDecimal mntSurprime;

    @Column(precision = 18, scale = 2)
    private BigDecimal echPrime;

    @Column(precision = 18, scale = 2)
    private BigDecimal capiRembAnti;

    private LocalDate dateRembAnti;

    @Column(length = 100)
    private String etatDossier;

    @Column(length = 500)
    private String motifRetDoss;

    private Integer nbreImpayes;

    @Column(precision = 10, scale = 5)
    private BigDecimal tauxComm;

    @Column(precision = 18, scale = 2)
    private BigDecimal mtComm;

    @Column(length = 50)
    private String nationalite;

    @Column(length = 50)
    private String cPaiement;

    @Column(length = 100)
    private String periodicitePaiement;

    @Column(length = 200)
    private String nomBenef;

    @Column(length = 200)
    private String prenomBenef;

    @Column(length = 100)
    private String lienParente;

    private LocalDate dateNaiBenef;

    @Column(length = 100)
    private String numeroCinBenef;

    @Column(length = 500)
    private String adresseBenef;

    @Column(length = 100)
    private String telephoneBenef;

    // administrative
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
