package org.local.edi.mapper;

import org.apache.commons.csv.CSVRecord;
import org.local.edi.dto.ProductImportDto;
import org.local.edi.entity.Product;
import org.local.edi.utils.CsvHelperUtils;

public final class ProductMapper {

    private ProductMapper() {}

    public static ProductImportDto fromCsvRecord(CSVRecord r) {
        return ProductImportDto.builder()
                .codePrd(CsvHelperUtils.optional(r, "Code Prd"))
                .po1(CsvHelperUtils.optional(r, "PO1"))
                .poli02(CsvHelperUtils.optional(r, "POLI02"))
                .cat(CsvHelperUtils.optional(r, "Cat"))
                .civ(CsvHelperUtils.optional(r, "CIV"))
                .nomAffilie(CsvHelperUtils.optional(r, "Nom Affilie"))
                .prenomAffilie(CsvHelperUtils.optional(r, "Prenom Affilie"))
                .dateNais(CsvHelperUtils.toLocalDateOrNull(r, "Date Nais"))
                .nAffilie(CsvHelperUtils.optional(r, "N Affilie"))
                .cin(CsvHelperUtils.optional(r, "Cin"))
                .s(CsvHelperUtils.optional(r, "S"))
                .st(CsvHelperUtils.optional(r, "ST"))
                .codeProfession(CsvHelperUtils.optional(r, "Code Profession"))
                .adress1(CsvHelperUtils.optional(r, "Adress1"))
                .adress2(CsvHelperUtils.optional(r, "Adress2"))
                .ville(CsvHelperUtils.optional(r, "Ville"))
                .pays(CsvHelperUtils.optional(r, "Pays"))
                .compteBancaire(CsvHelperUtils.optional(r, "Compte Bancaire"))
                .nDossierCredit(CsvHelperUtils.optional(r, "N Dossier Credit"))
                .capitalEmprunt(CsvHelperUtils.toBigDecimalOrNull(r, "Capital Emprunt"))
                .tauxInteret(CsvHelperUtils.toBigDecimalOrNull(r, "Taux Interet"))
                .dateEffet(CsvHelperUtils.toLocalDateOrNull(r, "Date Effet"))
                .dureeRemb(CsvHelperUtils.toIntegerOrNull(r, "Duree Remb"))
                .differe(CsvHelperUtils.toIntegerOrNull(r, "Differe"))
                .dateEch1(CsvHelperUtils.toLocalDateOrNull(r, "Date Ech1"))
                .dateDernEch(CsvHelperUtils.toLocalDateOrNull(r, "Date Dern Ech"))
                .nTerme(CsvHelperUtils.toIntegerOrNull(r, "N Terme"))
                .mntEcheance(CsvHelperUtils.toBigDecimalOrNull(r, "Mnt Echeance"))
                .crdResteDu(CsvHelperUtils.toBigDecimalOrNull(r, "Crd reste du"))
                .mtPrime(CsvHelperUtils.toBigDecimalOrNull(r, "Mt Prime"))
                .mntSurprime(CsvHelperUtils.toBigDecimalOrNull(r, "Mnt Surprime"))
                .echPrime(CsvHelperUtils.toBigDecimalOrNull(r, "Ech Prime"))
                .capiRembAnti(CsvHelperUtils.toBigDecimalOrNull(r, "Capi Remb Anti"))
                .dateRembAnti(CsvHelperUtils.toLocalDateOrNull(r, "Date Remb Anti"))
                .etatDossier(CsvHelperUtils.optional(r, "Etat Dossier"))
                .motifRetDoss(CsvHelperUtils.optional(r, "Motif Ret Doss"))
                .nbreImpayes(CsvHelperUtils.toIntegerOrNull(r, "Nbre Impayes"))
                .tauxComm(CsvHelperUtils.toBigDecimalOrNull(r, "taux Comm"))
                .mtComm(CsvHelperUtils.toBigDecimalOrNull(r, "mt Comm"))
                .nationalite(CsvHelperUtils.optional(r, "Nationalite"))
                .cPaiement(CsvHelperUtils.optional(r, "C Paiement"))
                .periodicitePaiement(CsvHelperUtils.optional(r, "Périodicité de paiement"))
                // beneficiary fields: match exact CSV headers from sample
                .nomBenef(CsvHelperUtils.optional(r, "Nom bénéf"))
                .prenomBenef(CsvHelperUtils.optional(r, "Prénom bénéf"))
                .lienParente(CsvHelperUtils.optional(r, "Lien parenté"))
                .dateNaiBenef(CsvHelperUtils.toLocalDateOrNull(r, "Date nai bénéf"))
                .numeroCinBenef(CsvHelperUtils.optional(r, "N°cin bénéficiaire"))
                .adresseBenef(CsvHelperUtils.optional(r, "Adresse bénéf"))
                .telephoneBenef(CsvHelperUtils.optional(r, "Telephone bénéficiaire"))
                .build();
    }
}
