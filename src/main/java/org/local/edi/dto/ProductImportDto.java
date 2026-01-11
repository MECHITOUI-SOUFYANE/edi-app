package org.local.edi.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImportDto {

    private String codePrd;
    private String po1;
    private String poli02;
    private String cat;
    private String civ;
    private String nomAffilie;
    private String prenomAffilie;
    private LocalDate dateNais;
    private String nAffilie;
    private String cin;
    private String s;
    private String st;
    private String codeProfession;
    private String adress1;
    private String adress2;
    private String ville;
    private String pays;
    private String compteBancaire;
    private String nDossierCredit;
    private BigDecimal capitalEmprunt;
    private BigDecimal tauxInteret;
    private LocalDate dateEffet;
    private Integer dureeRemb;
    private Integer differe;
    private LocalDate dateEch1;
    private LocalDate dateDernEch;
    private Integer nTerme;
    private BigDecimal mntEcheance;
    private BigDecimal crdResteDu;
    private BigDecimal mtPrime;
    private BigDecimal mntSurprime;
    private BigDecimal echPrime;
    private BigDecimal capiRembAnti;
    private LocalDate dateRembAnti;
    private String etatDossier;
    private String motifRetDoss;
    private Integer nbreImpayes;
    private BigDecimal tauxComm;
    private BigDecimal mtComm;
    private String nationalite;
    private String cPaiement;
    private String periodicitePaiement;
    private String nomBenef;
    private String prenomBenef;
    private String lienParente;
    private LocalDate dateNaiBenef;
    private String numeroCinBenef;
    private String adresseBenef;
    private String telephoneBenef;
}

