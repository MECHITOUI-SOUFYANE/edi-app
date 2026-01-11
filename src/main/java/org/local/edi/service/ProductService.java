package org.local.edi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.local.edi.dto.ProductImportDto;
import org.local.edi.mapper.ProductMapper;
import org.local.edi.repository.ProductRepository;
import org.local.edi.service.edi.CsvBatchImportService;
import org.local.edi.service.edi.CsvRowBinder;
import org.local.edi.utils.CsvHelperUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final CsvBatchImportService csvBatchImportService;

    @Transactional
    public DataImportResultDto importCsv(MultipartFile file) {

        String[] columns = new String[]{
                "code_prd", "po1", "poli02", "cat", "civ",
                "nom_affilie", "prenom_affilie", "date_nais", "n_affilie", "cin",
                "s", "st", "code_profession", "adress1", "adress2",
                "ville", "pays", "compte_bancaire", "n_dossier_credit", "capital_emprunt",
                "taux_interet", "date_effet", "duree_remb", "differe", "date_ech1",
                "date_dern_ech", "n_terme", "mnt_echeance", "crd_reste_du", "mt_prime",
                "mnt_surprime", "ech_prime", "capi_remb_anti", "date_remb_anti", "etat_dossier",
                "motif_ret_doss", "nbre_impayes", "taux_comm", "mt_comm", "nationalite",
                "c_paiement", "periodicite_paiement", "nom_benef", "prenom_benef", "lien_parente",
                "date_nai_benef", "numero_cin_benef", "adresse_benef", "telephone_benef"
        };

        String cols = String.join(", ", Arrays.asList(columns));
        String placeholders = String.join(", ", Collections.nCopies(columns.length, "?"));
        final String sql = "INSERT INTO products (" + cols + ") VALUES (" + placeholders + ")";

        CsvRowBinder productBinder = (ps, record) -> {
            ProductImportDto dto = ProductMapper.fromCsvRecord(record);
            // debug logging first few rows to inspect mapping
            if (record.getRecordNumber() <= 3) {
                log.debug("CSV Record #{} map: {}", record.getRecordNumber(), record.toMap());
                log.debug("Mapped DTO: {}", dto);
            }
            int idx = 1;

            ps.setString(idx++, dto.getCodePrd());
            ps.setString(idx++, dto.getPo1());
            ps.setString(idx++, dto.getPoli02());
            ps.setString(idx++, dto.getCat());
            ps.setString(idx++, dto.getCiv());

            ps.setString(idx++, dto.getNomAffilie());
            ps.setString(idx++, dto.getPrenomAffilie());
            ps.setObject(idx++, dto.getDateNais());
            ps.setString(idx++, dto.getNAffilie());
            ps.setString(idx++, dto.getCin());

            ps.setString(idx++, dto.getS());
            ps.setString(idx++, dto.getSt());
            ps.setString(idx++, dto.getCodeProfession());
            ps.setString(idx++, dto.getAdress1());
            ps.setString(idx++, dto.getAdress2());

            ps.setString(idx++, dto.getVille());
            ps.setString(idx++, dto.getPays());
            ps.setString(idx++, dto.getCompteBancaire());
            ps.setString(idx++, dto.getNDossierCredit());
            ps.setBigDecimal(idx++, dto.getCapitalEmprunt());

            ps.setBigDecimal(idx++, dto.getTauxInteret());
            ps.setObject(idx++, dto.getDateEffet());
            ps.setObject(idx++, dto.getDureeRemb());
            ps.setObject(idx++, dto.getDiffere());
            ps.setObject(idx++, dto.getDateEch1());

            ps.setObject(idx++, dto.getDateDernEch());
            ps.setObject(idx++, dto.getNTerme());
            ps.setBigDecimal(idx++, dto.getMntEcheance());
            ps.setBigDecimal(idx++, dto.getCrdResteDu());
            ps.setBigDecimal(idx++, dto.getMtPrime());

            ps.setBigDecimal(idx++, dto.getMntSurprime());
            ps.setBigDecimal(idx++, dto.getEchPrime());
            ps.setBigDecimal(idx++, dto.getCapiRembAnti());
            ps.setObject(idx++, dto.getDateRembAnti());
            ps.setString(idx++, dto.getEtatDossier());

            ps.setString(idx++, dto.getMotifRetDoss());
            ps.setObject(idx++, dto.getNbreImpayes());
            ps.setBigDecimal(idx++, dto.getTauxComm());
            ps.setBigDecimal(idx++, dto.getMtComm());
            ps.setString(idx++, dto.getNationalite());

            ps.setString(idx++, dto.getCPaiement());
            ps.setString(idx++, dto.getPeriodicitePaiement());
            ps.setString(idx++, dto.getNomBenef());
            ps.setString(idx++, dto.getPrenomBenef());
            ps.setString(idx++, dto.getLienParente());

            ps.setObject(idx++, dto.getDateNaiBenef());
            ps.setString(idx++, dto.getNumeroCinBenef());
            ps.setString(idx++, dto.getAdresseBenef());
            ps.setString(idx++, dto.getTelephoneBenef());
        };

        // Delegates to generic importer (keeps @Transactional on the facade)
        return csvBatchImportService.importCsv(file, sql, productBinder);
    }
}
